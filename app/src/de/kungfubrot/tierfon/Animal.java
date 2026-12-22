package de.kungfubrot.tierfon;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.Log;
import android.util.SparseArray;

import java.util.List;
import java.util.Random;

/**
 * Gemeinsames Verhalten aller Tiere: zuhören, wenn das Kind spricht, und danach antworten.
 * Ein Tier leitet davon ab und liefert sein Aussehen (draw), seine Kulisse (drawScenery, drawLife)
 * und gerechnete Laute (makeSound). Gibt es Aufnahmen echter Tiere ({@link Recordings}), haben
 * die Vorrang. Dazu kommen hier die Zeichenhilfen, die alle Tiere benutzen.
 *
 * Der Comicstil entsteht aus drei Dingen: Umrisse in einer dunklen Farbe des Tieres
 * ({@link #merged}), ein klar begrenzter Schatten unten rechts ({@link #shade}) und große Augen.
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
    /** Strecken im Flug (über 0) und Stauchen bei der Landung (unter 0). */
    float stretch;
    /** Sekunden, die das Tier noch winkt. */
    float waving;
    /** Wird beim Abspringen bzw. Landen gesetzt; der Anruf spielt dann „Boing“ und lässt es stauben. */
    boolean jumped;
    boolean landed;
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

    /** Körperteile, die {@link #sprite} als Bild aufhebt. */
    protected static final int TAIL = 0;
    protected static final int BACK_LEG = 1;
    protected static final int FRONT_LEG = 2;
    protected static final int BODY = 3;
    protected static final int HEAD = 4;
    protected static final int EAR = 5;
    protected static final int EAR_RIGHT = 6;
    protected static final int HAIR = 7;
    protected static final int FRINGE = 8;
    protected static final int BRAID = 9;
    protected static final int SNOUT = 10;
    protected static final int FEET = 11;
    protected static final int TEETH = 12;
    protected static final int COLLAR_PART = 13;
    protected static final int BELL = 14;
    private static final int GROUND_SHADOW = 15;
    private static final int SUN = 16;
    private static final int RAYS = 17;
    private static final int CLOUD = 18;

    /**
     * Bildpunkte je Tier-Koordinate für die aufgehobenen Körperteile; 0 zeichnet alles direkt
     * (Kacheln, die sich nicht bewegen).
     */
    private float pixels;
    private final SparseArray<Bitmap> sprites = new SparseArray<>();
    private final Paint spritePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF target = new RectF();

    /** Zeichnet ein Körperteil auf die übergebene Leinwand. */
    interface Part {
        void draw(Canvas g);
    }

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
    private float squash;
    private int lastWord = -1;
    /** Sekunden, die das Tier noch dem Finger nachschaut. */
    private float watching;
    /** Beim ersten Durchgang von {@link #merged} werden nur Umrisse gezeichnet. */
    private boolean inking;
    private int ink;
    private float inkWidth;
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

    /**
     * Der unbewegte Teil der Kulisse, in Bildschirm-Koordinaten. Der Anruf zeichnet ihn nur einmal
     * in ein Bild; hier darf also viel zu sehen sein, ohne dass es ruckelt.
     */
    abstract void drawScenery(Canvas c, float w, float h);

    /** Was sich in der Kulisse bewegt (Sonne, Wolken, Schmetterling); wird in jedem Bild gezeichnet. */
    abstract void drawLife(Canvas c, float w, float h);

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
        waving = 2.2f;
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

    /** Das Tier schaut kurz dorthin, wo der Finger ist; x und y in Tier-Koordinaten. */
    void lookAt(float x, float y) {
        watching = 1.2f;
        gazeX = Math.max(-1, Math.min(1, x / 260));
        gazeY = Math.max(-1, Math.min(1, (y + 120) / 260));
    }

    /** Streicheln: Das Tier genießt es mit geschlossenen Augen. */
    void pet() {
        happy = Math.max(happy, 0.45f);
    }

    /** Sehr lautes Geräusch: das Tier erschrickt, springt hoch und macht seinen Schreck-Laut. */
    void startle() {
        if (hop <= 0) hopSpeed = 1130;  // höher ragt der Kopf aus dem Bild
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
                    else if (rng.nextBoolean()) waving = 1.8f;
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
                        // nie zweimal hintereinander derselbe Laut
                        int k = rng.nextInt(WORDS);
                        if (k == lastWord) k = (k + 1 + rng.nextInt(WORDS - 1)) % WORDS;
                        lastWord = k;
                        say(words[k], range(0.96f, 1.12f));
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
        watching = Math.max(0, watching - dt);
        waving = Math.max(0, waving - dt);
        if (watching > 0) {
            gazeTimer = 0.4f;
        } else if (state == LISTEN || scared > 0) {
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

        squash = toward(squash, 0, dt * 5);
        if (hop > 0 || hopSpeed > 0) {
            if (hop <= 0) jumped = true;
            hopSpeed -= 2600 * dt;
            hop = Math.max(0, hop + hopSpeed * dt);
            stretch = Math.min(0.09f, Math.abs(hopSpeed) * 0.0001f);
            if (hop <= 0) {
                hopSpeed = 0;
                squash = 1;
                landed = true;
            }
        } else {
            // Nach der Landung federt das Tier einmal nach.
            stretch = -0.13f * squash * (float) Math.cos((1 - squash) * 7);
        }
    }

    /**
     * Hebt die Zeichnung beim Springen an und streckt oder staucht sie; feet ist die Höhe der
     * Füße. Nach dem Schatten aufrufen, damit der am Boden bleibt.
     */
    protected void jump(Canvas c, float feet) {
        c.translate(0, -hop);
        if (stretch != 0) c.scale(1 - stretch * 0.7f, 1 + stretch, 0, feet);
    }

    /** Wie weit ein Bein zum Winken gehoben ist, 0 bis 1. */
    protected float wave() {
        return Math.min(1, waving * 4);
    }

    /** Drehwinkel des winkenden Beins (aus der Hüfte, rechts vom Betrachter). */
    protected float waveAngle() {
        return wave() * (-118 + 16 * (float) Math.sin(time * 13));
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

    // --- Körperteile als Bilder

    /**
     * Bereitet die Zeichnung für einen Anruf vor: Alle Körperteile werden einmal gezeichnet und
     * danach nur noch verschoben, gedreht und gestreckt. Umrisse und Schatten in jedem Bild neu zu
     * rechnen, schafft das Telefon nicht flüssig.
     */
    void cacheParts(float pixels) {
        this.pixels = pixels;
        sprites.clear();
        Canvas dummy = new Canvas(Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888));
        draw(dummy);
        drawLife(dummy, 720, 1280);
    }

    /**
     * Zeichnet ein unveränderliches Körperteil, beim ersten Mal in ein Bild. (l, t, r, b) ist sein
     * Platz samt Umriss; was darüber hinausragt, wird abgeschnitten.
     */
    protected void sprite(Canvas c, int key, float l, float t, float r, float b, Part part) {
        if (pixels <= 0) {
            part.draw(c);
            return;
        }
        Bitmap m = sprites.get(key);
        if (m == null) {
            m = Bitmap.createBitmap((int) Math.ceil((r - l) * pixels),
                (int) Math.ceil((b - t) * pixels), Bitmap.Config.ARGB_8888);
            Canvas g = new Canvas(m);
            g.scale(pixels, pixels);
            g.translate(-l, -t);
            part.draw(g);
            sprites.put(key, m);
        }
        target.set(l, t, l + m.getWidth() / pixels, t + m.getHeight() / pixels);
        c.drawBitmap(m, null, target, spritePaint);
    }

    /** Weicher Schatten am Boden bei der Höhe y, der beim Springen schmaler wird. */
    protected void shadow(Canvas c, float y, float r) {
        c.save();
        c.translate(0, y);
        c.scale((r - hop * 0.25f) / 200, 1);
        sprite(c, GROUND_SHADOW, -200, -30, 200, 30, g -> glow(g, 0, 0, 200, 30, 0x70203018));
        c.restore();
    }

    // --- Zeichenhilfen

    /**
     * Zeichnet mehrere Formen (ball, fillPath, curve) als ein Stück mit gemeinsamem Umriss: erst
     * alle Formen etwas größer in der Umrissfarbe, dann die Formen selbst. So gibt es außen eine
     * Linie, aber keine Linien im Inneren. width ist die Strichstärke.
     */
    protected void merged(Canvas c, int color, float width, Runnable shapes) {
        ink = color;
        inkWidth = width;
        inking = true;
        shapes.run();
        inking = false;
        shapes.run();
    }

    /**
     * Füllfarbe im Comicstil: Licht von oben links und eine klar begrenzte Schattensichel unten
     * rechts, für eine Form um (cx, cy) mit den Halbachsen rx und ry. Danach mit plain()
     * zurückstellen.
     */
    protected void shade(int color, float cx, float cy, float rx, float ry) {
        Shader s = shades.get(color);
        if (s == null) {
            // Aufhellen und Abdunkeln ändern nur die Farbe, nicht die Durchsichtigkeit.
            int alpha = color & 0xFF000000;
            int light = mix(color, WHITE, 0.2f) & 0xFFFFFF | alpha;
            int dark = mix(color, SHADOW, 0.13f) & 0xFFFFFF | alpha;
            s = new RadialGradient(-0.35f, -0.45f, 1.55f,
                new int[] {light, color, color, dark, dark},
                new float[] {0, 0.4f, 0.74f, 0.79f, 1}, Shader.TileMode.CLAMP);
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
        if (inking) {
            float o = inkWidth;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(ink);
            c.drawOval(cx - rx - o, cy - ry - o, cx + rx + o, cy + ry + o, paint);
            return;
        }
        shade(color, cx, cy, rx, ry);
        c.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, paint);
        plain();
    }

    /** Füllt den Pfad path schattiert; (cx, cy, rx, ry) ist der Bereich, den er ungefähr abdeckt. */
    protected void fillPath(Canvas c, int color, float cx, float cy, float rx, float ry) {
        if (inking) {
            stroke(ink, inkWidth * 2);
            c.drawPath(path, paint);
            paint.setStyle(Paint.Style.FILL);
            return;
        }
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
        if (inking) {
            ball(c, cx, cy, rx, ry, color);
            return;
        }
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
        if (inking) stroke(ink, width + 2 * inkWidth);
        else stroke(color, width);
        path.rewind();
        path.moveTo(x0, y0);
        path.quadTo(cx, cy, x1, y1);
        c.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /**
     * Ein großes Comicauge mit Lid, Iris und Glanzpunkten. r ist der Radius des Augapfels, iris
     * die Augenfarbe, skin die Farbe des Lids. Beim Lachen werden die Augen zu Bögen.
     */
    protected void eye(Canvas c, float x, float y, float r, int iris, int skin) {
        int line = mix(skin, 0xFF1A0E14, 0.72f);
        if (happy > 0) {
            stroke(line, r * 0.24f);
            path.rewind();
            path.moveTo(x - r * 0.8f, y + r * 0.3f);
            path.quadTo(x, y - r * 0.95f, x + r * 0.8f, y + r * 0.3f);
            c.drawPath(path, paint);
            paint.setStyle(Paint.Style.FILL);
            return;
        }
        float fright = Math.min(1, scared * 2);
        float big = 1 + attention * 0.08f + fright * 0.14f;
        float rx = r * big;
        float ry = r * 1.16f * big;
        oval(c, x, y, rx, ry, WHITE);

        float ir = r * (0.76f - fright * 0.2f);
        float iry = ir * 1.12f;
        float ix = x + lookX * r * 0.2f;
        float iy = y + lookY * r * 0.2f + r * 0.03f;
        Shader s = irises.get(iris);
        if (s == null) {
            s = new LinearGradient(0, -1, 0, 1,
                new int[] {mix(iris, 0xFF000000, 0.55f), iris, mix(iris, WHITE, 0.45f)},
                new float[] {0, 0.45f, 1}, Shader.TileMode.CLAMP);
            irises.put(iris, s);
        }
        use(s, ix, iy, ir, iry);
        c.drawOval(ix - ir, iy - iry, ix + ir, iy + iry, paint);
        plain();
        paint.setColor(0xFF140C10);
        float pr = ir * (0.6f - fright * 0.2f);
        // Katzenpupillen: schmal, beim Zuhören und Erschrecken rund
        float narrow = slit * (1 - Math.max(attention, fright));
        c.drawOval(ix - pr * (1 - 0.45f * narrow), iy - pr * (1.1f + 0.15f * narrow),
            ix + pr * (1 - 0.45f * narrow), iy + pr * (1.1f + 0.15f * narrow), paint);
        paint.setColor(WHITE);
        c.drawCircle(ix - ir * 0.32f, iy - ir * 0.42f, ir * 0.33f, paint);
        c.drawCircle(ix + ir * 0.36f, iy + ir * 0.4f, ir * 0.16f, paint);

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
            fillPath(c, skin, x, y, rx * 2, ry * 2);
            if (blink > 0.6f) {
                stroke(line, Math.max(3, r * 0.1f));
                path.rewind();
                path.moveTo(x - rx * 0.8f, y + ry * 0.05f);
                path.quadTo(x, y + ry * 0.5f, x + rx * 0.8f, y + ry * 0.05f);
                c.drawPath(path, paint);
            }
        }
        stroke(line, Math.max(3, r * 0.09f));
        c.drawOval(x - rx, y - ry, x + rx, y + ry, paint);
        // kräftiger Lidstrich oben
        paint.setStrokeWidth(Math.max(5, r * 0.19f));
        c.drawArc(x - rx, y - ry, x + rx, y + ry, 205, 130, false, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /**
     * Augenbraue über einem Auge; side ist -1 (links) oder 1 (rechts). Sie zeigt die Stimmung:
     * hoch beim Zuhören und Lachen, schräg nach innen oben beim Erschrecken.
     */
    protected void brow(Canvas c, float x, float y, float r, int side, int color) {
        float fright = Math.min(1, scared * 2);
        float up = r * (1.5f + 0.2f * attention + 0.2f * Math.min(1, happy * 3) + 0.35f * fright
            + 0.12f * mouth);
        float in = r * 0.3f * fright;
        curve(c, color, r * 0.2f, x - side * r * 0.5f, y - up - in,
            x + side * r * 0.1f, y - up - r * 0.28f, x + side * r * 0.6f, y - up + r * 0.1f + in);
    }

    /** Runde rosa Wange, im Comicstil mit zwei kleinen Strichen. */
    protected void cheek(Canvas c, float x, float y, float r) {
        oval(c, x, y, r, r * 0.68f, 0x70FF7A92);
        stroke(0x90F0607C, r * 0.13f);
        c.drawLine(x - r * 0.18f, y - r * 0.24f, x - r * 0.36f, y + r * 0.22f, paint);
        c.drawLine(x + r * 0.28f, y - r * 0.24f, x + r * 0.1f, y + r * 0.22f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /** Spitzes Ohr; (x, y) ist die Mitte unten, r die halbe Breite, len die Länge. */
    protected void ear(Canvas c, float x, float y, float r, float len, int color) {
        path.rewind();
        path.moveTo(x - r * 0.7f, y);
        path.cubicTo(x - r * 1.4f, y - len * 0.45f, x - r * 0.6f, y - len * 0.9f, x, y - len);
        path.cubicTo(x + r * 0.6f, y - len * 0.9f, x + r * 1.4f, y - len * 0.45f, x + r * 0.7f, y);
        path.close();
        fillPath(c, color, x, y - len / 2, r, len / 2);
    }

    /** Ein Bein von top bis bottom mit Umriss, unten ein Huf mit Spalt. */
    protected void leg(Canvas c, float x, float top, float bottom, float w, int color, int hoof,
            int line) {
        merged(c, line, 5, () -> {
            path.rewind();
            path.addRoundRect(x - w / 2, top, x + w / 2, bottom - 8, w / 2, w / 2,
                Path.Direction.CW);
            fillPath(c, color, x, (top + bottom) / 2, w / 2, (bottom - top) / 2);
            path.rewind();
            path.moveTo(x - w * 0.5f, bottom - 32);
            path.lineTo(x + w * 0.5f, bottom - 32);
            path.quadTo(x + w * 0.66f, bottom, x + w * 0.5f, bottom);
            path.lineTo(x - w * 0.5f, bottom);
            path.quadTo(x - w * 0.66f, bottom, x - w * 0.5f, bottom - 32);
            path.close();
            fillPath(c, hoof, x, bottom - 16, w * 0.62f, 18);
        });
        stroke(line, 4);
        c.drawLine(x, bottom - 14, x, bottom - 2, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    /** Drei Wimpern oben am äußeren Rand eines Auges; side ist -1 (links) oder 1 (rechts). */
    protected void lashes(Canvas c, float x, float y, float r, int side, int color) {
        if (happy > 0) return;
        stroke(color, Math.max(4, r * 0.13f));
        float ry = r * 1.16f;
        for (int k = 0; k < 3; k++) {
            double a = Math.toRadians(side > 0 ? -58 + k * 21 : -122 - k * 21);
            float x0 = x + (float) Math.cos(a) * r;
            float y0 = y + (float) Math.sin(a) * ry;
            c.drawLine(x0, y0, x0 + (float) Math.cos(a) * r * 0.4f,
                y0 + (float) Math.sin(a) * r * 0.4f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    /** Wie weit der Mund offen ist; beim Lachen immer ein Stück. */
    protected float open() {
        return Math.max(mouth, Math.min(1, happy * 3) * 0.5f);
    }

    /**
     * Mund mit den Mundwinkeln bei (x - w, y) und (x + w, y). Geschlossen ein Lächeln, beim
     * Sprechen und Lachen offen mit Zunge; deep ist die größte Öffnung.
     */
    protected void mouthShape(Canvas c, float x, float y, float w, float deep, int line) {
        float mouth = open();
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
        paint.setColor(0xFF6E1B2C);
        c.drawPath(path, paint);
        // Zunge: unten im Mund, abgeschnitten an der Mundform
        cut.set(path);
        inner.rewind();
        inner.addOval(x - cw * 0.6f, y + h * 0.45f, x + cw * 0.6f, y + h * 1.4f, Path.Direction.CW);
        inner.op(cut, Path.Op.INTERSECT);
        paint.setColor(0xFFFF7F96);
        c.drawPath(inner, paint);
        stroke(line, Math.max(5, w * 0.11f));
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

    /** Eine lachende Sonne, deren Strahlen sich langsam drehen; ab und zu blinzelt sie. */
    protected void sun(Canvas c, float x, float y, float r) {
        c.save();
        c.translate(x, y);
        c.scale(r / 50, r / 50);
        c.save();
        c.rotate(time * 8);
        sprite(c, RAYS, -120, -120, 120, 120, g -> {
            glow(g, 0, 0, 120, 120, 0x80FFF6C0);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFFFC233);
            for (int i = 0; i < 10; i++) {
                g.rotate(36, 0, 0);
                g.drawRoundRect(-5.5f, i % 2 == 0 ? -81 : -73, 5.5f, -58, 5.5f, 5.5f, paint);
            }
        });
        c.restore();
        int line = 0xFF9A5A10;
        sprite(c, SUN, -55, -55, 55, 55, g -> {
            oval(g, 0, 0, 53, 53, 0xFFF2A31B);
            ball(g, 0, 0, 50, 50, 0xFFFFD84A);
            oval(g, -26, 10, 8.5f, 6, 0x80FF7A5A);
            oval(g, 26, 10, 8.5f, 6, 0x80FF7A5A);
            stroke(line, 4);
            g.drawArc(-15, -7.5f, 15, 21, 25, 130, false, paint);
            paint.setStyle(Paint.Style.FILL);
        });
        float open = time % 5 > 4.8f ? 1.5f : 7.5f;
        oval(c, -15.5f, -4, 5, open, line);
        oval(c, 15.5f, -4, 5, open, line);
        c.restore();
    }

    protected void cloud(Canvas c, float x, float y, float s) {
        c.save();
        c.translate(x, y);
        c.scale(s, s);
        sprite(c, CLOUD, -88, -72, 88, 46, g -> {
            paint.setStyle(Paint.Style.FILL);
            for (int pass = 0; pass < 2; pass++) {
                // erst ein blassblauer Rand mit Schatten nach unten, dann das Weiß
                paint.setColor(pass == 0 ? 0xFFB5D9F2 : WHITE);
                float o = pass == 0 ? 5 : 0;
                g.drawCircle(-48, 2 + o, 30 + o, paint);
                g.drawCircle(50, 4 + o, 28 + o, paint);
                g.drawCircle(-8, -20 + o, 44 + o, paint);
                g.drawCircle(28, -8 + o, 34 + o, paint);
                g.drawRoundRect(-78 - o, -4 + o, 78 + o, 32 + 2 * o, 18 + o, 18 + o, paint);
            }
        });
        c.restore();
    }

    /** Runder Hügel mit hellerer Kuppe. */
    protected void hill(Canvas c, float x, float y, float rx, float ry, int color) {
        oval(c, x, y, rx, ry, mix(color, WHITE, 0.28f));
        oval(c, x, y + ry * 0.09f, rx * 1.01f, ry, color);
    }

    /** Busch aus drei Kugeln, mit Umriss. */
    protected void bush(Canvas c, float x, float y, float s, int color) {
        merged(c, mix(color, 0xFF0A3020, 0.4f), 4 * s, () -> {
            ball(c, x - 40 * s, y, 34 * s, 30 * s, color);
            ball(c, x + 42 * s, y + 2 * s, 32 * s, 28 * s, color);
            ball(c, x, y - 16 * s, 42 * s, 40 * s, color);
        });
    }

    /** Baum mit runder Krone; (x, y) ist der Fuß des Stamms. */
    protected void tree(Canvas c, float x, float y, float s, int apples) {
        merged(c, 0xFF5E3A20, 4 * s, () -> {
            path.rewind();
            path.moveTo(x - 10 * s, y - 80 * s);
            path.lineTo(x + 10 * s, y - 80 * s);
            path.quadTo(x + 11 * s, y - 20 * s, x + 20 * s, y);
            path.lineTo(x - 20 * s, y);
            path.quadTo(x - 11 * s, y - 20 * s, x - 10 * s, y - 80 * s);
            path.close();
            fillPath(c, 0xFF9A6A40, x, y - 40 * s, 16 * s, 44 * s);
        });
        merged(c, 0xFF2F7A3C, 4 * s, () -> {
            ball(c, x - 40 * s, y - 92 * s, 40 * s, 36 * s, 0xFF5DB955);
            ball(c, x + 40 * s, y - 94 * s, 40 * s, 36 * s, 0xFF5DB955);
            ball(c, x, y - 124 * s, 54 * s, 50 * s, 0xFF5DB955);
            ball(c, x, y - 90 * s, 44 * s, 34 * s, 0xFF5DB955);
        });
        for (int i = 0; i < apples; i++) {
            float ax = x + (float) Math.sin(i * 2.4) * 46 * s;
            float ay = y - 108 * s + (float) Math.cos(i * 1.7) * 34 * s;
            oval(c, ax, ay, 8.5f * s, 8.5f * s, 0xFFB02A2A);
            oval(c, ax, ay, 6.5f * s, 6.5f * s, 0xFFFF5A4E);
        }
    }

    /** Grasbüschel; (x, y) ist der Boden. */
    protected void tuft(Canvas c, float x, float y, float s, int color) {
        paint.setShader(null);
        for (int k = -2; k <= 2; k++) {
            float len = (30 - Math.abs(k) * 6) * s;
            tri(c, k % 2 == 0 ? color : mix(color, WHITE, 0.18f), x + (k * 7 - 5) * s, y,
                x + (k * 7 + 5) * s, y, x + k * 15 * s, y - len);
        }
    }

    /** Grasbüschel und Blumen im Vordergrund; die Mitte unten bleibt frei für den Auflegen-Knopf. */
    protected void meadow(Canvas c, float w, float h, int flowerA, int flowerB) {
        float s = w / 720f;
        float[][] tufts = {{0.05f, 0.8f}, {0.27f, 0.83f}, {0.76f, 0.81f}, {0.95f, 0.76f},
            {0.13f, 0.93f}, {0.9f, 0.92f}, {0.3f, 0.985f}, {0.72f, 0.985f}};
        for (float[] t : tufts) tuft(c, w * t[0], h * t[1], 1.2f * s, 0xFF4C9C46);
        float[][] at = {{0.1f, 0.85f}, {0.23f, 0.9f}, {0.87f, 0.85f}, {0.76f, 0.9f}, {0.06f, 0.97f},
            {0.95f, 0.97f}};
        for (int i = 0; i < at.length; i++) {
            flower(c, w * at[i][0], h * at[i][1], (1.25f + 0.3f * (i % 2)) * s,
                i % 2 == 0 ? flowerA : flowerB);
        }
    }

    /** Lattenzaun über die ganze Breite; y ist die Höhe der oberen Querlatte. */
    protected void fence(Canvas c, float w, float y, float s, int posts, int color) {
        int line = mix(color, 0xFF4A2410, 0.5f);
        merged(c, line, 3.5f * s, () -> {
            path.rewind();
            path.addRect(-20, y, w + 20, y + 13 * s, Path.Direction.CW);
            path.addRect(-20, y + 38 * s, w + 20, y + 51 * s, Path.Direction.CW);
            fillPath(c, color, w / 2, y + 25 * s, w, 60 * s);
        });
        for (int i = 0; i < posts; i++) {
            float x = w * (i + 0.5f) / posts;
            merged(c, line, 3.5f * s, () -> {
                path.rewind();
                path.moveTo(x - 12 * s, y + 78 * s);
                path.lineTo(x - 12 * s, y - 14 * s);
                path.lineTo(x, y - 28 * s);
                path.lineTo(x + 12 * s, y - 14 * s);
                path.lineTo(x + 12 * s, y + 78 * s);
                path.close();
                fillPath(c, mix(color, WHITE, 0.15f), x, y + 25 * s, 14 * s, 54 * s);
            });
        }
    }

    /** Zwei Vögel, die in der Ferne vorbeifliegen. */
    protected void birds(Canvas c, float w, float h) {
        float s = w / 720f;
        for (int i = 0; i < 2; i++) {
            float x = (time * 38 + i * 70) % (w * 1.6f) - 60;
            float y = h * (0.22f + 0.025f * i) + (float) Math.sin(time * 1.1 + i) * 14 * s;
            float flap = (float) Math.sin(time * 9 + i * 2) * 9 * s;
            curve(c, 0xFF4A6480, 4.5f * s, x - 20 * s, y - flap, x - 9 * s, y - 9 * s, x, y);
            curve(c, 0xFF4A6480, 4.5f * s, x, y, x + 9 * s, y - 9 * s, x + 20 * s, y - flap);
        }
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
        int line = mix(color, 0xFF2A1030, 0.55f);
        oval(c, x - 15 * s * k, y - 7 * s, 15 * s * k + 3 * s, 16 * s, line);
        oval(c, x + 15 * s * k, y - 7 * s, 15 * s * k + 3 * s, 16 * s, line);
        oval(c, x - 15 * s * k, y - 7 * s, 15 * s * k, 13 * s, color);
        oval(c, x + 15 * s * k, y - 7 * s, 15 * s * k, 13 * s, color);
        oval(c, x - 10 * s * k, y + 8 * s, 10 * s * k, 9 * s, dark);
        oval(c, x + 10 * s * k, y + 8 * s, 10 * s * k, 9 * s, dark);
        oval(c, x, y, 3.5f * s, 12 * s, 0xFF3A2A20);
    }

    /** Eine kleine Blume im Gras. Gehört zur unbewegten Kulisse. */
    protected void flower(Canvas c, float x, float y, float s, int color) {
        curve(c, 0xFF4E9A40, 4 * s, x, y + 26 * s, x - 3 * s, y + 12 * s, x, y);
        oval(c, x, y, 17.5f * s, 17.5f * s, mix(color, 0xFF7A3A5A, 0.35f));
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5 + x;
            oval(c, x + (float) Math.cos(a) * 9 * s, y + (float) Math.sin(a) * 9 * s, 7 * s, 7 * s,
                color);
        }
        oval(c, x, y, 5.5f * s, 5.5f * s, 0xFFFFD84A);
    }
}
