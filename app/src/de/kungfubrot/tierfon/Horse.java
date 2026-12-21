package de.kungfubrot.tierfon;

import android.graphics.Canvas;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Das braune Pferd: steht auf der Koppel, hat einen geflochtenen Zopf, wiehert und schnaubt. */
final class Horse extends Animal {
    private static final int BROWN = 0xFFA0673E;
    private static final int DARK = 0xFF7E4E2C;
    private static final int MUZZLE = 0xFFC08A5E;
    private static final int MANE = 0xFF262B36;
    private static final int HOOF = 0xFF4A3426;
    private static final int BAND = 0xFFFF5A7A;
    private static final int INNER = 0xFFCB9470;
    private static final int LINE = 0xFF5A3418;
    private static final int IRIS = 0xFF4A2A14;

    @Override
    short[] makeSound(Random r, int i) {
        return sound(r, i);
    }

    /** Die Laute des Pferdes. Statisch, damit sie sich auch am PC als WAV prüfen lassen. */
    static short[] sound(Random r, int i) {
        switch (i) {
            case HAPPY:
            case 3:
            case 6:
                return Synth.finish(nicker(r), 0.45f);
            case STARTLE:
                return Synth.finish(snort(r, 1.4f), 0.55f);
            case 4:
                return Synth.finish(snort(r, 1), 0.5f);
            case 5:
                return Synth.finish(blow(r), 0.45f);
            case 7:
                return Synth.finish(Synth.join(0.15f, snort(r, 1), nicker(r)), 0.45f);
            default:
                return Synth.finish(whinny(r), 0.5f);
        }
    }

    /**
     * Wiehern: setzt hoch und schrill ein, zittert schnell, fällt dann ab und endet in kurzen
     * Stößen („hehehe“). Pferde wiehern mit zwei Tönen zugleich, daher der zweite, tiefere Ton.
     */
    private static float[] whinny(Random r) {
        float d = Synth.rnd(r, 1.3f, 1.7f);
        float p = Synth.rnd(r, 0.9f, 1.1f);
        float tail = 0.6f * d;
        Call c = new Call(d);
        c.f0 = Curve.of(0, 650 * p, 0.12f, 1050 * p, tail, 800 * p, d, 380 * p);
        c.voice = Curve.of(0, 0, 0.04f, 0.8f, 0.12f, 1, tail, 0.9f, d, 0);
        c.breath = Curve.of(0, 0.05f, tail, 0.08f, d, 0.4f);
        c.f1 = Curve.of(0, 700, 0.15f, 900, d, 650);
        c.f2 = Curve.of(0, 1800, 0.15f, 1500, d, 1200);
        c.f3 = Curve.of(0, 2700);
        c.wobble = Curve.of(0, 0.01f, 0.15f, 0.05f, tail, 0.06f, d, 0.03f);
        c.wobbleHz = Synth.rnd(r, 10, 12);
        c.pulse = Curve.of(0, 0, tail, 0, tail + 0.05f, 0.95f);
        c.pulseHz = 8;
        c.second = 0.35f;
        c.secondRatio = 0.42f;
        c.nasal = 0.3f;
        c.bright = 0.85f;
        c.rough = 0.1f;
        c.width = 1.3f;
        return Synth.render(c, r);
    }

    /** Leises Brummeln zur Begrüßung, durch die Nase: „hu-hu-hu-hu“. */
    private static float[] nicker(Random r) {
        float d = Synth.rnd(r, 0.7f, 0.95f);
        Call c = new Call(d);
        c.f0 = Curve.of(0, 125, d, 105);
        c.voice = Curve.of(0, 0, 0.04f, 1, d, 0.3f);
        c.breath = Curve.of(0, 0.25f);
        c.f1 = Curve.of(0, 380);
        c.f2 = Curve.of(0, 850);
        c.f3 = Curve.of(0, 2300);
        c.pulse = Curve.of(0, 1);
        c.pulseHz = Synth.rnd(r, 9.5f, 11.5f);
        c.nasal = 0.8f;
        c.rough = 0.3f;
        return Synth.render(c, r);
    }

    /** Schnauben: kräftig durch die Nüstern ausatmen, die dabei flattern. */
    private static float[] snort(Random r, float force) {
        float d = Synth.rnd(r, 0.45f, 0.6f);
        Curve env = Curve.of(0, 0, 0.015f, force, 0.15f, 0.7f * force, d, 0);
        float[] a = Synth.noise(d, 900, 0.6f, env, Curve.of(0, 0.75f, d, 0.4f),
            Synth.rnd(r, 30, 38), r);
        Synth.add(a, Synth.noise(d, 2600, 1.1f, env, Curve.of(0, 0.5f), 34, r), 0, 0.45f);
        return a;
    }

    /** Lippenflattern („Brrrr“): entspanntes Ausatmen durch die lockeren Lippen. */
    private static float[] blow(Random r) {
        float d = Synth.rnd(r, 0.6f, 0.8f);
        Call c = new Call(d);
        c.f0 = Curve.of(0, 85, d, 70);
        c.voice = Curve.of(0, 0, 0.05f, 0.6f, 0.7f * d, 0.5f, d, 0);
        c.breath = Curve.of(0, 0, 0.05f, 0.8f, 0.7f * d, 0.6f, d, 0);
        c.f1 = Curve.of(0, 400);
        c.f2 = Curve.of(0, 900);
        c.f3 = Curve.of(0, 2200);
        c.pulse = Curve.of(0, 0.9f);
        c.pulseHz = 22;
        c.width = 2;
        return Synth.render(c, r);
    }

    @Override
    String id() {
        return "horse";
    }

    @Override
    float mouthY() {
        return -6;
    }

    @Override
    void drawIcon(Canvas c) {
        c.scale(0.265f, 0.265f);
        draw(c);
    }

    @Override
    void drawBackground(Canvas c, float w, float h) {
        float s = w / 720f;
        sky(c, w, h, 0xFF7FC4F5, 0xFFE2F4FF, 0.56f);
        sun(c, w * 0.15f, h * 0.09f, w * 0.07f);
        clouds(c, w, h, 2, 10, 0.15f, 0.09f);
        ball(c, w * 0.25f, h * 0.6f, w * 0.6f, h * 0.1f, 0xFFA5DB8E);
        ball(c, w * 0.9f, h * 0.6f, w * 0.45f, h * 0.08f, 0xFF96D17F);
        // Roter Stall in der Ferne
        float bx = w * 0.8f;
        float by = h * 0.57f;
        fill(c, bx - 70 * s, by - 70 * s, bx + 70 * s, by, 0xFFD24B3E);
        tri(c, 0xFF8E3B30, bx - 86 * s, by - 66 * s, bx + 86 * s, by - 66 * s, bx, by - 130 * s);
        fill(c, bx - 24 * s, by - 50 * s, bx + 24 * s, by, 0xFFF4E3D0);
        stroke(0xFFD24B3E, 5 * s);
        c.drawLine(bx - 24 * s, by - 50 * s, bx + 24 * s, by, paint);
        c.drawLine(bx + 24 * s, by - 50 * s, bx - 24 * s, by, paint);
        ground(c, w, h, 0.59f, 0xFF9CD77F, 0xFF65AC52);
        // Koppelzaun
        for (int i = 0; i < 7; i++) {
            float x = w * (0.02f + i * 0.16f);
            ball(c, x, h * 0.625f, 11 * s, 44 * s, 0xFFB98552);
        }
        fill(c, 0, h * 0.603f, w, h * 0.613f, 0xFFC99462);
        fill(c, 0, h * 0.635f, w, h * 0.645f, 0xFFC99462);
        // Heuhaufen
        ball(c, w * 0.12f, h * 0.7f, 70 * s, 52 * s, 0xFFF2C94C);
        stroke(0x80B8862B, 3 * s);
        for (int k = -2; k <= 2; k++) {
            c.drawLine(w * 0.12f + k * 18 * s, h * 0.7f - 30 * s, w * 0.12f + k * 24 * s,
                h * 0.7f + 30 * s, paint);
        }
        flower(c, w * 0.9f, h * 0.71f, s, 0xFFFFFFFF);
        flower(c, w * 0.78f, h * 0.76f, s, 0xFFFFB3C7);
        butterfly(c, w, h, 0.1f, 0xFFB794F6);
    }

    @Override
    void draw(Canvas c) {
        float y = 0;
        float breathe = (float) Math.sin(time * 1.8) * 0.012f + bounce * 0.03f;

        glow(c, 0, 342, 240 - hop * 0.25f, 32, 0x66203018);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        c.translate(0, -hop);
        // Schweif
        float swish = (float) Math.sin(time * 1.7) * 30;
        for (int k = 0; k < 3; k++) {
            curve(c, MANE, 22 - k * 4, 150 + k * 6, 110 + y, 250 + swish * 0.4f, 160 + y,
                220 + swish + k * 14, 300 + y);
        }
        // Hinterbeine, Körper, Vorderbeine, Hals
        for (int sx = -1; sx <= 1; sx += 2) {
            ball(c, sx * 118, 248 + y * 0.4f, 32, 70, DARK);
            ball(c, sx * 118, 316, 36, 16, HOOF);
        }
        ball(c, 0, 150 + y, 185 * (1 + breathe), 112 * (1 - breathe), BROWN);
        for (int sx = -1; sx <= 1; sx += 2) {
            ball(c, sx * 62, 252 + y * 0.4f, 38, 80, BROWN);
            ball(c, sx * 62, 332, 42, 18, HOOF);
        }
        ball(c, 0, 30 + y, 92, 125, BROWN);

        c.save();
        c.rotate(tilt, 0, 40 + y);
        // Mähne rechts am Hals
        for (int k = 0; k < 3; k++) {
            curve(c, MANE, 22, 30 + k * 18, -250 + y + k * 10, 95 + k * 10, -170 + y,
                92 + k * 8, -40 + y + k * 30);
        }
        // Zopf links mit rosa Haargummi
        for (int k = 0; k < 9; k++) {
            float zx = -86 - k * 3 + (k % 2 == 0 ? -7 : 7);
            float zy = -200 + y + k * 32;
            ball(c, zx, zy, 20, 22, MANE);
            curve(c, 0x40FFFFFF, 3, zx - 10, zy - 10, zx, zy - 4, zx + 8, zy + 8);
        }
        ball(c, -113, 90 + y, 22, 12, BAND);
        for (int k = -1; k <= 1; k++) {
            float sway = (float) Math.sin(time * 1.5 + k) * 6;
            curve(c, MANE, 12, -113 + k * 7, 98 + y, -113 + k * 10, 130 + y, -113 + k * 16 + sway,
                165 + y);
        }

        // Kopf
        float wiggle = (float) Math.sin(time * 1.9) * 3;
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.rotate(sx * (22 - attention * 14 + Math.min(1, scared * 2) * 10) + wiggle * sx,
                sx * 62, -250 + y);
            ball(c, sx * 62, -300 + y, 26, 52, BROWN);
            ball(c, sx * 62, -296 + y, 13, 36, INNER);
            c.restore();
        }
        ball(c, 0, -170 + y, 100, 108, BROWN);
        ball(c, 0, -50 + y, 90, 74, MUZZLE);
        oval(c, -32, -52 + y, 13, 9 + mouth * 3, DARK);
        oval(c, 32, -52 + y, 13, 9 + mouth * 3, DARK);
        for (int sx = -1; sx <= 1; sx += 2) {
            eye(c, sx * 58, -168 + y, 28, IRIS, BROWN);
            lashes(c, sx * 58, -168 + y, 28, sx, MANE);
        }
        glow(c, -78, -105 + y, 30, 20, 0xA0FF8A9A);
        glow(c, 78, -105 + y, 30, 20, 0xA0FF8A9A);
        // Stirnlocke
        curve(c, MANE, 20, -5, -276 + y, -20, -240 + y, -40, -205 + y);
        curve(c, MANE, 20, 5, -278 + y, 18, -240 + y, 22, -208 + y);
        curve(c, MANE, 18, -20, -270 + y, -50, -250 + y, -72, -218 + y);
        curve(c, MANE, 18, 15, -272 + y, 45, -255 + y, 58, -224 + y);
        mouthShape(c, 0, -6 + y, 48, 40, LINE);
        c.restore();
        c.restore();
    }
}
