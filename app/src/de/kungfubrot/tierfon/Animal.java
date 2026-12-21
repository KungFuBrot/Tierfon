package de.kungfubrot.tierfon;

import android.content.res.AssetManager;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.Log;
import android.util.SparseArray;

import java.util.List;
import java.util.Random;

/**
 * Gemeinsames Verhalten aller Tiere: zuhören, wenn das Kind spricht, und danach antworten.
 * Ein Tier leitet davon ab und liefert sein Aussehen (draw), seine Kulisse (drawBackground)
 * und gerechnete Laute (makeSound). Gibt es Aufnahmen echter Tiere ({@link Recordings}), haben
 * die Vorrang. Dazu kommen hier die Zeichenhilfen, die alle Tiere benutzen.
 */
abstract class Animal {
    static final int IDLE = 0;
    static final int LISTEN = 1;
    static final int TALK = 2;

    /** So viele verschiedene Wörter kann ein Tier sagen. */
    private static final int WORDS = 8;
    /** Schattenfarbe: ein dunkles Blau wirkt weicher als Schwarz. */
    private static final int SHADOW = 0xFF1A2238;
    static final int WHITE = 0xFFFFFFFF;

    int state = IDLE;
    /** Werte für die Zeichnung, jeweils 0 bis 1. */
    float mouth;
    float attention;
    float blink;
    /** Federn bei jedem neuen Wort, fällt von 1 auf 0. */
    float bounce;
    /** Sekunden, die das Tier nach dem Antippen noch lacht (geschlossene Augen). */
    float happy;
    /** Sekunden, die das Tier nach einem lauten Ruf noch erschrocken schaut. */
    float scared;
    /** Neigung des Kopfes in Grad; beim Zuhören legt das Tier den Kopf schief. */
    float tilt;
    /** Blickrichtung, jeweils -1 bis 1. */
    float lookX;
    float lookY;
    /** Sprunghöhe in Pixeln. */
    float hop;
    float time;
    /** Wird bei jedem neuen Wort gesetzt; der Anruf lässt dann eine Note aufsteigen. */
    boolean syllableStarted;
    /** 1 für Katzenaugen mit schmalen Pupillen, sonst 0. */
    protected float slit;

    protected final Random rng = new Random();
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final Path path = new Path();
    private final Path cut = new Path();
    private final Path inner = new Path();
    private final Matrix matrix = new Matrix();
    private final SparseArray<Shader> shades = new SparseArray<>();
    private final SparseArray<Shader> glows = new SparseArray<>();
    private final SparseArray<Shader> irises = new SparseArray<>();
    private Shader sky;
    private Shader ground;
    private float skyHeight;
    private float groundHeight;

    private Synth.Clip[] words;
    private Synth.Clip giggle;  // fröhlicher Laut beim Antippen
    private Synth.Clip exclaim;  // Schreck-Laut
    private Synth.Clip playing;
    private float playingPitch;
    private float playingTime;
    private float heard;
    private float listenTime;
    private float silence;
    private float talkLeft;
    private float syllableLeft;
    private float gap;
    private float cooldown;
    private float idleTimer = 7;
    private float blinkTimer = 2;
    private float hopSpeed;
    private float gazeTimer;
    private float gazeX;
    private float gazeY;
    private float tiltSide = 1;

    static Animal create(String id) {
        switch (String.valueOf(id)) {
            case "horse":
                return new Horse();
            case "cat":
                return new Cat();
            case "sheep":
                return new Sheep();
            default:
                return new Rabbit();
        }
    }

    /** Nummer des Lautes beim Antippen und beim Erschrecken (0 bis 7 sind Antworten). */
    static final int HAPPY = 8;
    static final int STARTLE = 9;

    /**
     * Laut Nummer i: 0 bis {@code WORDS - 1} sind Antworten und Laute „von selbst“, dazu
     * {@link #HAPPY} beim Antippen und {@link #STARTLE} beim Erschrecken.
     */
    abstract short[] makeSound(Random r, int i);

    /** Zeichnet das Tier für eine Breite von 720, Mittelpunkt bei (0, 0). */
    abstract void draw(Canvas c);

    abstract String id();

    /** Höhe des Mundes in Tier-Koordinaten; dort steigen die Noten auf. */
    float mouthY() {
        return 0;
    }

    /** Kulisse hinter dem Tier, in Bildschirm-Koordinaten. */
    abstract void drawBackground(Canvas c, float w, float h);

    /** Zeichnet das Tier als Symbol in ein Feld von 200 x 200 mit Mittelpunkt (0, 0). */
    void drawIcon(Canvas c) {
        c.scale(0.27f, 0.27f);
        c.translate(0, -40);
        draw(c);
    }

    /**
     * Welche gerechneten Laute die Antworten auffüllen, wenn es weniger als acht Aufnahmen gibt.
     * Der Hase hat z. B. nur Knabbern und Niesen als Aufnahme und schnüffelt gerechnet.
     */
    int[] synthFill() {
        return new int[] {0, 1, 2, 3, 4, 5, 6, 7};
    }

    /**
     * Lädt bzw. erzeugt alle Laute. Dauert einen Moment, darf deshalb in einem eigenen Thread
     * laufen. assets darf null sein, dann gibt es nur gerechnete Laute.
     */
    void prepare(AssetManager assets) {
        if (words != null) return;
        Random r = new Random();
        List<short[]> recorded = Recordings.answers(assets, id());
        int[] fill = synthFill();
        Synth.Clip[] w = new Synth.Clip[WORDS];
        for (int i = 0; i < WORDS; i++) {
            int k = i - recorded.size();
            w[i] = new Synth.Clip(k < 0 ? recorded.get(i) : makeSound(r, fill[k % fill.length]));
        }
        short[] happy = Recordings.load(assets, id(), "freude");
        short[] startle = Recordings.load(assets, id(), "schreck");
        giggle = new Synth.Clip(happy != null ? happy : makeSound(r, HAPPY));
        exclaim = new Synth.Clip(startle != null ? startle : makeSound(r, STARTLE));
        Log.i("Tierfon", id() + ": " + recorded.size() + " Antworten aufgenommen"
            + (happy != null ? ", Freude" : "") + (startle != null ? ", Schreck" : ""));
        words = w;
    }

    void start() {
        prepare(null);
        talk(1.2f);  // Begrüßung beim Abnehmen
    }

    void release() {
        if (words != null) {
            for (Synth.Clip c : words) c.release();
        }
        if (giggle != null) giggle.release();
        if (exclaim != null) exclaim.release();
    }

    /** Solange das Tier Geräusche macht, wird das Mikrofon ignoriert. */
    boolean isTalking() {
        return state == TALK;
    }

    void talk(float seconds) {
        state = TALK;
        talkLeft = seconds;
        syllableLeft = 0;
        gap = 0.12f;
        cooldown = 0.45f;
    }

    private void say(Synth.Clip clip, float pitch) {
        if (clip == null) return;
        playing = clip;
        playingPitch = pitch;
        playingTime = 0;
        syllableLeft = clip.play(pitch);
        syllableStarted = true;
        bounce = 1;
    }

    /** Antippen: das Tier hüpft, macht seinen fröhlichen Laut und schaut glücklich. */
    void poke() {
        if (hop <= 0) hopSpeed = 900;
        happy = 1.1f;
        if (syllableLeft <= 0) {
            if (state != TALK) talk(0);
            say(giggle, 1);
        }
    }

    /** Sehr lautes Geräusch: das Tier erschrickt, springt hoch und macht seinen Schreck-Laut. */
    void startle() {
        if (hop <= 0) hopSpeed = 1350;
        scared = 1.3f;
        happy = 0;
        talk(1.1f);
        say(exclaim, 1);
        gap = 0.3f;
    }

    private float range(float a, float b) {
        return a + rng.nextFloat() * (b - a);
    }

    void update(float dt, boolean voice) {
        time += dt;
        happy = Math.max(0, happy - dt);
        scared = Math.max(0, scared - dt);
        bounce = Math.max(0, bounce - dt * 5);
        switch (state) {
            case IDLE:
                heard = voice ? heard + dt : Math.max(0, heard - dt);
                idleTimer -= dt;
                if (heard > 0.15f) {
                    state = LISTEN;
                    heard = 0;
                    listenTime = 0;
                    silence = 0;
                    tiltSide = rng.nextBoolean() ? 1 : -1;
                } else if (idleTimer <= 0) {
                    // Von selbst etwas tun, damit es nie langweilig wird.
                    if (rng.nextBoolean() && hop <= 0) hopSpeed = 800;
                    talk(range(0.5f, 1.1f));
                }
                break;
            case LISTEN:
                listenTime += dt;
                silence = voice ? 0 : silence + dt;
                if (silence > 0.8f || listenTime > 8) {
                    talk(Math.max(1f, Math.min(3.5f, listenTime * 0.8f)));
                }
                break;
            default:
                talkLeft -= dt;
                if (syllableLeft > 0) {
                    syllableLeft -= dt;
                } else if (talkLeft > 0) {
                    gap -= dt;
                    if (gap <= 0 && words != null) {
                        say(words[rng.nextInt(WORDS)], range(0.94f, 1.08f));
                        gap = range(0.06f, 0.22f);
                    }
                } else {
                    cooldown -= dt;
                    if (cooldown <= 0) {
                        state = IDLE;
                        idleTimer = range(5, 9);
                    }
                }
                break;
        }

        // Der Mund folgt der Lautstärke des gerade gespielten Wortes.
        float mouthTarget = 0;
        if (playing != null && syllableLeft > 0) {
            playingTime += dt;
            mouthTarget = playing.level(playingTime + 0.03f, playingPitch);
        }
        mouth = toward(mouth, mouthTarget, dt * 14);
        attention = toward(attention, state == LISTEN ? 1 : 0, dt * 5);
        tilt = toward(tilt, state == LISTEN ? tiltSide * 8 : 0, dt * 30);

        // Blick: beim Zuhören auf das Kind, sonst ab und zu woandershin
        gazeTimer -= dt;
        if (state == LISTEN || scared > 0) {
            gazeX = 0;
            gazeY = 0;
        } else if (gazeTimer <= 0) {
            gazeTimer = range(0.8f, 2.6f);
            boolean atChild = rng.nextFloat() < 0.5f;
            gazeX = atChild ? 0 : range(-1, 1);
            gazeY = atChild ? 0 : range(-0.8f, 0.6f);
        }
        lookX = toward(lookX, gazeX, dt * 9);
        lookY = toward(lookY, gazeY, dt * 9);

        blinkTimer -= dt;
        if (blinkTimer <= 0) blinkTimer = range(2, 5);
        blink = Math.max(0, Math.min(1, 1 - Math.abs(blinkTimer - 0.08f) / 0.08f));

        if (hop > 0 || hopSpeed > 0) {
            hopSpeed -= 2600 * dt;
            hop = Math.max(0, hop + hopSpeed * dt);
            if (hop <= 0) hopSpeed = 0;
        }
    }

    private static float toward(float v, float target, float step) {
        return v < target ? Math.min(target, v + step) : Math.max(target, v - step);
    }

    // --- Farben

    static int mix(int a, int b, float t) {
        int aa = a >>> 24;
        int ar = a >> 16 & 255;
        int ag = a >> 8 & 255;
        int ab = a & 255;
        int ba = b >>> 24;
        int br = b >> 16 & 255;
        int bg = b >> 8 & 255;
        int bb = b & 255;
        return (int) (aa + (ba - aa) * t) << 24 | (int) (ar + (br - ar) * t) << 16
            | (int) (ag + (bg - ag) * t) << 8 | (int) (ab + (bb - ab) * t);
    }

    // --- Zeichenhilfen

    /**
     * Füllfarbe mit Licht von oben links und Schatten unten rechts, für eine Form um (cx, cy)
     * mit den Halbachsen rx und ry. Danach mit plain() zurückstellen.
     */
    protected void shade(int color, float cx, float cy, float rx, float ry) {
        Shader s = shades.get(color);
        if (s == null) {
            // Aufhellen und Abdunkeln ändern nur die Farbe, nicht die Durchsichtigkeit.
            int alpha = color & 0xFF000000;
            s = new RadialGradient(-0.35f, -0.45f, 1.55f,
                new int[] {mix(color, WHITE, 0.3f) & 0xFFFFFF | alpha, color,
                    mix(color, SHADOW, 0.24f) & 0xFFFFFF | alpha},
                new float[] {0, 0.42f, 1}, Shader.TileMode.CLAMP);
            shades.put(color, s);
        }
        use(s, cx, cy, rx, ry);
    }

    private void use(Shader s, float cx, float cy, float rx, float ry) {
        matrix.setScale(rx, ry);
        matrix.postTranslate(cx, cy);
        s.setLocalMatrix(matrix);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setShader(s);
    }

    protected void plain() {
        paint.setShader(null);
    }

    /** Ein schattiertes Oval: die Grundform fast aller Körperteile. */
    protected void ball(Canvas c, float cx, float cy, float rx, float ry, int color) {
        shade(color, cx, cy, rx, ry);
        c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, paint);
        plain();
    }

    /** Füllt den Pfad path schattiert; (cx, cy, rx, ry) ist der Bereich, den er ungefähr abdeckt. */
    protected void fillPath(Canvas c, int color, float cx, float cy, float rx, float ry) {
        shade(color, cx, cy, rx, ry);
        c.drawPath(path, paint);
        plain();
    }

    /** Weicher Schimmer, der nach außen durchsichtig wird: Wangen, Schatten, Sonnenschein. */
    protected void glow(Canvas c, float cx, float cy, float rx, float ry, int color) {
        Shader s = glows.get(color);
        if (s == null) {
            s = new RadialGradient(0, 0, 1, color, color & 0x00FFFFFF, Shader.TileMode.CLAMP);
            glows.put(color, s);
        }
        use(s, cx, cy, rx, ry);
        c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, paint);
        plain();
    }

    protected void oval(Canvas c, float cx, float cy, float rx, float ry, int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, paint);
    }

    protected void fill(Canvas c, float x0, float y0, float x1, float y1, int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        c.drawRect(x0, y0, x1, y1, paint);
    }

    protected void tri(Canvas c, int color, float x0, float y0, float x1, float y1,
            float x2, float y2) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        path.rewind();
        path.moveTo(x0, y0);
        path.lineTo(x1, y1);
        path.lineTo(x2, y2);
        path.close();
        c.drawPath(path, paint);
    }

    protected void stroke(int color, float width) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
    }

    /** Dicke, gebogene Linie von (x0, y0) über den Stützpunkt (cx, cy) nach (x1, y1). */
    protected void curve(Canvas c, int color, float width, float x0, float y0, float cx, float cy,
            float x1, float y1) {
        stroke(color, width);
        path.rewind();
        path.moveTo(x0, y0);
        path.quadTo(cx, cy, x1, y1);
        c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /**
     * Ein Auge mit Lid, Iris und Glanzpunkten. r ist der Radius des Augapfels, iris die
     * Augenfarbe, skin die Farbe des Lids. Beim Lachen werden die Augen zu Bögen.
     */
    protected void eye(Canvas c, float x, float y, float r, int iris, int skin) {
        int line = mix(skin, 0xFF000000, 0.55f);
        if (happy > 0) {
            stroke(0xFF2A1A12, r * 0.24f);
            path.rewind();
            path.moveTo(x - r * 0.75f, y + r * 0.25f);
            path.quadTo(x, y - r * 0.85f, x + r * 0.75f, y + r * 0.25f);
            c.drawPath(path, paint);
            paint.setStyle(Paint.Style.FILL);
            return;
        }
        float fright = Math.min(1, scared * 2);
        float big = 1 + attention * 0.08f + fright * 0.14f;
        float rx = r * big;
        float ry = r * 1.1f * big;
        ball(c, x, y, rx, ry, 0xFFFDFDFD);

        float ir = r * (0.64f - fright * 0.1f);
        float ix = x + lookX * r * 0.26f;
        float iy = y + lookY * r * 0.2f + r * 0.04f;
        Shader s = irises.get(iris);
        if (s == null) {
            s = new LinearGradient(0, -1, 0, 1, mix(iris, 0xFF000000, 0.5f),
                mix(iris, WHITE, 0.25f), Shader.TileMode.CLAMP);
            irises.put(iris, s);
        }
        use(s, ix, iy, ir, ir);
        c.drawCircle(ix, iy, ir, paint);
        plain();
        paint.setColor(0xFF0E0B0A);
        float pr = ir * (0.55f - fright * 0.25f);
        // Katzenpupillen: schmal, beim Zuhören und Erschrecken rund
        float narrow = slit * (1 - Math.max(attention, fright));
        c.drawOval(ix - pr * (1 - 0.7f * narrow), iy - pr * (1 + 0.3f * narrow),
            ix + pr * (1 - 0.7f * narrow), iy + pr * (1 + 0.3f * narrow), paint);
        paint.setColor(WHITE);
        c.drawCircle(ix - ir * 0.36f, iy - ir * 0.4f, ir * 0.3f, paint);
        c.drawCircle(ix + ir * 0.34f, iy + ir * 0.36f, ir * 0.13f, paint);

        // Lid beim Blinzeln: kommt von oben, mit runder Unterkante
        if (blink > 0.01f) {
            float ly = y - ry + 2.2f * ry * blink;
            float sag = ry * 0.35f * (1 - blink);
            cut.rewind();
            cut.addOval(x - rx, y - ry, x + rx, y + ry, Path.Direction.CW);
            path.rewind();
            path.moveTo(x - rx - 2, y - ry - 2);
            path.lineTo(x + rx + 2, y - ry - 2);
            path.lineTo(x + rx + 2, ly - sag);
            path.quadTo(x, ly + sag, x - rx - 2, ly - sag);
            path.close();
            path.op(cut, Path.Op.INTERSECT);
            fillPath(c, skin, x, y - ry * 0.4f, rx, ry);
            if (blink > 0.6f) {
                stroke(line, Math.max(3, r * 0.1f));
                path.rewind();
                path.moveTo(x - rx * 0.8f, y + ry * 0.05f);
                path.quadTo(x, y + ry * 0.5f, x + rx * 0.8f, y + ry * 0.05f);
                c.drawPath(path, paint);
            }
        }
        stroke(line & 0x00FFFFFF | 0xB0000000, Math.max(2.5f, r * 0.07f));
        c.drawOval(x - rx, y - ry, x + rx, y + ry, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /** Drei Wimpern oben am äußeren Rand eines Auges; side ist -1 (links) oder 1 (rechts). */
    protected void lashes(Canvas c, float x, float y, float r, int side, int color) {
        if (happy > 0) return;
        stroke(color, Math.max(3, r * 0.1f));
        float ry = r * 1.1f;
        for (int k = 0; k < 3; k++) {
            double a = Math.toRadians(side > 0 ? -60 + k * 22 : -120 - k * 22);
            float x0 = x + (float) Math.cos(a) * r * 0.95f;
            float y0 = y + (float) Math.sin(a) * ry * 0.95f;
            c.drawLine(x0, y0, x0 + (float) Math.cos(a) * r * 0.4f,
                y0 + (float) Math.sin(a) * r * 0.4f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    /**
     * Mund mit den Mundwinkeln bei (x - w, y) und (x + w, y). Geschlossen ein Lächeln, beim
     * Sprechen offen mit Zunge; deep ist die größte Öffnung.
     */
    protected void mouthShape(Canvas c, float x, float y, float w, float deep, int line) {
        if (mouth < 0.06f) {
            stroke(line, Math.max(6, w * 0.12f));
            path.rewind();
            path.moveTo(x - w, y - w * 0.1f);
            path.quadTo(x, y + w * 0.55f, x + w, y - w * 0.1f);
            c.drawPath(path, paint);
            paint.setStyle(Paint.Style.FILL);
            return;
        }
        float h = deep * (0.3f + 0.7f * mouth);
        float cw = w * (1 - 0.15f * mouth);
        path.rewind();
        path.moveTo(x - cw, y);
        path.quadTo(x, y + h * 0.15f, x + cw, y);
        path.cubicTo(x + cw * 0.9f, y + h * 1.3f, x - cw * 0.9f, y + h * 1.3f, x - cw, y);
        path.close();
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF5E1A24);
        c.drawPath(path, paint);
        // Zunge: unten im Mund, abgeschnitten an der Mundform
        cut.set(path);
        inner.rewind();
        inner.addOval(x - cw * 0.6f, y + h * 0.45f, x + cw * 0.6f, y + h * 1.4f, Path.Direction.CW);
        inner.op(cut, Path.Op.INTERSECT);
        paint.setColor(0xFFFF7F96);
        c.drawPath(inner, paint);
        stroke(line, Math.max(4, w * 0.07f));
        c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    // --- Kulissen

    /** Himmel mit Farbverlauf bis zum Horizont (Anteil der Höhe). */
    protected void sky(Canvas c, float w, float h, int top, int bottom, float horizon) {
        if (sky == null || skyHeight != h) {
            sky = new LinearGradient(0, 0, 0, h * horizon, top, bottom, Shader.TileMode.CLAMP);
            skyHeight = h;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setShader(sky);
        c.drawRect(0, 0, w, h, paint);
        plain();
    }

    /** Boden ab der Höhe y0 (Anteil der Höhe), oben heller, unten dunkler. */
    protected void ground(Canvas c, float w, float h, float y0, int top, int bottom) {
        if (ground == null || groundHeight != h) {
            ground = new LinearGradient(0, h * y0, 0, h, top, bottom, Shader.TileMode.CLAMP);
            groundHeight = h;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setShader(ground);
        c.drawRect(0, h * y0, w, h, paint);
        plain();
    }

    protected void sun(Canvas c, float x, float y, float r) {
        glow(c, x, y, r * 2.6f, r * 2.6f, 0x99FFF6C0);
        paint.setColor(0x66FFE58A);
        c.save();
        c.rotate(time * 8, x, y);
        for (int i = 0; i < 10; i++) {
            c.rotate(36, x, y);
            c.drawRoundRect(x - r * 0.1f, y - r * 1.65f, x + r * 0.1f, y - r * 1.2f, r * 0.1f,
                r * 0.1f, paint);
        }
        c.restore();
        ball(c, x, y, r, r, 0xFFFFD84A);
    }

    protected void cloud(Canvas c, float x, float y, float s) {
        ball(c, x - 46 * s, y + 4 * s, 40 * s, 30 * s, WHITE);
        ball(c, x + 46 * s, y + 6 * s, 38 * s, 28 * s, WHITE);
        ball(c, x - 6 * s, y - 18 * s, 50 * s, 44 * s, WHITE);
        ball(c, x + 30 * s, y - 8 * s, 36 * s, 32 * s, WHITE);
        ball(c, x, y + 12 * s, 86 * s, 22 * s, WHITE);
    }

    /** Wolken, die langsam von rechts nach links ziehen. */
    protected void clouds(Canvas c, float w, float h, int n, float speed, float top, float step) {
        for (int i = 0; i < n; i++) {
            float x = w + 150 - ((time * speed * (1 + i * 0.35f) + i * 330) % (w + 300));
            cloud(c, x, h * (top + i * step), 0.8f + (i % 3) * 0.22f);
        }
    }

    /** Ein Schmetterling, der über die Wiese gaukelt. */
    protected void butterfly(Canvas c, float w, float h, float seed, int color) {
        float t = time + seed * 10;
        float x = w * (0.5f + 0.42f * (float) Math.sin(t * 0.31 + seed));
        float y = h * (0.34f + 0.07f * (float) Math.sin(t * 1.3) + 0.05f * (float) Math.sin(t * 0.47));
        float s = w / 720f;
        float k = 0.25f + 0.75f * Math.abs((float) Math.sin(t * 13));
        int dark = mix(color, SHADOW, 0.3f);
        oval(c, x - 15 * s * k, y - 7 * s, 15 * s * k, 13 * s, color);
        oval(c, x + 15 * s * k, y - 7 * s, 15 * s * k, 13 * s, color);
        oval(c, x - 10 * s * k, y + 8 * s, 10 * s * k, 9 * s, dark);
        oval(c, x + 10 * s * k, y + 8 * s, 10 * s * k, 9 * s, dark);
        oval(c, x, y, 3.5f * s, 12 * s, 0xFF3A2A20);
    }

    /** Eine kleine Blume im Gras. */
    protected void flower(Canvas c, float x, float y, float s, int color) {
        curve(c, 0xFF4E9A40, 4 * s, x, y + 26 * s, x - 3 * s, y + 12 * s, x, y);
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5 + time * 0.2;
            oval(c, x + (float) Math.cos(a) * 9 * s, y + (float) Math.sin(a) * 9 * s, 7 * s, 7 * s,
                color);
        }
        oval(c, x, y, 5.5f * s, 5.5f * s, 0xFFFFD84A);
    }
}
