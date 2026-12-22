package de.kungfubrot.tierfon;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Das Schaf: weiße Wolle, große Augen, Schlappohren. Steht unter dem Regenbogen und blökt. */
final class Sheep extends Animal {
    private static final int INK_WOOL = 0xFF8E84AC;
    private static final int INK = 0xFF8A4C50;
    private static final int WOOL = 0xFFFFFDF8;
    private static final int FACE = 0xFFFFE6D6;
    private static final int LEGS = 0xFFF6D3C2;
    private static final int HOOF = 0xFF9A6A62;
    private static final int INNER = 0xFFF7B9C6;
    private static final int NOSE = 0xFFF29BAE;
    private static final int IRIS = 0xFF1E8C86;
    private static final int LASH = 0xFF2A2430;

    @Override
    short[] makeSound(Random r, int i) {
        return sound(r, i);
    }

    /** Die Laute des Schafs. Statisch, damit sie sich auch am PC als WAV prüfen lassen. */
    static short[] sound(Random r, int i) {
        switch (i) {
            case HAPPY:
                return Synth.finish(Synth.join(0.08f, baa(r, 0.3f, 1.2f, 0.1f),
                    baa(r, 0.36f, 1.14f, 0.1f)), 0.5f);
            case STARTLE:
                return Synth.finish(baa(r, 0.45f, 1.35f, 0.3f), 0.55f);
            case 4:
            case 5:
                return Synth.finish(Synth.join(0.06f, baa(r, 0.4f, 1.05f, 0.12f),
                    baa(r, 0.55f, 0.95f, 0.12f)), 0.5f);
            default:
                return Synth.finish(baa(r, Synth.rnd(r, 0.55f, 1f), Synth.rnd(r, 0.92f, 1.08f),
                    0.12f), 0.5f);
        }
    }

    /**
     * Mäh: mit einem m anfangen, dann ein zitterndes ä, am Ende sinkt die Stimme. Das Zittern
     * (Tonhöhe und Lautstärke im selben Takt) macht das Blöken aus.
     */
    private static float[] baa(Random r, float d, float p, float rough) {
        Call c = new Call(d);
        float f = 330 * p;
        c.f0 = Curve.of(0, f * 0.85f, 0.1f, f * 1.05f, 0.5f * d, f, d, f * 0.8f);
        c.voice = Curve.of(0, 0, 0.04f, 0.45f, 0.09f, 1, 0.75f * d, 0.85f, d, 0);
        c.breath = Curve.of(0, 0.02f, d, 0.1f);
        c.f1 = Curve.of(0, 280, 0.08f, 760, 0.7f * d, 720, d, 600);
        c.f2 = Curve.of(0, 1150, 0.08f, 1700, d, 1800);
        c.f3 = Curve.of(0, 2600);
        c.wobble = Curve.of(0, 0.01f, 0.12f, 0.045f, d, 0.05f);
        c.wobbleHz = Synth.rnd(r, 6.5f, 8.5f);
        c.pulse = Curve.of(0, 0, 0.12f, 0.45f, d, 0.55f);
        c.pulseHz = c.wobbleHz;
        c.rough = rough;
        c.nasal = 0.3f;
        c.bright = 0.7f;
        return Synth.render(c, r);
    }

    @Override
    String id() {
        return "sheep";
    }

    @Override
    float mouthY() {
        return 30;
    }

    @Override
    void drawIcon(Canvas c) {
        c.scale(0.29f, 0.29f);
        c.translate(0, -16);
        draw(c);
    }

    @Override
    void drawScenery(Canvas c, float w, float h) {
        float s = w / 720f;
        sky(c, w, h, 0xFF7CCBF8, 0xFFEAF8FF, 0.58f);
        // Regenbogen
        int[] bands = {0xFFFF9A9A, 0xFFFFC98A, 0xFFFFEE9A, 0xFFAFE8B0, 0xFFA2D0FF, 0xFFD0B8FF};
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(19 * s);
        for (int i = 0; i < bands.length; i++) {
            float rr = w * 0.6f - i * 18 * s;
            paint.setColor(bands[i]);
            c.drawArc(w * 0.6f - rr, h * 0.6f - rr, w * 0.6f + rr, h * 0.6f + rr, 180, 180,
                false, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        hill(c, w * 0.85f, h * 0.64f, w * 0.62f, h * 0.13f, 0xFFB5E3A0);
        hill(c, w * 0.08f, h * 0.63f, w * 0.55f, h * 0.11f, 0xFF9DD686);
        tree(c, w * 0.9f, h * 0.555f, 1.05f * s, 5);
        bush(c, w * 0.7f, h * 0.575f, 0.6f * s, 0xFF63BE5C);
        ground(c, w, h, 0.59f, 0xFFA5DF86, 0xFF62B052);
        oval(c, w * 0.5f, h * 0.755f, w * 0.44f, h * 0.05f, 0x30FFFFFF);
        meadow(c, w, h, 0xFFFFFFFF, 0xFFFFE066);
    }

    @Override
    void drawLife(Canvas c, float w, float h) {
        float s = w / 720f;
        sun(c, w * 0.14f, h * 0.085f, w * 0.07f);
        clouds(c, w, h, 2, 9, 0.125f, 0.08f);
        // Ein kleines Schaf in der Ferne, das grast
        float fx = w * 0.13f;
        float fy = h * 0.565f;
        float nod = (float) Math.max(0, Math.sin(time * 0.9)) * 7 * s;
        stroke(0xFF5E4A4E, 6 * s);
        c.drawLine(fx - 14 * s, fy + 10 * s, fx - 14 * s, fy + 32 * s, paint);
        c.drawLine(fx + 14 * s, fy + 10 * s, fx + 14 * s, fy + 32 * s, paint);
        oval(c, fx, fy, 35 * s, 25 * s, INK_WOOL);
        oval(c, fx, fy, 32 * s, 22 * s, WOOL);
        oval(c, fx + 30 * s, fy + 2 * s + nod, 13 * s, 15 * s, 0xFF5E4A4E);
        butterfly(c, w, h, 0.4f, 0xFFFF9EC4);
    }

    @Override
    void draw(Canvas c) {
        float puff = (float) Math.sin(time * 2) * 0.015f + bounce * 0.04f;

        shadow(c, 326, 220);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        jump(c, 326);
        // Schwänzchen wackelt
        c.save();
        c.translate((float) Math.sin(time * 6) * (4 + mouth * 8), 0);
        sprite(c, TAIL, 160, 48, 246, 132, g -> merged(g, INK_WOOL, 5, () -> {
            ball(g, 196, 96, 28, 26, WOOL);
            ball(g, 214, 78, 22, 22, WOOL);
        }));
        c.restore();
        // Beine: hinten etwas dunkler und kürzer
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.translate(sx * 112, 0);
            sprite(c, BACK_LEG, -38, 190, 38, 316, g ->
                leg(g, 0, 200, 306, 40, mix(LEGS, 0xFF1A2238, 0.14f), HOOF, INK));
            c.restore();
        }
        for (int sx = -1; sx <= (waving > 0 ? 0 : 1); sx += 2) {
            c.save();
            c.translate(sx * 52, 0);
            frontLeg(c);
            c.restore();
        }
        // Wollkörper: ein Kranz aus Bällchen, innen glatt, mit Löckchen
        c.save();
        c.scale(1 + puff, 1 - puff, 0, 180);
        sprite(c, BODY, -206, -2, 206, 278, g -> {
            merged(g, INK_WOOL, 5, () -> {
                for (int k = 0; k < 11; k++) {
                    double a = Math.PI * 2 * (k + 0.5) / 11;
                    ball(g, (float) Math.cos(a) * 146, 138 + (float) Math.sin(a) * 84, 52, 48, WOOL);
                }
                oval(g, 0, 138, 158, 94, WOOL);
            });
            curl(g, -96, 128, 17);
            curl(g, 92, 116, 17);
            curl(g, -58, 192, 15);
            curl(g, 46, 200, 17);
            curl(g, -4, 150, 14);
        });
        c.restore();
        if (waving > 0) {
            c.save();
            c.translate(62 + wave() * 52, -10 - wave() * 26);
            c.rotate(waveAngle(), 0, 222);
            frontLeg(c);
            c.restore();
        }

        c.save();
        c.rotate(tilt, 0, 40);
        // Schlappohren: hängen, heben sich beim Zuhören etwas
        float flap = (float) Math.sin(time * 1.6) * 3
            + (float) Math.max(0, Math.sin(time * 0.8) - 0.94) * 260;
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.translate(sx * 112, 0);
            c.rotate(sx * (108 - attention * 34 - Math.min(1, scared * 2) * 40 + flap), 0, -138);
            sprite(c, EAR, -52, -246, 52, -112, g -> {
                merged(g, INK, 5, () -> ear(g, 0, -124, 36, 112, FACE));
                ear(g, 0, -136, 20, 80, INNER);
            });
            c.restore();
        }
        // Kopf: oben breit, unten schmalere Schnauze mit Herznase
        sprite(c, HEAD, -152, -234, 152, 56, g -> {
            merged(g, INK, 5, () -> {
                ball(g, 0, -34, 100, 80, FACE);
                ball(g, 0, -112, 142, 112, FACE);
                oval(g, -6, -100, 126, 100, FACE);
                oval(g, -4, -50, 88, 72, FACE);
            });
            cheek(g, -72, -27, 23);
            cheek(g, 72, -27, 23);
            path.rewind();
            path.moveTo(0, 6);
            path.cubicTo(-34, -14, -20, -34, 0, -22);
            path.cubicTo(20, -34, 34, -14, 0, 6);
            path.close();
            merged(g, INK, 3, () -> fillPath(g, NOSE, 0, -12, 24, 18));
        });
        for (int sx = -1; sx <= 1; sx += 2) {
            eye(c, sx * 62, -92, 45, IRIS, FACE);
            lashes(c, sx * 62, -92, 45, sx, LASH);
        }
        // Wollmütze mit Locke obendrauf
        sprite(c, HAIR, -172, -322, 172, -128, g -> {
            merged(g, INK_WOOL, 5, () -> {
                ball(g, 8, -284, 30, 28, WOOL);
                for (int k = -3; k <= 3; k++) ball(g, k * 40, -230 + k * k * 6, 42, 36, WOOL);
            });
            curl(g, -62, -224, 14);
            curl(g, 4, -234, 15);
            curl(g, 70, -222, 14);
        });
        mouthShape(c, 0, 22, 28, 38, INK);
        c.restore();
        c.restore();
    }

    private void frontLeg(Canvas c) {
        sprite(c, FRONT_LEG, -42, 196, 42, 338, g -> leg(g, 0, 206, 326, 46, LEGS, HOOF, INK));
    }

    /** Eine kleine Locke auf der Wolle. */
    private void curl(Canvas c, float x, float y, float r) {
        stroke(0xFFC9C3DA, 5);
        c.drawArc(x - r, y - r, x + r, y + r, 150, 230, false, paint);
        c.drawArc(x - r * 0.1f, y - r * 0.5f, x + r, y + r * 0.6f, 20, 170, false, paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
