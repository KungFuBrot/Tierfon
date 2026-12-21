package de.kungfubrot.tierfon;

import android.graphics.Canvas;
import android.graphics.Paint;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Die graue Katze mit lila Augen: sitzt im Kinderzimmer, miaut, gurrt, schnurrt und faucht. */
final class Cat extends Animal {
    private static final int GREY = 0xFF8F909E;
    private static final int DARK = 0xFF707180;
    private static final int LIGHT = 0xFFC6C7D2;
    private static final int INNER = 0xFFF0B7C6;
    private static final int NOSE = 0xFFE58AA6;
    private static final int LINE = 0xFF4A4B58;
    private static final int IRIS = 0xFFB050C8;
    private static final int COLLAR = 0xFFF2B33D;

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
        c.translate(-10, -16);
        draw(c);
    }

    @Override
    void drawBackground(Canvas c, float w, float h) {
        float s = w / 720f;
        // Kinderzimmer: Tapete mit Punkten, Fenster, Holzboden, Teppich
        sky(c, w, h, 0xFFFBEEDC, 0xFFF6DEC4, 0.65f);
        paint.setColor(0x33E8A87C);
        for (int i = 0; i < 6; i++) {
            for (int k = 0; k < 7; k++) {
                c.drawCircle(w * (0.08f + k * 0.15f + (i % 2) * 0.075f), h * (0.05f + i * 0.1f),
                    7 * s, paint);
            }
        }
        float wx0 = w * 0.08f;
        float wx1 = w * 0.42f;
        float wy0 = h * 0.07f;
        float wy1 = h * 0.3f;
        fill(c, wx0 - 12 * s, wy0 - 12 * s, wx1 + 12 * s, wy1 + 12 * s, 0xFFFFFFFF);
        c.save();
        c.clipRect(wx0, wy0, wx1, wy1);
        fill(c, wx0, wy0, wx1, wy1, 0xFF9FD6FA);
        float cx = wx0 + ((time * 12) % (wx1 - wx0 + 200 * s)) - 100 * s;
        cloud(c, cx, wy0 + (wy1 - wy0) * 0.45f, 0.6f * s);
        c.restore();
        fill(c, (wx0 + wx1) / 2 - 5 * s, wy0, (wx0 + wx1) / 2 + 5 * s, wy1, 0xFFFFFFFF);
        fill(c, wx0, (wy0 + wy1) / 2 - 5 * s, wx1, (wy0 + wy1) / 2 + 5 * s, 0xFFFFFFFF);
        // Bild an der Wand: ein gemalter Fisch
        fill(c, w * 0.64f, h * 0.12f, w * 0.88f, h * 0.24f, 0xFFFFFFFF);
        fill(c, w * 0.655f, h * 0.128f, w * 0.865f, h * 0.232f, 0xFFDDF2FF);
        ball(c, w * 0.76f, h * 0.18f, 40 * s, 22 * s, 0xFFFF9F43);
        tri(c, 0xFFFF9F43, w * 0.76f + 34 * s, h * 0.18f, w * 0.76f + 66 * s, h * 0.18f - 20 * s,
            w * 0.76f + 66 * s, h * 0.18f + 20 * s);
        ground(c, w, h, 0.62f, 0xFFD9A876, 0xFFB98558);
        stroke(0x33704A2A, 3 * s);
        for (int i = 1; i < 6; i++) c.drawLine(0, h * (0.62f + i * 0.065f), w, h * (0.62f + i * 0.065f), paint);
        ball(c, w * 0.5f, h * 0.77f, w * 0.48f, h * 0.06f, 0xFFC9B3E8);
        oval(c, w * 0.5f, h * 0.77f, w * 0.38f, h * 0.042f, 0x33FFFFFF);
        // Wollknäuel, das hin und her rollt
        float yx = w * (0.82f + 0.07f * (float) Math.sin(time * 0.8));
        float yr = 34 * s;
        ball(c, yx, h * 0.72f, yr, yr, 0xFFFF7FA8);
        c.save();
        c.rotate((float) Math.sin(time * 0.8) * 160, yx, h * 0.72f);
        stroke(0x99D94F7E, 3 * s);
        for (int k = -1; k <= 1; k++) {
            c.drawArc(yx - yr * 0.8f, h * 0.72f - yr * 0.8f + k * 10 * s, yx + yr * 0.8f,
                h * 0.72f + yr * 0.8f + k * 10 * s, 200, 140, false, paint);
        }
        c.restore();
        curve(c, 0xFFFF7FA8, 3 * s, yx - yr * 0.7f, h * 0.72f + yr * 0.6f, yx - yr * 2,
            h * 0.75f, yx - yr * 3, h * 0.74f);
        // Pflanze links
        float px = w * 0.1f;
        float py = h * 0.66f;
        for (int k = -2; k <= 2; k++) {
            c.save();
            c.rotate(k * 22 + (float) Math.sin(time + k) * 3, px, py - 40 * s);
            ball(c, px, py - 90 * s, 16 * s, 52 * s, k % 2 == 0 ? 0xFF4E9A40 : 0xFF63B24F);
            c.restore();
        }
        path.rewind();
        path.moveTo(px - 40 * s, py - 44 * s);
        path.lineTo(px + 40 * s, py - 44 * s);
        path.lineTo(px + 30 * s, py + 10 * s);
        path.lineTo(px - 30 * s, py + 10 * s);
        path.close();
        fillPath(c, 0xFFE0794E, px, py - 20 * s, 40 * s, 30 * s);
    }

    @Override
    void draw(Canvas c) {
        float y = -attention * 8;
        float squash = (float) Math.sin(time * 2) * 0.012f + bounce * 0.035f;

        glow(c, 0, 318, 220 - hop * 0.25f, 32, 0x66203018);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        c.translate(0, -hop);
        // Schwanz, der sich rechts um den Körper legt und mit der Spitze wedelt
        float tip = (float) Math.sin(time * 2.3) * 40 + mouth * 20;
        path.rewind();
        path.moveTo(110, 290 + y);
        path.cubicTo(300, 320 + y, 330, 200 + y, 270 + tip * 0.3f, 90 + y);
        path.quadTo(250 + tip, 40 + y, 240 + tip, 20 + y);
        shade(GREY, 220, 180 + y, 140, 160);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(46);
        paint.setStrokeCap(Paint.Cap.ROUND);
        c.drawPath(path, paint);
        plain();
        paint.setStyle(Paint.Style.FILL);
        // Hinterpfoten, Körper, Brust, Vorderbeine
        for (int sx = -1; sx <= 1; sx += 2) {
            ball(c, sx * 122, 232 + y * 0.5f, 72, 78, GREY);
            ball(c, sx * 132, 300, 54, 22, GREY);
        }
        ball(c, 0, 165 + y, 150 * (1 + squash), 140 * (1 - squash), GREY);
        ball(c, 0, 145 + y, 82, 96, LIGHT);
        for (int sx = -1; sx <= 1; sx += 2) {
            ball(c, sx * 52, 240 + y * 0.6f, 34, 76, GREY);
            ball(c, sx * 54, 308, 40, 22, LIGHT);
            stroke(0x80707180, 3);
            c.drawLine(sx * 54 - 10, 298, sx * 54 - 12, 316, paint);
            c.drawLine(sx * 54 + 10, 298, sx * 54 + 12, 316, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        // Halsband mit Glöckchen
        curve(c, COLLAR, 16, -104, 26 + y, 0, 112 + y, 104, 26 + y);
        float ring = (float) Math.sin(time * 14) * bounce * 8;
        ball(c, ring, 86 + y, 20, 19, 0xFFFFD34D);
        fill(c, ring - 11, 89 + y, ring + 11, 92 + y, 0xFFC99A1E);

        c.save();
        c.rotate(tilt, 0, 20 + y);
        // Ohren mit runden Spitzen
        float twitch = (float) Math.max(0, Math.sin(time * 1.3) - 0.85) * 60;
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.rotate(sx * (6 - attention * 6) + (sx > 0 ? twitch : 0), sx * 100, -190 + y);
            path.rewind();
            path.moveTo(sx * 40, -200 + y);
            path.quadTo(sx * 100, -320 + y, sx * 140, -290 + y);
            path.quadTo(sx * 165, -230 + y, sx * 162, -150 + y);
            path.close();
            fillPath(c, GREY, sx * 110, -230 + y, 70, 80);
            path.rewind();
            path.moveTo(sx * 70, -205 + y);
            path.quadTo(sx * 108, -285 + y, sx * 132, -270 + y);
            path.quadTo(sx * 146, -230 + y, sx * 142, -175 + y);
            path.close();
            fillPath(c, INNER, sx * 110, -230 + y, 50, 60);
            c.restore();
        }
        // Kopf mit Wangen
        ball(c, -120, -60 + y, 72, 58, GREY);
        ball(c, 120, -60 + y, 72, 58, GREY);
        ball(c, 0, -100 + y, 172 * (1 + squash * 0.5f), 140, GREY);
        for (int sx = -1; sx <= 1; sx += 2) {
            eye(c, sx * 70, -118 + y, 40, IRIS, GREY);
        }
        glow(c, -112, -48 + y, 34, 22, 0xA0FF8A9A);
        glow(c, 112, -48 + y, 34, 22, 0xA0FF8A9A);
        // Schnauze, Nase, Mund und Barthaare
        ball(c, -30, -40 + y, 40, 30, LIGHT);
        ball(c, 30, -40 + y, 40, 30, LIGHT);
        if (mouth >= 0.06f) mouthShape(c, 0, -26 + y, 30, 40, LINE);
        path.rewind();
        path.moveTo(-17, -70 + y);
        path.quadTo(0, -76 + y, 17, -70 + y);
        path.quadTo(8, -52 + y, 0, -50 + y);
        path.quadTo(-8, -52 + y, -17, -70 + y);
        path.close();
        fillPath(c, NOSE, 0, -62 + y, 17, 12);
        if (mouth < 0.06f) {
            stroke(LINE, 5);
            c.drawLine(0, -50 + y, 0, -36 + y, paint);
            c.drawArc(-30, -56 + y, 0, -26 + y, 10, 140, false, paint);
            c.drawArc(0, -56 + y, 30, -26 + y, 30, 140, false, paint);
        }
        stroke(0xCCFFFFFF, 3);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int k = -1; k <= 1; k++) {
                c.drawLine(sx * 62, -42 + y + k * 12, sx * 170, -52 + y + k * 24, paint);
            }
        }
        paint.setStyle(Paint.Style.FILL);
        c.restore();
        c.restore();
    }
}
