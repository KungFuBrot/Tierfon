package de.kungfubrot.tierfon;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Das Weltall: Sonne und acht Planeten, wahlweise auf ihren Bahnen um die Sonne (Start) oder als
 * Liste untereinander. Tippt das Kind einen Himmelskörper an, fliegt die Rakete von dort, wo sie
 * gerade steht (am Anfang die Erde), in einem Bogen hin und landet; Gasplaneten und die Sonne
 * haben keinen Boden, dort schwebt sie. Dann zeigt die große Ansicht den Körper mit zwei kurzen
 * Sätzen, die das Telefon auf Tipp vorliest (Lautsprecher-Knopf oder den Körper antippen), nicht
 * von selbst. Pfeile oder Wischen fliegen zum Nachbarn.
 * Alles ist gezeichnet, es braucht weder Internet noch Bilder.
 */
public class SolarActivity extends BaseActivity {
    static final String[] NAMES = {
        "Sonne", "Merkur", "Venus", "Erde", "Mars", "Jupiter", "Saturn", "Uranus", "Neptun"};
    static final String[] TEXTS = {
        "Die Sonne ist ein riesiger, heißer Stern. Sie schenkt uns Licht und Wärme.",
        "Merkur ist der kleinste Planet. Er ist der Sonne am nächsten.",
        "Venus ist der heißeste Planet. Dicke gelbe Wolken hüllen sie ein.",
        "Die Erde ist unser Zuhause. Der Mond kreist um sie herum.",
        "Mars ist der rote Planet. Sein Staub ist rot wie Rost.",
        "Jupiter ist der größte Planet. Er hat einen riesigen Sturm, den roten Fleck.",
        "Saturn hat wunderschöne Ringe. Sie sind aus Eis und Steinen.",
        "Uranus ist eiskalt. Er rollt auf der Seite um die Sonne.",
        "Neptun ist am weitesten weg. Dort wehen die stärksten Winde."};
    /**
     * Größe in der Liste als Anteil der Zeilenhöhe. Nicht maßstabsgetreu (Merkur wäre sonst ein
     * Punkt neben Jupiter), aber die Reihenfolge der Größen stimmt.
     */
    private static final float[] LIST_SIZES = {0, 0.15f, 0.23f, 0.24f, 0.19f, 0.42f, 0.34f, 0.29f, 0.28f};
    /** Radius auf der Bahnenkarte als Anteil der Bildschirmbreite. */
    private static final float[] MAP_SIZES = {0.075f, 0.011f, 0.016f, 0.017f, 0.013f, 0.034f, 0.026f, 0.021f, 0.02f};
    /** Sekunden für einen Umlauf auf der Karte: innen schneller, wie in echt, nur viel kürzer. */
    private static final float[] PERIODS = {1, 14, 22, 33, 48, 90, 120, 160, 200};

    static final int LIST = 0;
    static final int MAP = 1;
    static final int DETAIL = 2;

    // Abschnitte eines Flugs: aus der großen Ansicht herauszoomen, zünden, fliegen, hineinzoomen
    private static final int OUT = 0;
    private static final int IGNITE = 1;
    private static final int FLY = 2;
    private static final int IN = 3;
    private static final float OUT_S = 0.55f;
    private static final float IGNITE_S = 0.5f;
    private static final float IN_S = 0.7f;

    private Space space;
    private TileView prev;
    private TileView speak;
    private TileView next;
    private TileView toggle;
    private Speech speech;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        speech = new Speech(this);
        space = new Space(this);
        FracLayout root = new FracLayout(this);
        root.add(space, 0, 0, 1, 1);
        TileView back = new TileView(this, 0xCC33415C, "back");
        back.round = true;
        back.setOnClickListener(v -> onBackPressed());
        root.add(back, 0.02f, 0.012f, 0.16f, 0.088f);
        prev = new TileView(this, 0xFF5468D4, "left");
        prev.round = true;
        prev.setOnClickListener(v -> space.step(-1));
        root.add(prev, 0.05f, 0.86f, 0.27f, 0.975f);
        speak = new TileView(this, 0xFFFF9F43, "speak");
        speak.round = true;
        speak.setOnClickListener(v -> speech.say(TEXTS[space.selected]));
        root.add(speak, 0.39f, 0.86f, 0.61f, 0.975f);
        next = new TileView(this, 0xFF5468D4, "right");
        next.round = true;
        next.setOnClickListener(v -> space.step(1));
        root.add(next, 0.73f, 0.86f, 0.95f, 0.975f);
        // Umschalten zwischen Bahnen und Liste
        toggle = new TileView(this, 0xFF5468D4, "list");
        toggle.round = true;
        toggle.setOnClickListener(v -> space.setHome(space.home == MAP ? LIST : MAP));
        root.add(toggle, 0.39f, 0.86f, 0.61f, 0.975f);
        updateButtons();
        setContentView(root);
    }

    private void updateButtons() {
        boolean flying = space.flight != null;
        boolean detail = space.mode == DETAIL && !flying;
        int i = space.selected;
        speak.setVisibility(detail ? View.VISIBLE : View.GONE);
        prev.setVisibility(detail && i > 0 ? View.VISIBLE : View.GONE);
        next.setVisibility(detail && i < NAMES.length - 1 ? View.VISIBLE : View.GONE);
        toggle.setVisibility(!detail && !flying ? View.VISIBLE : View.GONE);
        toggle.icon = space.home == MAP ? "list" : "orbit";
        toggle.invalidate();
    }

    @Override
    public void onBackPressed() {
        if (space.flight != null || space.mode == DETAIL) {
            space.goHome();
        } else {
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        space.kick();
    }

    @Override
    protected void onPause() {
        super.onPause();
        speech.stop();
        space.halt();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        speech.shutdown();
    }

    private static float clamp(float x) {
        return Math.max(0, Math.min(1, x));
    }

    /** Sanft an- und abschwellend von 0 nach 1. */
    private static float ease(float x) {
        x = clamp(x);
        return x * x * (3 - 2 * x);
    }

    private static float lerp(float a, float b, float k) {
        return a + (b - a) * k;
    }

    private static float lerpAngle(float a, float b, float k) {
        float d = (float) Math.atan2(Math.sin(b - a), Math.cos(b - a));
        return a + d * k;
    }

    /** Ein Flug der Rakete von Körper from zu Körper to. */
    private static final class Flight {
        final int from;
        final int to;
        int phase;
        float start;
        float sx;
        float sy;
        float dur;
        /** Auf welcher Seite der geraden Linie der Bogen liegt. */
        final int side;

        Flight(int from, int to, int phase, float start, int side) {
            this.from = from;
            this.to = to;
            this.phase = phase;
            this.start = start;
            this.side = side;
        }
    }

    /** Sternenhimmel mit Bahnenkarte, Liste oder einem großen Körper, dazu die Rakete. */
    private final class Space extends View {
        int mode = MAP;
        /** Wohin „Zurück“ aus der großen Ansicht führt: Bahnen oder Liste. */
        int home = MAP;
        int selected = -1;
        /** Wo die Rakete gerade steht; sie startet auf der Erde. */
        int rocketAt = 3;
        Flight flight;

        private int pressed = -1;
        private float downX;
        private float downY;
        private boolean ticking;
        private final long born = SystemClock.uptimeMillis();
        private final Random random = new Random();
        private final SpaceArt art = new SpaceArt();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sky = new Paint();
        private final RectF rect = new RectF();
        private final float[] stars = new float[3 * 90];
        /** Rauchwölkchen hinter der Rakete: x, y, Entstehungszeit, Größe. */
        private final List<float[]> puffs = new ArrayList<>();
        private float lastPuff;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (flight != null) advance(now());
                invalidate();
                if (moving()) {
                    postOnAnimation(this);
                } else {
                    ticking = false;
                }
            }
        };

        Space(Context c) {
            super(c);
            Random r = new Random(7);
            for (int i = 0; i < stars.length; i += 3) {
                stars[i] = r.nextFloat();
                stars[i + 1] = r.nextFloat();
                stars[i + 2] = 1 + r.nextFloat() * r.nextFloat() * 3;
            }
        }

        float now() {
            return (SystemClock.uptimeMillis() - born) / 1000f;
        }

        /** Bewegt sich gerade etwas? Sonst wird nicht ständig neu gezeichnet (Akku). */
        private boolean moving() {
            return flight != null || mode == MAP || (mode == DETAIL && !SpaceArt.solid(selected));
        }

        void kick() {
            invalidate();
            if (!ticking && moving()) {
                ticking = true;
                postOnAnimation(tick);
            }
        }

        void halt() {
            removeCallbacks(tick);
            ticking = false;
        }

        void setHome(int h) {
            home = h;
            mode = h;
            pressed = -1;
            updateButtons();
            kick();
        }

        void goHome() {
            flight = null;
            puffs.clear();
            speech.stop();
            mode = home;
            updateButtons();
            kick();
        }

        void fly(int to, boolean fromDetail) {
            if (flight != null) return;
            speech.stop();
            puffs.clear();
            flight = new Flight(rocketAt, to, fromDetail ? OUT : IGNITE, now(), random.nextBoolean() ? 1 : -1);
            updateButtons();
            kick();
        }

        void step(int d) {
            int j = selected + d;
            if (mode == DETAIL && flight == null && j >= 0 && j < NAMES.length) fly(j, true);
        }

        private void advance(float t) {
            Flight f = flight;
            float e = t - f.start;
            if (f.phase == OUT && e >= OUT_S) {
                f.phase = IGNITE;
                f.start = t;
            } else if (f.phase == IGNITE && e >= IGNITE_S) {
                float[] s = parked(f.from, t);
                float[] g = parked(f.to, t);
                f.sx = s[0];
                f.sy = s[1];
                float d = (float) Math.hypot(g[0] - s[0], g[1] - s[1]);
                f.dur = 1.7f + 0.9f * Math.min(1, d / (0.9f * getWidth()));
                f.phase = FLY;
                f.start = t;
            } else if (f.phase == FLY && e >= f.dur) {
                f.phase = IN;
                f.start = t;
            } else if (f.phase == IN && e >= IN_S) {
                flight = null;
                puffs.clear();
                mode = DETAIL;
                selected = f.to;
                rocketAt = f.to;
                // Kein Vorlesen von selbst: erst auf Tipp (Lautsprecher-Knopf oder Planet).
                updateButtons();
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            sky.setShader(new LinearGradient(0, 0, 0, h, 0xFF0A0F2C, 0xFF1C1342, Shader.TileMode.CLAMP));
        }

        // ---- Lage der Körper

        private float mapR(int i) {
            return (i == SpaceArt.MOON ? 0.007f : MAP_SIZES[i]) * getWidth();
        }

        private float orbit(int k) {
            return getWidth() * (0.135f + (k - 1) * 0.0478f);
        }

        /** Mittelpunkt von Körper i auf der Bahnenkarte zur Zeit t. */
        private float[] mapPos(int i, float t) {
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.47f;
            if (i == 0) return new float[] {cx, cy};
            if (i == SpaceArt.MOON) {
                float[] e = mapPos(3, t);
                double a = -t * 2 * Math.PI / 3;
                float d = getWidth() * 0.03f;
                return new float[] {e[0] + d * (float) Math.cos(a), e[1] + d * (float) Math.sin(a)};
            }
            double a = 2.4 * i - t * 2 * Math.PI / PERIODS[i];
            return new float[] {cx + orbit(i) * (float) Math.cos(a), cy + orbit(i) * (float) Math.sin(a)};
        }

        private float detailR(int i) {
            float w = getWidth();
            return i == 0 ? w * 0.32f : i == 6 ? w * 0.2f : w * 0.27f;
        }

        private float mapRocket() {
            return getWidth() * 0.06f;
        }

        private float detailRocket() {
            return getWidth() * 0.11f;
        }

        /**
         * Wo die Rakete an Körper i (Mitte x, y, Radius r) steht: Fuß x, Fuß y, Flamme.
         * Auf festem Boden steht sie oben drauf, sonst schwebt sie darüber, an der Sonne daneben.
         */
        private float[] pose(int i, float x, float y, float r, float len, float t) {
            float bob = (float) Math.sin(t * 2.2) * 0.05f * len;
            if (i == 0) return new float[] {x + 1.2f * r, y - 0.55f * r + bob, 0.45f};
            if (SpaceArt.solid(i)) return new float[] {x, y - r, 0};
            // Uranus' Ring steht senkrecht über der Mitte; die Rakete schwebt links daneben.
            float side = i == 7 ? -0.3f * r : 0;
            return new float[] {x + side, y - r - 0.2f * len + bob, 0.4f};
        }

        private float[] parked(int i, float t) {
            float[] m = mapPos(i, t);
            return pose(i, m[0], m[1], mapR(i), mapRocket(), t);
        }

        private float[] landed(int i, float t) {
            return pose(i, getWidth() * 0.5f, getHeight() * 0.31f, detailR(i), detailRocket(), t);
        }

        // ---- Zeichnen

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            float t = now();
            c.drawRect(0, 0, w, h, sky);
            p.setShader(null);
            for (int i = 0; i < stars.length; i += 3) {
                p.setColor(stars[i + 2] > 2 ? 0xDDFFFFFF : 0x77FFFFFF);
                c.drawCircle(stars[i] * w, stars[i + 1] * h, stars[i + 2], p);
            }
            if (flight != null) {
                drawFlight(c, t);
            } else if (mode == LIST) {
                drawList(c, w, h);
            } else if (mode == MAP) {
                drawMap(c, t, 1, -1);
                float[] s = parked(rocketAt, t);
                art.rocket(c, s[0], s[1], (float) -Math.PI / 2, mapRocket(), s[2], t);
            } else {
                drawDetail(c, w, h, t);
            }
        }

        /** Die Bahnenkarte, mit Deckkraft alpha; Körper skip wird nicht gezeichnet. */
        private void drawMap(Canvas c, float t, float alpha, int skip) {
            if (alpha <= 0.01f) return;
            boolean layer = alpha < 0.99f;
            if (layer) c.saveLayerAlpha(0, 0, getWidth(), getHeight(), Math.round(alpha * 255));
            float[] sun = mapPos(0, t);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2);
            p.setColor(0x40FFFFFF);
            for (int k = 1; k < NAMES.length; k++) c.drawCircle(sun[0], sun[1], orbit(k), p);
            p.setStyle(Paint.Style.FILL);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(getHeight() * 0.021f);
            for (int i = 0; i < NAMES.length; i++) {
                float[] m = mapPos(i, t);
                if (i != skip) art.sprite(c, i, m[0], m[1], mapR(i), mapR(i));
                if (i == 3 && i != skip) {
                    float[] moon = mapPos(SpaceArt.MOON, t);
                    art.sprite(c, SpaceArt.MOON, moon[0], moon[1], mapR(SpaceArt.MOON), mapR(SpaceArt.MOON));
                }
                p.setColor(0xFFFFFFFF);
                p.setShadowLayer(4, 0, 1, 0xDD000000);
                float below = i == 0 ? 0.035f : 0.028f;
                // Namen am Rand ganz auf den Bildschirm schieben
                float half = p.measureText(NAMES[i]) / 2 + 6;
                float lx = Math.max(half, Math.min(getWidth() - half, m[0]));
                c.drawText(NAMES[i], lx, m[1] + mapR(i) + getHeight() * below, p);
                p.clearShadowLayer();
            }
            if (layer) c.restore();
        }

        private void drawFlight(Canvas c, float t) {
            Flight f = flight;
            float e = t - f.start;
            float w = getWidth();
            float h = getHeight();
            float up = (float) -Math.PI / 2;
            if (f.phase == OUT || f.phase == IN) {
                // Zoom zwischen Karte und großer Ansicht: k = 0 groß, k = 1 auf der Karte
                boolean out = f.phase == OUT;
                int i = out ? f.from : f.to;
                float k = out ? ease(e / OUT_S) : 1 - ease(e / IN_S);
                drawMap(c, t, k, i);
                drawPuffs(c, t, k);
                float[] m = mapPos(i, t);
                art.sprite(c, i, lerp(w * 0.5f, m[0], k), lerp(h * 0.31f, m[1], k),
                    lerp(detailR(i), mapR(i), k), detailR(i));
                float[] a = landed(i, t);
                float[] b = parked(i, t);
                float flame = out ? lerp(a[2], b[2], k) : lerp(a[2], 1, k);
                art.rocket(c, lerp(a[0], b[0], k), lerp(a[1], b[1], k), up,
                    lerp(detailRocket(), mapRocket(), k), flame, t);
            } else if (f.phase == IGNITE) {
                drawMap(c, t, 1, -1);
                float k = e / IGNITE_S;
                float[] s = parked(f.from, t);
                float shake = mapRocket() * 0.03f * k;
                if (k > 0.5f) puff(t, s[0], s[1], 0.04f);
                drawPuffs(c, t, 1);
                art.rocket(c, s[0] + (random.nextFloat() - 0.5f) * shake,
                    s[1] + (random.nextFloat() - 0.5f) * shake, up, mapRocket(), 0.3f + 0.7f * k, t);
            } else {
                drawMap(c, t, 1, -1);
                float u = ease(e / f.dur);
                float[] g = parked(f.to, t);
                float dx = g[0] - f.sx;
                float dy = g[1] - f.sy;
                float d = (float) Math.hypot(dx, dy);
                // Bogen: Kontrollpunkt seitlich der geraden Linie. Gleicher Start und gleiches
                // Ziel (der Körper, auf dem die Rakete schon steht): ein Hüpfer nach oben.
                float off = Math.max(0.22f * d, 0.14f * w);
                float nx = d > 1 ? -dy / d * f.side : 0;
                float ny = d > 1 ? dx / d * f.side : -1;
                float cx = (f.sx + g[0]) / 2 + nx * off;
                float cy = (f.sy + g[1]) / 2 + ny * off;
                float v = 1 - u;
                float x = v * v * f.sx + 2 * v * u * cx + u * u * g[0];
                float y = v * v * f.sy + 2 * v * u * cy + u * u * g[1];
                float tx = 2 * v * (cx - f.sx) + 2 * u * (g[0] - cx);
                float ty = 2 * v * (cy - f.sy) + 2 * u * (g[1] - cy);
                float angle = (float) Math.atan2(ty, tx);
                // Senkrecht starten und senkrecht aufsetzen
                angle = lerpAngle(angle, up, 1 - ease(u / 0.15f));
                angle = lerpAngle(angle, up, ease((u - 0.8f) / 0.2f));
                puff(t, x, y, 0.035f);
                drawPuffs(c, t, 1);
                art.rocket(c, x, y, angle, mapRocket(), 1, t);
            }
        }

        private void puff(float t, float x, float y, float every) {
            if (t - lastPuff < every) return;
            lastPuff = t;
            puffs.add(new float[] {x + (random.nextFloat() - 0.5f) * 6, y, t,
                mapRocket() * (0.1f + random.nextFloat() * 0.06f)});
        }

        private void drawPuffs(Canvas c, float t, float alpha) {
            for (int k = puffs.size() - 1; k >= 0; k--) {
                float[] q = puffs.get(k);
                float age = t - q[2];
                if (age > 1) {
                    puffs.remove(k);
                    continue;
                }
                p.setColor(0xE8E8F0);
                p.setAlpha(Math.round(120 * (1 - age) * alpha));
                c.drawCircle(q[0], q[1], q[3] * (0.6f + 1.6f * age), p);
            }
        }

        private float rowHeight() {
            return getHeight() * 0.085f;
        }

        private float rowsTop() {
            return getHeight() * 0.165f;
        }

        private void drawList(Canvas c, float w, float h) {
            art.body(c, 0, w * 0.5f, -w * 0.36f, w * 0.62f);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(h * 0.04f);
            p.setColor(0xFF8A3A00);
            c.drawText(NAMES[0], w * 0.5f, h * 0.118f, p);

            float row = rowHeight();
            p.setTextAlign(Paint.Align.LEFT);
            p.setTextSize(h * 0.038f);
            for (int k = 1; k < NAMES.length; k++) {
                float top = rowsTop() + (k - 1) * row;
                p.setColor(pressed == k ? 0x44FFFFFF : 0x16FFFFFF);
                rect.set(w * 0.04f, top + row * 0.06f, w * 0.96f, top + row * 0.94f);
                c.drawRoundRect(rect, row * 0.3f, row * 0.3f, p);
                art.body(c, k, w * 0.22f, top + row / 2, row * LIST_SIZES[k]);
                p.setColor(0xFFFFFFFF);
                c.drawText(NAMES[k], w * 0.42f, top + row / 2 + p.getTextSize() * 0.35f, p);
            }
        }

        private void drawDetail(Canvas c, float w, float h, float t) {
            int i = selected;
            float cx = w * 0.5f;
            art.sprite(c, i, cx, h * 0.31f, detailR(i), detailR(i));
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextAlign(Paint.Align.CENTER);
            if (i == 3) {
                float mr = w * 0.055f;
                art.sprite(c, SpaceArt.MOON, w * 0.84f, h * 0.15f, mr, mr);
                p.setColor(0xFFDDE3FF);
                p.setTextSize(h * 0.024f);
                c.drawText("Mond", w * 0.84f, h * 0.15f + mr + h * 0.03f, p);
            }
            float[] r = landed(i, t);
            art.rocket(c, r[0], r[1], (float) -Math.PI / 2, detailRocket(), r[2], t);

            p.setColor(0xFFFFFFFF);
            p.setTextSize(h * 0.065f);
            c.drawText(NAMES[i], cx, h * 0.6f, p);
            p.setTypeface(Typeface.DEFAULT);
            p.setTextSize(h * 0.031f);
            p.setColor(0xFFDDE3FF);
            float y = h * 0.66f;
            for (String line : wrap(TEXTS[i], w * 0.86f)) {
                c.drawText(line, cx, y, p);
                y += p.getTextSize() * 1.32f;
            }
            // Wo in der Reihe wir sind: ein Punkt je Körper, der gezeigte größer und gelb
            float gap = w * 0.065f;
            float x0 = cx - gap * (NAMES.length - 1) / 2;
            for (int k = 0; k < NAMES.length; k++) {
                p.setColor(k == i ? 0xFFFFC93A : 0x66FFFFFF);
                c.drawCircle(x0 + k * gap, h * 0.83f, k == i ? w * 0.016f : w * 0.01f, p);
            }
        }

        private List<String> wrap(String text, float width) {
            List<String> lines = new ArrayList<>();
            String line = "";
            for (String word : text.split(" ")) {
                String longer = line.isEmpty() ? word : line + " " + word;
                if (!line.isEmpty() && p.measureText(longer) > width) {
                    lines.add(line);
                    line = word;
                } else {
                    line = longer;
                }
            }
            if (!line.isEmpty()) lines.add(line);
            return lines;
        }

        // ---- Antippen

        /** Welcher Körper liegt in der Liste auf Höhe y (ganze Zeile); -1 für keinen. */
        private int hitList(float y) {
            if (y < getHeight() * 0.16f) return 0;
            int k = 1 + (int) ((y - rowsTop()) / rowHeight());
            return y >= rowsTop() && k < NAMES.length ? k : -1;
        }

        /** Der Körper auf der Karte, der (x, y) am nächsten liegt, mit großzügiger Tippfläche. */
        private int hitMap(float x, float y, float t) {
            int best = -1;
            double bestD = Double.MAX_VALUE;
            for (int i = 0; i < NAMES.length; i++) {
                float[] m = mapPos(i, t);
                double d = Math.hypot(x - m[0], y - m[1]);
                float reach = i == 0 ? mapR(0) * 1.15f : Math.max(getWidth() * 0.065f, mapR(i) * 1.8f);
                if (d < reach && d < bestD) {
                    best = i;
                    bestD = d;
                }
            }
            return best;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (flight != null) return true; // Während des Flugs zuschauen
            float x = e.getX();
            float y = e.getY();
            boolean tap = Math.hypot(x - downX, y - downY) < getWidth() * 0.05f;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = x;
                    downY = y;
                    if (mode == LIST) {
                        pressed = hitList(y);
                        invalidate();
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (pressed >= 0 && !tap) {
                        pressed = -1;
                        invalidate();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    float dx = x - downX;
                    float dy = y - downY;
                    if (mode == DETAIL) {
                        if (Math.abs(dx) > getWidth() * 0.15f && Math.abs(dx) > Math.abs(dy)) {
                            step(dx < 0 ? 1 : -1);
                        } else if (tap && y < getHeight() * 0.62f) {
                            speech.say(TEXTS[selected]);
                        }
                    } else if (mode == LIST && pressed >= 0) {
                        int k = pressed;
                        pressed = -1;
                        fly(k, false);
                    } else if (mode == MAP && tap) {
                        int k = hitMap(x, y, now());
                        if (k >= 0) fly(k, false);
                    }
                    invalidate();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    pressed = -1;
                    invalidate();
                    return true;
                default:
                    return true;
            }
        }
    }

    /** Vorlesen mit der Sprachausgabe des Telefons; kann die Standardstimme kein Deutsch, dann Pico. */
    static final class Speech implements TextToSpeech.OnInitListener {
        private static final String PICO = "com.svox.pico";
        private final Context context;
        private TextToSpeech tts;
        private boolean ready;
        private boolean triedPico;
        /** Was vorgelesen werden soll, sobald die Sprachausgabe bereit ist. */
        private String waiting;

        Speech(Context c) {
            context = c.getApplicationContext();
            tts = new TextToSpeech(context, this);
        }

        @Override
        public void onInit(int status) {
            if (status == TextToSpeech.SUCCESS
                    && tts.setLanguage(Locale.GERMANY) >= TextToSpeech.LANG_AVAILABLE) {
                tts.setSpeechRate(0.9f);
                ready = true;
                if (waiting != null) say(waiting);
            } else if (!triedPico) {
                triedPico = true;
                tts.shutdown();
                tts = new TextToSpeech(context, this, PICO);
            }
        }

        void say(String text) {
            if (!ready) {
                waiting = text;
                return;
            }
            waiting = null;
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "weltall");
        }

        void stop() {
            waiting = null;
            if (ready) tts.stop();
        }

        void shutdown() {
            ready = false;
            tts.shutdown();
        }
    }
}
