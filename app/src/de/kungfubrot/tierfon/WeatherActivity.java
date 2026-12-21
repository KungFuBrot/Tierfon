package de.kungfubrot.tierfon;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import java.util.Calendar;
import java.util.Random;

/**
 * Wetter zum Spielen. Es gibt kein echtes Wetter (das Telefon hat kein Internet), sondern eine
 * ausgedachte Vorhersage für fünf Tage, die zur Jahreszeit passt und an einem Tag gleich bleibt.
 * Oben steht das Wetter des gewählten Tages, darunter ein kleines Regenradar, unten die Tage.
 */
public class WeatherActivity extends BaseActivity {
    static final int SUN = 0;
    static final int CLOUDS = 1;
    static final int RAIN = 2;
    static final int STORM = 3;
    static final int SNOW = 4;
    static final int WIND = 5;
    private static final String[] NAMES = {"Sonnig", "Wolkig", "Regen", "Gewitter", "Schnee", "Windig"};
    private static final String[] DAYS = {"So", "Mo", "Di", "Mi", "Do", "Fr", "Sa"};
    private static final String[] DAY_NAMES =
        {"Sonntag", "Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag"};

    // Radar: Farben je Art von schwach nach stark (Wolken, Regen, Schnee, Gewitter)
    private static final int[][] COLORS = {
        {0xFFC9D2DB, 0xFFA9B5C1},
        {0xFF9AD3F5, 0xFF4A9BE6, 0xFF2059C2},
        {0xFFEAE4FB, 0xFFC9BCF2, 0xFFA48FE3},
        {0xFF9AD3F5, 0xFF4A9BE6, 0xFFF2C94C, 0xFFE5484D},
    };
    private static final int BLOBS = 7;

    private WeatherView view;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FracLayout root = new FracLayout(this);
        view = new WeatherView(this);
        root.add(view, 0, 0, 1, 1);
        TileView back = new TileView(this, 0x99000000, "back");
        back.round = true;
        back.setOnClickListener(v -> finish());
        root.add(back, 0.04f, 0.02f, 0.24f, 0.1325f);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        view.setRunning(true);
    }

    @Override
    protected void onPause() {
        super.onPause();
        view.setRunning(false);
    }

    /** Fünf Tage ab heute: je Wetter und Temperatur. Dieselben Tage geben dasselbe Wetter. */
    static int[][] forecast(Calendar start) {
        int[][] f = new int[5][2];
        Calendar d = (Calendar) start.clone();
        for (int k = 0; k < 5; k++) {
            int day = d.get(Calendar.DAY_OF_YEAR);
            // Startwert gut durchmischen: bei fast gleichen Startwerten liefert Random sonst
            // fast gleiche erste Zahlen, und alle Tage hätten dieselbe Temperatur.
            long seed = (d.get(Calendar.YEAR) * 1000L + day) * 0x9E3779B97F4A7C15L;
            Random r = new Random(seed ^ (seed >>> 31));
            r.nextLong();
            // 1 Mitte Januar (am kältesten), -1 Mitte Juli
            double winter = Math.cos(2 * Math.PI * (day - 15) / 365.0);
            int temp = (int) Math.round(11 - 12 * winter + r.nextGaussian() * 3);
            float x = r.nextFloat();
            int w;
            if (temp <= 1) {
                w = x < 0.4f ? SNOW : x < 0.7f ? CLOUDS : x < 0.9f ? SUN : WIND;
            } else if (temp >= 22) {
                w = x < 0.5f ? SUN : x < 0.7f ? CLOUDS : x < 0.85f ? STORM : RAIN;
            } else {
                w = x < 0.28f ? SUN : x < 0.55f ? CLOUDS : x < 0.8f ? RAIN : x < 0.92f ? WIND : STORM;
            }
            f[k][0] = w;
            f[k][1] = temp;
            d.add(Calendar.DAY_OF_YEAR, 1);
        }
        return f;
    }

    // --- Symbole, auch für die Kachel auf dem Startbildschirm

    /** Zeichnet das Symbol für ein Wetter in ein Feld von etwa 100 s x 100 s um (x, y). */
    static void icon(Canvas c, Paint p, Path path, int w, float x, float y, float s) {
        p.setStyle(Paint.Style.FILL);
        switch (w) {
            case SUN:
                sunIcon(c, p, x, y, 30 * s, 0);
                break;
            case CLOUDS:
                sunIcon(c, p, x + 16 * s, y - 14 * s, 22 * s, 0);
                cloudIcon(c, p, x - 6 * s, y + 10 * s, s, 0xFFFFFFFF, 0xFFDDE6EE);
                break;
            case RAIN:
                cloudIcon(c, p, x, y - 10 * s, s, 0xFFB7C3CF, 0xFF97A6B4);
                p.setColor(0xFF3C8DEB);
                for (int k = -1; k <= 1; k++) drop(c, p, path, x + k * 20 * s, y + 30 * s, 7 * s);
                break;
            case STORM:
                cloudIcon(c, p, x, y - 12 * s, s, 0xFF7B8794, 0xFF5D6874);
                p.setColor(0xFFFFC93C);
                bolt(c, p, path, x, y, s);
                break;
            case SNOW:
                cloudIcon(c, p, x, y - 12 * s, s, 0xFFE3EAF1, 0xFFC5D1DC);
                p.setColor(0xFF7FC2EE);
                p.setStrokeWidth(4 * s);
                p.setStrokeCap(Paint.Cap.ROUND);
                for (int k = -1; k <= 1; k++) flake(c, p, x + k * 22 * s, y + 30 * s + (k == 0 ? 8 * s : 0), 8 * s);
                break;
            default:
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeWidth(7 * s);
                p.setColor(0xFF6FA8D6);
                for (int k = -1; k <= 1; k++) {
                    float yy = y + k * 20 * s;
                    float len = (k == 0 ? 40 : 30) * s;
                    path.rewind();
                    path.moveTo(x - 38 * s, yy);
                    path.lineTo(x + len - 10 * s, yy);
                    path.cubicTo(x + len + 10 * s, yy, x + len + 10 * s, yy - 18 * s,
                        x + len - 2 * s, yy - 18 * s);
                    c.drawPath(path, p);
                }
                break;
        }
        p.setStyle(Paint.Style.FILL);
    }

    private static void sunIcon(Canvas c, Paint p, float x, float y, float r, float turn) {
        p.setColor(0xFFFFB020);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(r * 0.22f);
        for (int k = 0; k < 8; k++) {
            double a = turn + k * Math.PI / 4;
            float cs = (float) Math.cos(a);
            float sn = (float) Math.sin(a);
            c.drawLine(x + cs * r * 1.3f, y + sn * r * 1.3f, x + cs * r * 1.65f, y + sn * r * 1.65f, p);
        }
        p.setColor(0xFFFFC93C);
        c.drawCircle(x, y, r, p);
    }

    private static void cloudIcon(Canvas c, Paint p, float x, float y, float s, int top, int bottom) {
        p.setColor(bottom);
        c.drawRoundRect(x - 40 * s, y - 2 * s, x + 40 * s, y + 20 * s, 11 * s, 11 * s, p);
        p.setColor(top);
        c.drawCircle(x - 18 * s, y, 17 * s, p);
        c.drawCircle(x + 6 * s, y - 10 * s, 22 * s, p);
        c.drawCircle(x + 26 * s, y + 2 * s, 14 * s, p);
        c.drawRoundRect(x - 38 * s, y, x + 38 * s, y + 16 * s, 8 * s, 8 * s, p);
    }

    /** Blitz, oben an (x, y), rund 50 s hoch. Die Farbe kommt vom Aufrufer. */
    private static void bolt(Canvas c, Paint p, Path path, float x, float y, float s) {
        path.rewind();
        path.moveTo(x + 4 * s, y + 2 * s);
        path.lineTo(x - 12 * s, y + 28 * s);
        path.lineTo(x, y + 28 * s);
        path.lineTo(x - 8 * s, y + 50 * s);
        path.lineTo(x + 16 * s, y + 18 * s);
        path.lineTo(x + 4 * s, y + 18 * s);
        path.lineTo(x + 12 * s, y + 2 * s);
        path.close();
        c.drawPath(path, p);
    }

    private static void drop(Canvas c, Paint p, Path path, float x, float y, float r) {
        path.rewind();
        path.moveTo(x, y - r * 2.2f);
        path.quadTo(x + r * 1.1f, y - r * 0.4f, x + r, y + r * 0.2f);
        path.arcTo(x - r, y - r * 0.8f, x + r, y + r * 1.2f, 0, 180, false);
        path.quadTo(x - r * 1.1f, y - r * 0.4f, x, y - r * 2.2f);
        path.close();
        c.drawPath(path, p);
    }

    private static void flake(Canvas c, Paint p, float x, float y, float r) {
        for (int k = 0; k < 3; k++) {
            double a = k * Math.PI / 3 + Math.PI / 2;
            float dx = (float) Math.cos(a) * r;
            float dy = (float) Math.sin(a) * r;
            c.drawLine(x - dx, y - dy, x + dx, y + dy, p);
        }
    }

    /** Hält einen Wert im Bereich -0,35 bis 1,35, damit Radarzellen am Rand wieder hereinziehen. */
    private static float wrap(float v) {
        float t = (v + 0.35f) % 1.7f;
        if (t < 0) t += 1.7f;
        return t - 0.35f;
    }

    // --- Bildschirm

    private final class WeatherView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final Path clip = new Path();
        private final RectF box = new RectF();
        private final int[][] days = forecast(Calendar.getInstance());
        private final String[] labels = new String[5];
        private final String[] longLabels = new String[5];
        private int selected;
        private boolean running;
        private long last;
        private float time;
        /**
         * Radarzellen: Lage (Bruchteil der Karte), Größe (Bruchteil der Kartenbreite), Art (Index in
         * COLORS), Stärke (höchste Farbstufe), Phase fürs Atmen, dann je Fleck Versatz und Radius.
         */
        private float[][] cells = new float[0][];
        private float windX;
        private float windY;

        WeatherView(Context c) {
            super(c);
            Calendar d = Calendar.getInstance();
            for (int k = 0; k < 5; k++) {
                int dow = d.get(Calendar.DAY_OF_WEEK) - 1;
                labels[k] = k == 0 ? "Heute" : DAYS[dow];
                longLabels[k] = k == 0 ? "Heute" : k == 1 ? "Morgen" : DAY_NAMES[dow];
                d.add(Calendar.DAY_OF_YEAR, 1);
            }
            choose(0);
        }

        void setRunning(boolean on) {
            running = on;
            last = 0;
            invalidate();
        }

        private void choose(int k) {
            selected = k;
            makeCells();
            invalidate();
        }

        /** Würfelt Wolken und Niederschlag für das Radar, für denselben Tag immer gleich. */
        private void makeCells() {
            int w = days[selected][0];
            Random r = new Random(days[selected][1] * 131L + selected * 7919L + w * 17L + 5);
            int clouds;
            int wet;
            int kind;
            switch (w) {
                case SUN: clouds = 1; wet = 0; kind = 1; break;
                case CLOUDS: clouds = 7; wet = 0; kind = 1; break;
                case RAIN: clouds = 3; wet = 6; kind = 1; break;
                case STORM: clouds = 2; wet = 5; kind = 3; break;
                case SNOW: clouds = 2; wet = 6; kind = 2; break;
                default: clouds = 7; wet = 0; kind = 1; break;
            }
            // Zug nach Osten, leicht nach Süden. Anteil der Kartenbreite pro Sekunde.
            float speed = w == WIND ? 0.06f : w == STORM ? 0.03f : 0.016f;
            windX = speed;
            windY = speed * 0.25f;
            cells = new float[clouds + wet][];
            for (int k = 0; k < cells.length; k++) {
                boolean cloud = k < clouds;
                float[] c = new float[6 + BLOBS * 3];
                c[0] = r.nextFloat() * 1.7f - 0.35f;
                c[1] = r.nextFloat() * 1.2f - 0.1f;
                if (k == clouds && wet > 0) {
                    // Die erste Regenzelle zieht bald über das Haus in der Mitte
                    c[0] = 0.32f;
                    c[1] = 0.45f;
                }
                c[2] = cloud ? (w == SUN ? 0.07f : 0.1f + r.nextFloat() * 0.09f)
                    : 0.09f + r.nextFloat() * 0.08f;
                c[3] = cloud ? 0 : kind;
                int levels = COLORS[(int) c[3]].length;
                if (cloud) {
                    c[4] = r.nextFloat() < 0.4f ? 1 : 0;
                } else if (kind == 3) {
                    c[4] = r.nextFloat() < 0.5f ? 3 : 2;
                } else {
                    float x = r.nextFloat();
                    c[4] = x < 0.3f ? levels - 1 : x < 0.7f ? 1 : 0;
                }
                c[5] = r.nextFloat() * 6;
                // Flecken nach Abstand zur Mitte: die inneren tragen die stärkeren Farben
                for (int b = 0; b < BLOBS; b++) {
                    double a = r.nextFloat() * 2 * Math.PI;
                    float dist = b == 0 ? 0 : 0.2f + 0.06f * b + 0.1f * r.nextFloat();
                    c[6 + b * 3] = (float) Math.cos(a) * dist;
                    c[7 + b * 3] = (float) Math.sin(a) * dist * 0.8f;
                    c[8 + b * 3] = b == 0 ? 0.75f : 0.4f + r.nextFloat() * 0.3f;
                }
                cells[k] = c;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() != MotionEvent.ACTION_DOWN) return true;
            float w = getWidth();
            float h = getHeight();
            if (e.getY() > h * 0.765f) {
                int k = (int) ((e.getX() - w * 0.03f) / (w * 0.94f / 5));
                if (k >= 0 && k < 5 && k != selected) choose(k);
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            long now = System.nanoTime();
            float dt = last == 0 ? 0 : Math.min(0.05f, (now - last) / 1e9f);
            last = now;
            time += dt;
            float w = getWidth();
            float h = getHeight();
            float s = w / 720f;

            c.drawColor(0xFFF3F7FB);
            p.setTextAlign(Paint.Align.CENTER);
            p.setFakeBoldText(true);
            p.setTextSize(54 * s);
            p.setColor(0xFF34495E);
            c.drawText("Wetter", w / 2, h * 0.095f, p);
            p.setFakeBoldText(false);

            today(c, w, h, s);

            p.setTextAlign(Paint.Align.LEFT);
            p.setFakeBoldText(true);
            p.setTextSize(32 * s);
            p.setColor(0xFF34495E);
            c.drawText("Regenradar", w * 0.06f, h * 0.418f, p);
            p.setFakeBoldText(false);
            radar(c, w * 0.05f, h * 0.432f, w * 0.95f, h * 0.745f, s);

            panel(c, w, h, s);
            if (running) postInvalidateOnAnimation();
        }

        /** Himmelblaue Karte mit leichtem Schatten in box. Auf Weiß wären weiße Wolken unsichtbar. */
        private void card(Canvas c, float r, float s) {
            p.setColor(0x14000000);
            box.offset(0, 4 * s);
            c.drawRoundRect(box, r, r, p);
            box.offset(0, -4 * s);
            p.setColor(0xFFCFE6F8);
            c.drawRoundRect(box, r, r, p);
        }

        /** Das Wetter des gewählten Tages: großes Symbol, Temperatur, Wort. */
        private void today(Canvas c, float w, float h, float s) {
            int wx = days[selected][0];
            int t = days[selected][1];
            box.set(w * 0.05f, h * 0.15f, w * 0.95f, h * 0.37f);
            card(c, 36 * s, s);
            float top = box.top;
            icon(c, p, path, wx, w * 0.28f, box.centerY() + 4 * s, 2.1f * s);
            float tx = w * 0.53f;
            p.setTextAlign(Paint.Align.LEFT);
            p.setTextSize(36 * s);
            p.setColor(0xFF5C6B7A);
            c.drawText(longLabels[selected], tx, top + 64 * s, p);
            p.setFakeBoldText(true);
            p.setTextSize(124 * s);
            p.setColor(t >= 15 ? 0xFFE5484D : t >= 5 ? 0xFFF08C00 : 0xFF2F7FD8);
            c.drawText(t + "°", tx, top + 184 * s, p);
            p.setFakeBoldText(false);
            p.setTextSize(46 * s);
            p.setColor(0xFF34495E);
            c.drawText(NAMES[wx], tx, top + 246 * s, p);
        }

        private void radar(Canvas c, float x0, float y0, float x1, float y1, float s) {
            float mw = x1 - x0;
            float mh = y1 - y0;
            float rr = 30 * s;
            box.set(x0, y0, x1, y1);
            c.save();
            clip.rewind();
            clip.addRoundRect(box, rr, rr, Path.Direction.CW);
            c.clipPath(clip);
            map(c, x0, y0, mw, mh, s);

            // Jede Farbstufe deckend malen und alles zusammen halb durchsichtig auf die Karte legen,
            // so werden überlappende Flecken nicht dunkler.
            int save = c.saveLayerAlpha(box, 210);
            for (int pass = 0; pass < 2; pass++) {
                for (int level = 0; level < 4; level++) {
                    for (float[] cell : cells) {
                        boolean cloud = cell[3] == 0;
                        if (cloud != (pass == 0) || cell[4] < level) continue;
                        p.setColor(COLORS[(int) cell[3]][level]);
                        float cx = x0 + wrap(cell[0] + windX * time) * mw;
                        float cy = y0 + wrap(cell[1] + windY * time) * mh;
                        float big = cell[2] * mw * (1 + 0.06f * (float) Math.sin(time * 0.8f + cell[5]));
                        float shrink = 1 - 0.22f * level;
                        int blobs = BLOBS - 2 * level;
                        for (int b = 0; b < blobs; b++) {
                            c.drawCircle(cx + cell[6 + b * 3] * big, cy + cell[7 + b * 3] * big,
                                cell[8 + b * 3] * big * shrink, p);
                        }
                    }
                }
            }
            c.restoreToCount(save);

            if (days[selected][0] == STORM) lightning(c, x0, y0, mw, mh, s);
            home(c, x0 + mw / 2, y0 + mh / 2, s);
            legend(c, x0 + 16 * s, y1 - 16 * s, s);
            c.restore();

            box.set(x0, y0, x1, y1);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4 * s);
            p.setColor(0xFFCFE6F8);
            c.drawRoundRect(box, rr, rr, p);
            p.setStyle(Paint.Style.FILL);
        }

        /** Eine ausgedachte Landkarte: Wiesen, Wald, See, Fluss, Straßen, Orte. */
        private void map(Canvas c, float x0, float y0, float mw, float mh, float s) {
            p.setColor(0xFFE6F0DC);
            c.drawRect(box, p);
            p.setColor(0xFFD2E5C3);
            c.drawCircle(x0 + mw * 0.16f, y0 + mh * 0.24f, mw * 0.09f, p);
            c.drawCircle(x0 + mw * 0.25f, y0 + mh * 0.33f, mw * 0.07f, p);
            c.drawCircle(x0 + mw * 0.82f, y0 + mh * 0.78f, mw * 0.1f, p);
            c.drawCircle(x0 + mw * 0.71f, y0 + mh * 0.86f, mw * 0.06f, p);
            p.setColor(0xFFA9D4F0);
            c.drawOval(x0 + mw * 0.66f, y0 + mh * 0.12f, x0 + mw * 0.86f, y0 + mh * 0.32f, p);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(9 * s);
            path.rewind();
            path.moveTo(x0 - 10 * s, y0 + mh * 0.74f);
            path.cubicTo(x0 + mw * 0.25f, y0 + mh * 0.56f, x0 + mw * 0.4f, y0 + mh * 0.96f,
                x0 + mw * 0.6f, y0 + mh * 0.72f);
            path.cubicTo(x0 + mw * 0.7f, y0 + mh * 0.6f, x0 + mw * 0.7f, y0 + mh * 0.4f,
                x0 + mw * 0.75f, y0 + mh * 0.3f);
            c.drawPath(path, p);

            p.setColor(0xFFFFFFFF);
            p.setStrokeWidth(6 * s);
            path.rewind();
            path.moveTo(x0 - 10 * s, y0 + mh * 0.44f);
            path.cubicTo(x0 + mw * 0.3f, y0 + mh * 0.5f, x0 + mw * 0.7f, y0 + mh * 0.46f,
                x0 + mw + 10 * s, y0 + mh * 0.58f);
            c.drawPath(path, p);
            path.rewind();
            path.moveTo(x0 + mw * 0.42f, y0 - 10 * s);
            path.cubicTo(x0 + mw * 0.55f, y0 + mh * 0.3f, x0 + mw * 0.45f, y0 + mh * 0.7f,
                x0 + mw * 0.56f, y0 + mh + 10 * s);
            c.drawPath(path, p);
            p.setStyle(Paint.Style.FILL);

            p.setColor(0xFFEBCFB2);
            float[] towns = {0.2f, 0.62f, 0.85f, 0.45f, 0.36f, 0.16f, 0.88f, 0.12f};
            for (int k = 0; k < towns.length; k += 2) {
                float tx = x0 + mw * towns[k];
                float ty = y0 + mh * towns[k + 1];
                c.drawCircle(tx, ty, 13 * s, p);
                c.drawCircle(tx + 12 * s, ty + 6 * s, 9 * s, p);
            }
        }

        /** Das eigene Haus in der Mitte der Karte, mit einem Ring, der sich ausbreitet. */
        private void home(Canvas c, float x, float y, float s) {
            float ph = (time % 2.2f) / 2.2f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4 * s);
            p.setColor(0xE5484D | ((int) ((1 - ph) * 170) << 24));
            c.drawCircle(x, y, (26 + 50 * ph) * s, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x33000000);
            c.drawCircle(x, y + 3 * s, 26 * s, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(x, y, 26 * s, p);
            p.setColor(0xFFFFC56B);
            c.drawRect(x - 11 * s, y - 3 * s, x + 11 * s, y + 14 * s, p);
            p.setColor(0xFF8A5A3B);
            c.drawRect(x - 3 * s, y + 4 * s, x + 4 * s, y + 14 * s, p);
            p.setColor(0xFFE5484D);
            path.rewind();
            path.moveTo(x - 17 * s, y - 1 * s);
            path.lineTo(x, y - 17 * s);
            path.lineTo(x + 17 * s, y - 1 * s);
            path.close();
            c.drawPath(path, p);
        }

        /** Alle 1,8 Sekunden blitzt es kurz in einer der Gewitterzellen. */
        private void lightning(Canvas c, float x0, float y0, float mw, float mh, float s) {
            if (time % 1.8f > 0.3f) return;
            int storms = 0;
            for (float[] cell : cells) if (cell[3] == 3 && cell[4] >= 3) storms++;
            if (storms == 0) return;
            int pick = (int) (time / 1.8f) % storms;
            for (float[] cell : cells) {
                if (cell[3] != 3 || cell[4] < 3 || pick-- > 0) continue;
                float cx = x0 + wrap(cell[0] + windX * time) * mw;
                float cy = y0 + wrap(cell[1] + windY * time) * mh;
                p.setColor(0xFF5D4A00);
                bolt(c, p, path, cx + 2 * s, cy - 23 * s, s);
                p.setColor(0xFFFFE066);
                bolt(c, p, path, cx, cy - 25 * s, s);
                return;
            }
        }

        /** Kleine Erklärung unten links: welche Farbe was bedeutet. */
        private void legend(Canvas c, float x, float bottom, float s) {
            int[] cols;
            String[] words;
            switch (days[selected][0]) {
                case RAIN: cols = new int[] {0xFF9AD3F5, 0xFF2059C2}; words = new String[] {"leicht", "stark"}; break;
                case STORM: cols = new int[] {0xFF4A9BE6, 0xFFE5484D}; words = new String[] {"Regen", "Gewitter"}; break;
                case SNOW: cols = new int[] {0xFFC9BCF2}; words = new String[] {"Schnee"}; break;
                case SUN: cols = new int[0]; words = new String[] {"Kein Regen"}; break;
                default: cols = new int[] {0xFFA9B5C1}; words = new String[] {"Wolken"}; break;
            }
            p.setTextSize(26 * s);
            p.setTextAlign(Paint.Align.LEFT);
            float width = 16 * s;
            for (int k = 0; k < words.length; k++) {
                if (k < cols.length) width += 26 * s;
                width += p.measureText(words[k]) + 18 * s;
            }
            box.set(x, bottom - 46 * s, x + width, bottom);
            p.setColor(0xE6FFFFFF);
            c.drawRoundRect(box, 23 * s, 23 * s, p);
            float cx = x + 16 * s;
            for (int k = 0; k < words.length; k++) {
                if (k < cols.length) {
                    p.setColor(cols[k]);
                    c.drawCircle(cx + 9 * s, bottom - 23 * s, 9 * s, p);
                    cx += 26 * s;
                }
                p.setColor(0xFF34495E);
                c.drawText(words[k], cx, bottom - 14 * s, p);
                cx += p.measureText(words[k]) + 18 * s;
            }
        }

        /** Die fünf Tage zum Antippen. */
        private void panel(Canvas c, float w, float h, float s) {
            float top = h * 0.765f;
            float bottom = h * 0.985f;
            box.set(w * 0.03f, top, w * 0.97f, bottom);
            card(c, 32 * s, s);
            float cw = w * 0.94f / 5;
            for (int k = 0; k < 5; k++) {
                float x0 = w * 0.03f + k * cw;
                if (k == selected) {
                    p.setColor(0xFFFFE9A8);
                    c.drawRoundRect(x0 + 6 * s, top + 8 * s, x0 + cw - 6 * s, bottom - 8 * s, 26 * s,
                        26 * s, p);
                }
                float cx = x0 + cw / 2;
                p.setColor(0xFF34495E);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTextSize(30 * s);
                p.setFakeBoldText(k == 0);
                c.drawText(labels[k], cx, top + 52 * s, p);
                p.setFakeBoldText(false);
                icon(c, p, path, days[k][0], cx, (top + bottom) / 2, 0.9f * s);
                p.setColor(0xFF34495E);
                p.setTextSize(36 * s);
                c.drawText(days[k][1] + "°", cx, bottom - 28 * s, p);
            }
        }
    }
}
