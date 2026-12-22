package de.kungfubrot.tierfon;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Das braune Pferd: steht auf der Koppel, hat einen geflochtenen Zopf, wiehert und schnaubt. */
final class Horse extends Animal {
    private static final int SHINE = 0xFF5C6680;
    private static final int INK_MANE = 0xFF0F121A;
    private static final int INK = 0xFF4A2414;
    private static final int BROWN = 0xFFB87444;
    private static final int DARK = 0xFF925631;
    private static final int MUZZLE = 0xFFE3B288;
    private static final int MANE = 0xFF2C3242;
    private static final int HOOF = 0xFF5A4032;
    private static final int BAND = 0xFFFF5A7A;
    private static final int INNER = 0xFFEDB79A;
    private static final int IRIS = 0xFF7A4218;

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
        c.scale(0.285f, 0.285f);
        draw(c);
    }

    @Override
    void drawScenery(Canvas c, float w, float h) {
        float s = w / 720f;
        sky(c, w, h, 0xFF6CC3F7, 0xFFE4F6FF, 0.56f);
        hill(c, w * 0.62f, h * 0.62f, w * 0.7f, h * 0.13f, 0xFFB9E3A4);
        hill(c, w * 0.12f, h * 0.62f, w * 0.55f, h * 0.1f, 0xFF9DD686);
        tree(c, w * 0.07f, h * 0.56f, 0.95f * s, 4);
        // Roter Stall mit weißen Kanten
        float bx = w * 0.83f;
        float by = h * 0.575f;
        int line = 0xFF6E2018;
        merged(c, line, 4 * s, () -> {
            path.rewind();
            path.addRect(bx - 78 * s, by - 84 * s, bx + 78 * s, by, Path.Direction.CW);
            fillPath(c, 0xFFE0584A, bx, by - 42 * s, 90 * s, 60 * s);
            path.rewind();
            path.moveTo(bx - 98 * s, by - 80 * s);
            path.lineTo(bx - 52 * s, by - 128 * s);
            path.lineTo(bx, by - 152 * s);
            path.lineTo(bx + 52 * s, by - 128 * s);
            path.lineTo(bx + 98 * s, by - 80 * s);
            path.close();
            fillPath(c, 0xFF9C4438, bx, by - 110 * s, 110 * s, 60 * s);
        });
        oval(c, bx, by - 108 * s, 17 * s, 17 * s, 0xFFFFF3E2);
        oval(c, bx, by - 108 * s, 11 * s, 11 * s, 0xFF6E3A30);
        fill(c, bx - 34 * s, by - 62 * s, bx + 34 * s, by, 0xFFFFF3E2);
        fill(c, bx - 27 * s, by - 55 * s, bx + 27 * s, by, 0xFFC9483C);
        stroke(0xFFFFF3E2, 6 * s);
        c.drawLine(bx - 25 * s, by - 53 * s, bx + 25 * s, by - 2 * s, paint);
        c.drawLine(bx + 25 * s, by - 53 * s, bx - 25 * s, by - 2 * s, paint);
        ground(c, w, h, 0.575f, 0xFF9FDC80, 0xFF5FAE50);
        fence(c, w, h * 0.592f, s, 6, 0xFFD9A468);
        oval(c, w * 0.5f, h * 0.76f, w * 0.44f, h * 0.05f, 0x30FFFFFF);
        // Heurolle mit Spirale
        float hx = w * 0.115f;
        float hy = h * 0.7f;
        merged(c, 0xFF9A6A1C, 5 * s, () -> {
            path.rewind();
            path.addRoundRect(hx - 66 * s, hy - 52 * s, hx + 66 * s, hy + 52 * s, 34 * s, 50 * s,
                Path.Direction.CW);
            fillPath(c, 0xFFF4CB55, hx, hy, 74 * s, 56 * s);
        });
        oval(c, hx + 28 * s, hy, 37 * s, 50 * s, 0xFFFBE08A);
        stroke(0xFFC08A2A, 4 * s);
        for (int k = 1; k <= 3; k++) {
            c.drawArc(hx + 28 * s - 11 * k * s, hy - 15 * k * s, hx + 28 * s + 11 * k * s,
                hy + 15 * k * s, k * 70, 300, false, paint);
        }
        c.drawLine(hx - 50 * s, hy - 18 * s, hx - 22 * s, hy - 20 * s, paint);
        c.drawLine(hx - 54 * s, hy + 8 * s, hx - 28 * s, hy + 6 * s, paint);
        c.drawLine(hx - 46 * s, hy + 32 * s, hx - 20 * s, hy + 32 * s, paint);
        meadow(c, w, h, 0xFFFFFFFF, 0xFFFFA9C6);
    }

    @Override
    void drawLife(Canvas c, float w, float h) {
        sun(c, w * 0.16f, h * 0.095f, w * 0.075f);
        clouds(c, w, h, 2, 10, 0.12f, 0.09f);
        birds(c, w, h);
        butterfly(c, w, h, 0.1f, 0xFFB794F6);
    }

    @Override
    void draw(Canvas c) {
        float breathe = (float) Math.sin(time * 1.8) * 0.012f + bounce * 0.03f;

        shadow(c, 336, 210);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        jump(c, 335);
        // Schweif
        c.save();
        c.rotate((float) Math.sin(time * 1.9) * -7, 100, 140);
        sprite(c, TAIL, 84, 80, 262, 322, g -> {
            merged(g, INK_MANE, 5, () -> {
                path.rewind();
                path.moveTo(96, 120);
                path.cubicTo(200, 70, 250, 150, 236, 296);
                path.quadTo(214, 268, 200, 306);
                path.cubicTo(176, 250, 180, 190, 104, 180);
                path.close();
                fillPath(g, MANE, 180, 200, 80, 110);
            });
            curve(g, SHINE, 5, 150, 122, 208, 150, 212, 238);
        });
        c.restore();

        // Hinterbeine, Körper, Vorderbeine
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.translate(sx * 104, 0);
            sprite(c, BACK_LEG, -46, 180, 46, 328, g -> leg(g, 0, 190, 318, 52, DARK, HOOF, INK));
            c.restore();
        }
        c.save();
        c.scale(1 + breathe, 1 - breathe, 0, 200);
        sprite(c, BODY, -156, 46, 156, 274, g -> {
            merged(g, INK, 5, () -> ball(g, 0, 160, 146, 104, BROWN));
            oval(g, 0, 196, 86, 56, 0x38FFE0B8);
        });
        c.restore();
        c.save();
        c.translate(-54, 0);
        frontLeg(c);
        c.restore();
        c.save();
        c.translate(54 + wave() * 46, wave() * -26);
        c.rotate(waveAngle(), 0, 216);
        frontLeg(c);
        c.restore();

        c.save();
        c.rotate(tilt, 0, 60);
        // Mähne, die rechts am Hals herunterfällt
        c.save();
        c.rotate((float) Math.sin(time * 1.5) * -1.6f, 80, -240);
        sprite(c, HAIR, 8, -278, 176, 104, g -> {
            merged(g, INK_MANE, 5, () -> {
                path.rewind();
                path.moveTo(20, -262);
                path.cubicTo(150, -270, 172, -120, 158, 74);
                path.quadTo(140, 52, 126, 92);
                path.quadTo(108, 60, 92, 70);
                path.lineTo(60, -100);
                path.close();
                fillPath(g, MANE, 110, -90, 70, 180);
            });
            curve(g, SHINE, 5, 122, -190, 148, -110, 140, 10);
        });
        c.restore();

        // Ohren
        float wiggle = (float) Math.sin(time * 1.9) * 3
            + (float) Math.max(0, Math.sin(time * 0.9) - 0.93) * 220;
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.translate(sx * 72, 0);
            c.rotate(sx * (20 - attention * 14 + Math.min(1, scared * 2) * 12)
                + (sx > 0 ? wiggle : -wiggle * 0.4f), 0, -236);
            sprite(c, EAR, -50, -342, 50, -216, g -> {
                merged(g, INK, 5, () -> ear(g, 0, -228, 34, 104, BROWN));
                ear(g, 0, -236, 18, 74, INNER);
            });
            c.restore();
        }

        // Kopf mit großer, heller Schnauze
        sprite(c, HEAD, -136, -268, 136, 64, g -> {
            merged(g, INK, 5, () -> {
                ball(g, 0, -142, 126, 116, BROWN);
                ball(g, 0, -26, 112, 80, MUZZLE);
            });
            cheek(g, -92, -62, 24);
            cheek(g, 92, -62, 24);
        });

        // Zopf links mit rosa Haargummi: beginnt unter dem Ohr und liegt am Kopf an
        c.save();
        c.rotate((float) Math.sin(time * 1.5) * 1.8f, -100, -214);
        sprite(c, BRAID, -184, -244, -70, 92, g -> {
            merged(g, INK_MANE, 5, () -> {
                path.rewind();
                path.moveTo(-148, 16);
                path.quadTo(-160, 46, -164, 72);
                path.quadTo(-148, 64, -139, 80);
                path.quadTo(-128, 64, -114, 68);
                path.quadTo(-120, 44, -126, 16);
                path.close();
                fillPath(g, MANE, -138, 46, 30, 36);
                for (int k = 6; k >= 0; k--) {
                    ball(g, braidX(k), braidY(k), 25 - k * 1.1f, 23, MANE);
                }
            });
            for (int k = 0; k < 7; k++) {
                float zx = braidX(k);
                float zy = braidY(k);
                curve(g, SHINE, 4, zx - 11, zy - 6, zx - 2, zy - 13, zx + 9, zy - 3);
            }
            merged(g, 0xFF9C2348, 4, () -> ball(g, -142, 16, 19, 11, BAND));
        });
        c.restore();

        for (int sx = -1; sx <= 1; sx += 2) {
            oval(c, sx * 36, -44, 13, 10 + mouth * 4, 0xFF6A3E22);
            eye(c, sx * 56, -138, 40, IRIS, BROWN);
            lashes(c, sx * 56, -138, 40, sx, INK_MANE);
        }
        // Stirnlocke aus dicken Strähnen
        sprite(c, FRINGE, -108, -292, 96, -172, g -> {
            merged(g, INK_MANE, 5, () -> {
                strand(g, -8, -274, -92, -262, -96, -196);
                strand(g, 10, -276, 70, -268, 84, -204);
                strand(g, -4, -280, -36, -240, -26, -184);
                strand(g, 6, -280, 32, -246, 30, -190);
            });
            curve(g, SHINE, 4, -12, -262, -36, -240, -30, -212);
            curve(g, SHINE, 4, 18, -262, 52, -256, 64, -226);
        });
        mouthShape(c, 0, -2, 46, 46, INK);
        c.restore();
        c.restore();
    }

    private void frontLeg(Canvas c) {
        sprite(c, FRONT_LEG, -50, 184, 50, 346, g -> leg(g, 0, 196, 335, 58, BROWN, HOOF, INK));
    }

    /** Mitte des Zopfglieds k (0 oben bis 6 unten): folgt der Rundung des Kopfes. */
    private static float braidX(int k) {
        return -143 + 36 * (float) Math.pow(1 - k / 6f, 2.6) + (k % 2 == 0 ? -5 : 5);
    }

    private static float braidY(int k) {
        return -210 + k * 34;
    }

    /** Eine Haarsträhne, die von (x0, y0) über (cx, cy) spitz nach (x1, y1) läuft. */
    private void strand(Canvas c, float x0, float y0, float cx, float cy, float x1, float y1) {
        path.rewind();
        path.moveTo(x0 - 14, y0);
        path.quadTo(cx - 14, cy, x1, y1);
        path.quadTo(cx + 18, cy + 10, x0 + 16, y0 + 6);
        path.close();
        fillPath(c, MANE, (x0 + x1) / 2, (y0 + y1) / 2, 50, 50);
    }
}
