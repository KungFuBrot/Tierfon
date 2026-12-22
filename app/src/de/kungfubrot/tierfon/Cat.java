package de.kungfubrot.tierfon;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Die graue Katze mit lila Augen: sitzt im Kinderzimmer, miaut, gurrt, schnurrt und faucht. */
final class Cat extends Animal {
    private static final int GREY = 0xFF9A9CB4;
    private static final int DARK = 0xFF6E708C;
    private static final int LIGHT = 0xFFE6E7F2;
    private static final int INNER = 0xFFFFB9CC;
    private static final int NOSE = 0xFFFF8FAE;
    private static final int INK = 0xFF3E3C54;
    private static final int IRIS = 0xFFA048D0;
    private static final int COLLAR = 0xFFFFB53C;

    Cat() {
        slit = 1;
    }

    @Override
    short[] makeSound(Random r, int i) {
        return sound(r, i);
    }

    /** Die Laute der Katze. Statisch, damit sie sich auch am PC als WAV prüfen lassen. */
    static short[] sound(Random r, int i) {
        switch (i) {
            case HAPPY:
                return Synth.finish(Synth.join(0.1f, trill(r), purr(r, 1.6f)), 0.45f);
            case STARTLE:
                return Synth.finish(hiss(r), 0.5f);
            case 4:
                return Synth.finish(Synth.join(0.12f, mew(r), mew(r)), 0.5f);
            case 5:
                return Synth.finish(trill(r), 0.5f);
            case 6:
                return Synth.finish(purr(r, 2.2f), 0.4f);
            default:
                return Synth.finish(meow(r), 0.5f);
        }
    }

    /**
     * Miau („m-i-a-u“): Der Mund ist erst zu und summt, öffnet sich über „i“ zu „a“ und schließt
     * sich zum „u“. Die Tonhöhe steigt dabei und fällt am Ende ab. Die Resonanzen liegen etwa
     * anderthalbmal so hoch wie beim Menschen, weil der Mundraum der Katze kleiner ist.
     */
    private static float[] meow(Random r) {
        float d = Synth.rnd(r, 0.6f, 0.9f);
        float p = Synth.rnd(r, 0.9f, 1.12f);
        Call c = new Call(d);
        c.f0 = Curve.of(0, 480 * p, 0.08f * d, 560 * p, 0.35f * d, 760 * p, 0.6f * d, 700 * p,
            0.85f * d, 560 * p, d, 470 * p);
        c.voice = Curve.of(0, 0, 0.04f, 0.35f, 0.12f * d, 0.5f, 0.28f * d, 1, 0.7f * d, 0.9f,
            0.9f * d, 0.5f, d, 0);
        c.mouth = Curve.of(0, 0, 0.1f * d, 0.1f, 0.3f * d, 1, 0.75f * d, 0.9f, d, 0.35f);
        c.f1 = Curve.of(0, 500, 0.12f * d, 600, 0.35f * d, 1250, 0.65f * d, 1100, d, 650);
        c.f2 = Curve.of(0, 2500, 0.15f * d, 2600, 0.38f * d, 2000, 0.7f * d, 1700, d, 1200);
        c.f3 = Curve.of(0, 3900, 0.4f * d, 3700, d, 3300);
        c.breath = Curve.of(0, 0.02f, 0.8f * d, 0.03f, d, 0.06f);
        c.wobble = Curve.of(0, 0.008f);
        c.wobbleHz = 5.5f;
        c.rough = 0.12f;
        c.bright = 0.75f;
        return Synth.sing(c, r);
    }

    /** Kurzes, hohes „Mi“ wie von einem Kätzchen. */
    private static float[] mew(Random r) {
        float d = Synth.rnd(r, 0.22f, 0.32f);
        float p = Synth.rnd(r, 0.95f, 1.1f);
        Call c = new Call(d);
        c.f0 = Curve.of(0, 780 * p, 0.4f * d, 960 * p, d, 800 * p);
        c.voice = Curve.of(0, 0, 0.03f, 1, 0.7f * d, 0.9f, d, 0);
        c.mouth = Curve.of(0, 0.2f, 0.25f * d, 1, d, 0.7f);
        c.f1 = Curve.of(0, 650, 0.4f * d, 1150, d, 900);
        c.f2 = Curve.of(0, 2700, 0.4f * d, 2300, d, 2000);
        c.f3 = Curve.of(0, 4000);
        c.breath = Curve.of(0, 0.02f);
        c.bright = 0.8f;
        return Synth.sing(c, r);
    }

    /** Gurren zur Begrüßung („Brrrp“): mit fast geschlossenem Mund, die Stimme rollt und steigt. */
    private static float[] trill(Random r) {
        float d = Synth.rnd(r, 0.32f, 0.42f);
        float p = Synth.rnd(r, 0.95f, 1.1f);
        Call c = new Call(d);
        c.f0 = Curve.of(0, 380 * p, d, 600 * p);
        c.voice = Curve.of(0, 0, 0.03f, 1, 0.8f * d, 1, d, 0);
        c.pulse = Curve.of(0, 0.85f);
        c.pulseHz = 26;
        c.mouth = Curve.of(0, 0.25f, d, 0.6f);
        c.f1 = Curve.of(0, 500, d, 800);
        c.f2 = Curve.of(0, 1600, d, 2100);
        c.f3 = Curve.of(0, 3500);
        c.bright = 0.6f;
        return Synth.sing(c, r);
    }

    /**
     * Schnurren: rund 25 kurze Stimmstöße pro Sekunde, beim Ausatmen lauter und etwas schneller
     * als beim Einatmen, dazwischen eine winzige Pause.
     */
    private static float[] purr(Random r, float dur) {
        int n = (int) (dur * Synth.RATE);
        float[] x = new float[n];
        float cycle = Synth.rnd(r, 0.95f, 1.15f);
        double at = 0.01;
        while (at < dur) {
            double pos = (at % cycle) / cycle;
            double amp;
            double rate;
            if (pos < 0.55) {
                amp = Math.sqrt(Math.sin(Math.PI * pos / 0.55));
                rate = 26;
            } else if (pos < 0.62) {
                amp = 0;
                rate = 26;
            } else if (pos < 0.95) {
                amp = 0.55 * Math.sqrt(Math.sin(Math.PI * (pos - 0.62) / 0.33));
                rate = 23;
            } else {
                amp = 0;
                rate = 23;
            }
            int start = (int) (at * Synth.RATE);
            int len = (int) (0.012 * Synth.RATE);
            for (int j = 0; j < len && start + j < n; j++) {
                double e = Math.exp(-j / (0.004 * Synth.RATE));
                x[start + j] += (float) (amp * ((j == 0 ? 2 : 0) + (r.nextFloat() * 2 - 1) * e));
            }
            at += 1.0 / (rate * Synth.rnd(r, 0.96f, 1.04f));
        }
        Synth.Biquad low = new Synth.Biquad();
        Synth.Biquad mid = new Synth.Biquad();
        low.bandpass(230, 1.1);
        mid.bandpass(650, 1.6);
        float[] out = new float[n];
        for (int i = 0; i < n; i++) out[i] = (float) (low.run(x[i]) + 0.5 * mid.run(x[i]));
        return out;
    }

    /** Fauchen: scharfes Rauschen mit einem kurzen Spucken am Anfang. */
    private static float[] hiss(Random r) {
        float d = Synth.rnd(r, 0.55f, 0.75f);
        Curve none = Curve.of(0, 0);
        float[] a = Synth.noise(d, 5200, 0.8f, Curve.of(0, 0, 0.02f, 1, 0.35f, 0.75f, d, 0),
            none, 1, r);
        Synth.add(a, Synth.noise(d, 2600, 1.2f, Curve.of(0, 0, 0.02f, 0.6f, d, 0), none, 1, r),
            0, 1);
        Synth.add(a, Synth.noise(0.04f, 3000, 0.5f, Curve.of(0, 1.6f, 0.04f, 0), none, 1, r), 0, 1);
        return a;
    }

    @Override
    String id() {
        return "cat";
    }

    @Override
    float mouthY() {
        return -30;
    }

    @Override
    void drawIcon(Canvas c) {
        c.scale(0.28f, 0.28f);
        c.translate(-12, -16);
        draw(c);
    }

    @Override
    void drawScenery(Canvas c, float w, float h) {
        float s = w / 720f;
        // Kinderzimmer: Tapete mit Punkten, Fenster, Holzboden, Teppich
        sky(c, w, h, 0xFFFFEFD6, 0xFFFFDDBE, 0.65f);
        paint.setColor(0x40F09A6A);
        for (int i = 0; i < 7; i++) {
            for (int k = 0; k < 7; k++) {
                c.drawCircle(w * (0.08f + k * 0.15f + (i % 2) * 0.075f), h * (0.05f + i * 0.09f),
                    8 * s, paint);
            }
        }
        // Fenster mit Hügel und Vorhang
        float x0 = w * 0.09f;
        float x1 = w * 0.43f;
        float y0 = h * 0.07f;
        float y1 = h * 0.3f;
        round(c, x0 - 20 * s, y0 - 20 * s, x1 + 20 * s, y1 + 20 * s, 14 * s, 0xFFB98A5E);
        round(c, x0 - 15 * s, y0 - 15 * s, x1 + 15 * s, y1 + 15 * s, 10 * s, 0xFFFFFFFF);
        fill(c, x0, y0, x1, y1, 0xFF9AD6FB);
        c.save();
        c.clipRect(x0, y0, x1, y1);
        hill(c, x0 + 60 * s, y1 + 10 * s, 170 * s, 70 * s, 0xFF9DD686);
        c.restore();
        // Bild an der Wand: ein gemalter Fisch
        round(c, w * 0.62f, h * 0.115f, w * 0.89f, h * 0.245f, 12 * s, 0xFF9A6A40);
        round(c, w * 0.64f, h * 0.126f, w * 0.87f, h * 0.234f, 6 * s, 0xFFD8F1FF);
        float fx = w * 0.745f;
        float fy = h * 0.18f;
        merged(c, 0xFFB0521A, 4 * s, () -> {
            path.rewind();
            path.moveTo(fx + 30 * s, fy);
            path.lineTo(fx + 66 * s, fy - 24 * s);
            path.lineTo(fx + 66 * s, fy + 24 * s);
            path.close();
            fillPath(c, 0xFFFFA445, fx + 50 * s, fy, 24 * s, 24 * s);
            ball(c, fx, fy, 44 * s, 26 * s, 0xFFFFA445);
        });
        oval(c, fx - 22 * s, fy - 6 * s, 7 * s, 8 * s, WHITE);
        oval(c, fx - 23 * s, fy - 5 * s, 4 * s, 5 * s, 0xFF30201A);
        stroke(0xFFB0521A, 3 * s);
        c.drawArc(fx - 14 * s, fy - 14 * s, fx + 10 * s, fy + 14 * s, -60, 120, false, paint);
        paint.setStyle(Paint.Style.FILL);
        // Boden mit Dielen und Fußleiste
        ground(c, w, h, 0.62f, 0xFFE2B07A, 0xFFBD8656);
        fill(c, 0, h * 0.605f, w, h * 0.624f, 0xFFFFF6EA);
        fill(c, 0, h * 0.624f, w, h * 0.627f, 0xFFA8764A);
        stroke(0x40704A2A, 4 * s);
        for (int i = 1; i < 6; i++) {
            float y = h * (0.627f + i * 0.066f);
            c.drawLine(0, y, w, y, paint);
            for (int k = 0; k < 3; k++) {
                float x = w * ((i * 0.37f + k * 0.4f) % 1.1f);
                c.drawLine(x, y, x, y - h * 0.066f, paint);
            }
        }
        // Teppich
        oval(c, w * 0.5f, h * 0.775f, w * 0.475f, h * 0.066f, 0xFF7E62B4);
        oval(c, w * 0.5f, h * 0.773f, w * 0.465f, h * 0.061f, 0xFFC4A8F0);
        oval(c, w * 0.5f, h * 0.773f, w * 0.41f, h * 0.05f, 0xFFFFF3FF);
        oval(c, w * 0.5f, h * 0.773f, w * 0.385f, h * 0.045f, 0xFFD6C0F7);
        // Pflanze links
        float px = w * 0.1f;
        float py = h * 0.68f;
        for (int k : new int[] {-2, 2, -1, 1, 0}) {
            c.save();
            c.rotate(k * 24, px, py - 40 * s);
            merged(c, 0xFF2F7A3C, 4 * s, () ->
                ball(c, px, py - 94 * s, 17 * s, 50 * s, k % 2 == 0 ? 0xFF55AF50 : 0xFF72C766));
            c.restore();
        }
        merged(c, 0xFF8A3A1C, 4 * s, () -> {
            path.rewind();
            path.moveTo(px - 42 * s, py - 44 * s);
            path.lineTo(px + 42 * s, py - 44 * s);
            path.lineTo(px + 31 * s, py + 14 * s);
            path.lineTo(px - 31 * s, py + 14 * s);
            path.close();
            fillPath(c, 0xFFF0855A, px, py - 18 * s, 44 * s, 34 * s);
        });
    }

    private void round(Canvas c, float x0, float y0, float x1, float y1, float r, int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        c.drawRoundRect(x0, y0, x1, y1, r, r, paint);
    }

    @Override
    void drawLife(Canvas c, float w, float h) {
        float s = w / 720f;
        // Wolke hinter dem Fenster, davor das Fensterkreuz
        float x0 = w * 0.09f;
        float x1 = w * 0.43f;
        float y0 = h * 0.07f;
        float y1 = h * 0.3f;
        c.save();
        c.clipRect(x0, y0, x1, y1);
        cloud(c, x0 + ((time * 12 + 180 * s) % (x1 - x0 + 200 * s)) - 100 * s, y0 + (y1 - y0) * 0.36f,
            0.75f * s);
        c.restore();
        fill(c, (x0 + x1) / 2 - 6 * s, y0, (x0 + x1) / 2 + 6 * s, y1, WHITE);
        fill(c, x0, (y0 + y1) / 2 - 6 * s, x1, (y0 + y1) / 2 + 6 * s, WHITE);
        // Wollknäuel, das hin und her rollt
        float yx = w * (0.87f + 0.045f * (float) Math.sin(time * 0.8));
        float yy = h * 0.755f;
        float yr = 36 * s;
        curve(c, 0xFFD9487E, 5 * s, yx - yr * 0.7f, yy + yr * 0.7f, yx - yr * 1.6f, yy + yr * 1.9f,
            yx - yr * 2.6f, yy + yr * 1.1f);
        merged(c, 0xFFA82F60, 4 * s, () -> ball(c, yx, yy, yr, yr, 0xFFFF86B0));
        c.save();
        c.rotate((float) Math.sin(time * 0.8) * 100, yx, yy);
        stroke(0xFFD9487E, 4 * s);
        for (int k = -1; k <= 1; k++) {
            c.drawArc(yx - yr * 0.75f, yy - yr * 0.6f + k * 11 * s, yx + yr * 0.75f,
                yy + yr * 0.9f + k * 11 * s, 215, 110, false, paint);
        }
        c.restore();
        paint.setStyle(Paint.Style.FILL);
    }

    @Override
    void draw(Canvas c) {
        float y = -attention * 6;
        float squash = (float) Math.sin(time * 2) * 0.012f + bounce * 0.035f;

        shadow(c, 318, 200);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        jump(c, 320);
        // Schwanz mit heller Spitze, wedelt
        c.save();
        c.rotate((float) Math.sin(time * 2.3) * 6 + mouth * 4, 110, 280);
        sprite(c, TAIL, 60, 16, 284, 314, g -> {
            for (int pass = 0; pass < 2; pass++) {
                path.rewind();
                path.moveTo(90, 278);
                path.cubicTo(250, 300, 270, 190, 226, 120);
                path.quadTo(204, 80, 222, 50);
                stroke(pass == 0 ? INK : GREY, pass == 0 ? 54 : 44);
                g.drawPath(path, paint);
            }
            curve(g, LIGHT, 44, 213, 74, 214, 62, 222, 50);
        });
        c.restore();

        // Hinterpfoten, Körper mit heller Brust und Halsband
        c.save();
        c.scale(1 + squash, 1 - squash, 0, 310);
        sprite(c, BODY, -168, 24, 168, 328, g -> {
            for (int sx : new int[] {-1, 1}) {
                merged(g, INK, 5, () -> {
                    ball(g, sx * 98, 244, 56, 62, GREY);
                    ball(g, sx * 112, 298, 48, 21, GREY);
                });
            }
            merged(g, INK, 5, () -> ball(g, 0, 168, 122, 132, GREY));
            oval(g, 0, 150, 66, 88, LIGHT);
        });
        c.restore();
        c.save();
        c.translate(-44, 0);
        paw(c);
        c.restore();
        c.save();
        c.translate(44, 0);
        c.rotate(waveAngle(), 6, 196);
        paw(c);
        c.restore();
        // Halsband mit Glöckchen
        c.save();
        c.translate(0, y);
        sprite(c, COLLAR_PART, -106, 30, 106, 96, g -> merged(g, 0xFF9A5A10, 4, () ->
            curve(g, COLLAR, 17, -88, 46, 0, 96, 88, 46)));
        c.translate((float) Math.sin(time * 14) * bounce * 8, 0);
        sprite(c, BELL, -28, 62, 28, 114, g -> {
            merged(g, 0xFF9A5A10, 4, () -> ball(g, 0, 88, 20, 19, 0xFFFFDC55));
            stroke(0xFF9A5A10, 4);
            g.drawLine(-13, 90, 13, 90, paint);
            g.drawLine(0, 92, 0, 101, paint);
            paint.setStyle(Paint.Style.FILL);
        });
        c.restore();

        c.save();
        c.translate(0, y);
        c.rotate(tilt, 0, 60);
        // Ohren
        float twitch = (float) Math.max(0, Math.sin(time * 1.3) - 0.85) * 60;
        for (int sx : new int[] {-1, 1}) {
            c.save();
            c.rotate(sx * (4 - attention * 6 + Math.min(1, scared * 2) * 16) + (sx > 0 ? twitch : 0),
                sx * 100, -170);
            sprite(c, sx < 0 ? EAR : EAR_RIGHT, sx * 104 - 78, -306, sx * 104 + 78, -124, g -> {
                merged(g, INK, 5, () -> catEar(g, sx, 0, 1, GREY));
                catEar(g, sx, 10, 0.62f, INNER);
            });
            c.restore();
        }
        // Kopf mit Wangen, Stirnstreifen und Barthaaren
        sprite(c, HEAD, -198, -230, 198, 50, g -> {
            merged(g, INK, 5, () -> {
                oval(g, -104, -54, 66, 52, GREY);
                oval(g, 104, -54, 66, 52, GREY);
                ball(g, 0, -90, 164, 130, GREY);
            });
            curve(g, DARK, 13, 0, -212, 2, -192, 0, -174);
            curve(g, DARK, 12, -30, -206, -26, -192, -24, -182);
            curve(g, DARK, 12, 30, -206, 26, -192, 24, -182);
            for (int sx = -1; sx <= 1; sx += 2) {
                cheek(g, sx * 122, -34, 26);
                stroke(INK, 4);
                for (int k = 0; k <= 1; k++) {
                    g.drawLine(sx * 92, -26 + k * 16, sx * 190, -40 + k * 32, paint);
                }
                paint.setStyle(Paint.Style.FILL);
            }
        });
        eye(c, -66, -106, 45, IRIS, GREY);
        eye(c, 66, -106, 45, IRIS, GREY);
        // Mund, darüber Schnauze und Nase
        boolean open = open() >= 0.06f;
        if (open) mouthShape(c, 0, -12, 32, 44, INK);
        sprite(c, SNOUT, -68, -72, 68, 0, g -> {
            oval(g, -28, -30, 37, 27, LIGHT);
            oval(g, 28, -30, 37, 27, LIGHT);
            path.rewind();
            path.moveTo(-19, -58);
            path.quadTo(0, -66, 19, -58);
            path.quadTo(10, -40, 0, -37);
            path.quadTo(-10, -40, -19, -58);
            path.close();
            merged(g, INK, 3, () -> fillPath(g, NOSE, 0, -50, 19, 13));
        });
        if (!open) {
            curve(c, INK, 6, 0, -36, -4, -12, -28, -18);
            curve(c, INK, 6, 0, -36, 4, -12, 28, -18);
        }
        c.restore();
        c.restore();
    }

    /** Vorderbein mit heller Pfote. */
    private void paw(Canvas c) {
        sprite(c, FRONT_LEG, -46, 166, 46, 330, g -> {
            merged(g, INK, 5, () -> {
                path.rewind();
                path.addRoundRect(-29, 176, 29, 316, 29, 29, Path.Direction.CW);
                fillPath(g, GREY, 0, 240, 32, 80);
                ball(g, 0, 300, 37, 22, LIGHT);
            });
            stroke(INK, 4);
            g.drawLine(-11, 300, -12, 314, paint);
            g.drawLine(11, 300, 12, 314, paint);
            paint.setStyle(Paint.Style.FILL);
        });
    }

    /** Ohr mit runder Spitze; k verkleinert es für das rosa Innere. */
    private void catEar(Canvas c, int sx, float y, float k, int color) {
        float mx = sx * 104;
        float my = -190 + y;
        path.rewind();
        path.moveTo(mx - sx * 66 * k, my + 4 * k);
        path.quadTo(mx - sx * 10 * k, my - 108 * k, mx + sx * 26 * k, my - 100 * k);
        path.quadTo(mx + sx * 58 * k, my - 90 * k, mx + sx * 56 * k, my + 56 * k);
        path.close();
        fillPath(c, color, mx, my - 30 * k, 64 * k, 70 * k);
    }
}
