package de.kungfubrot.tierfon;

import android.graphics.Canvas;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Der blaue Hase: sitzt im Gemüsegarten, schnüffelt, knabbert, grunzt vor Freude und klopft. */
final class Rabbit extends Animal {
    private static final int BLUE = 0xFF7DBDEB;
    private static final int LIGHT = 0xFFDCEFFC;
    private static final int INNER = 0xFFF6D9E8;
    private static final int NOSE = 0xFFFF8FAB;
    private static final int LINE = 0xFF3B6E96;
    private static final int IRIS = 0xFF2E4A78;

    @Override
    short[] makeSound(Random r, int i) {
        return sound(r, i);
    }

    /** Die Laute des Hasen. Statisch, damit sie sich auch am PC als WAV prüfen lassen. */
    static short[] sound(Random r, int i) {
        switch (i) {
            case HAPPY:
            case 5:
                return Synth.finish(honks(r), 0.45f);
            case STARTLE:
                return Synth.finish(Synth.join(0.22f, thump(r), thump(r)), 0.6f);
            case 3:
            case 4:
            case 7:
                return Synth.finish(chew(r), 0.5f);
            default:
                return Synth.finish(sniff(r), 0.45f);
        }
    }

    /** Schnüffeln: vier bis sieben schnelle, kurze Atemzüge durch die Nase. */
    private static float[] sniff(Random r) {
        int n = 4 + r.nextInt(4);
        float step = Synth.rnd(r, 0.1f, 0.13f);
        float[] out = Synth.silence(n * step + 0.1f);
        Curve none = Curve.of(0, 0);
        for (int k = 0; k < n; k++) {
            Curve env = Curve.of(0, 0, 0.012f, Synth.rnd(r, 0.6f, 1), 0.055f, 0);
            Synth.add(out, Synth.noise(0.06f, Synth.rnd(r, 4500, 6000), 1.4f, env, none, 1, r),
                k * step, 1);
            Synth.add(out, Synth.noise(0.06f, 2200, 1.5f, env, none, 1, r), k * step, 0.35f);
        }
        return out;
    }

    /** Knabbern an einer Möhre: vier bis sechs Bisse, jeder knackt ein paar Mal. */
    private static float[] chew(Random r) {
        int n = 4 + r.nextInt(3);
        float step = Synth.rnd(r, 0.2f, 0.24f);
        float[] out = Synth.silence(n * step + 0.15f);
        for (int k = 0; k < n; k++) {
            Synth.add(out, Synth.crackle(0.09f, 14 + r.nextInt(14), Synth.rnd(r, 2600, 3600), r),
                k * step, Synth.rnd(r, 0.6f, 1));
            Synth.add(out, Synth.thud(140, 0.05f, r), k * step, 0.15f);
        }
        return out;
    }

    /** Klopfen mit dem Hinterlauf: so warnen Hasen, wenn sie sich erschrecken. */
    private static float[] thump(Random r) {
        return Synth.thud(Synth.rnd(r, 150, 180), 0.2f, r);
    }

    /** Leises Grunzen („Hupen“), das Hasen machen, wenn sie sich freuen. */
    private static float[] honks(Random r) {
        int n = 3 + r.nextInt(3);
        float[] out = Synth.silence(n * 0.22f + 0.1f);
        for (int k = 0; k < n; k++) {
            float d = Synth.rnd(r, 0.07f, 0.1f);
            Call c = new Call(d);
            c.f0 = Curve.of(0, 260, d, 220);
            c.voice = Curve.of(0, 0, 0.015f, 1, d, 0);
            c.breath = Curve.of(0, 0.2f);
            c.f1 = Curve.of(0, 420);
            c.f2 = Curve.of(0, 1300);
            c.f3 = Curve.of(0, 3000);
            c.nasal = 0.85f;
            c.rough = 0.4f;
            Synth.add(out, Synth.render(c, r), k * Synth.rnd(r, 0.17f, 0.22f), 1);
        }
        return out;
    }

    @Override
    String id() {
        return "rabbit";
    }

    /** Aufgenommen sind nur Knabbern, Niesen und Klopfen; Schnüffeln und Grunzen werden gerechnet. */
    @Override
    int[] synthFill() {
        return new int[] {0, 5, 6, 2};
    }

    @Override
    float mouthY() {
        return 30;
    }

    @Override
    void drawIcon(Canvas c) {
        c.scale(0.23f, 0.23f);
        c.translate(0, 75);
        draw(c);
    }

    @Override
    void drawBackground(Canvas c, float w, float h) {
        float s = w / 720f;
        sky(c, w, h, 0xFF86CBF7, 0xFFE4F5FF, 0.56f);
        sun(c, w * 0.84f, h * 0.09f, w * 0.07f);
        clouds(c, w, h, 2, 12, 0.14f, 0.1f);
        ball(c, w * 0.2f, h * 0.6f, w * 0.55f, h * 0.09f, 0xFFA5DB8E);
        ball(c, w * 0.85f, h * 0.61f, w * 0.5f, h * 0.08f, 0xFF96D17F);
        ground(c, w, h, 0.585f, 0xFF96D67E, 0xFF62AA52);
        // Zaun
        for (int i = 0; i < 9; i++) {
            float x = w * (i / 8f);
            ball(c, x, h * 0.6f, 9 * s, 34 * s, 0xFFE8D2B0);
        }
        fill(c, 0, h * 0.585f, w, h * 0.592f, 0xFFD9BF98);
        fill(c, 0, h * 0.61f, w, h * 0.617f, 0xFFD9BF98);
        // Gemüsebeet mit Möhren
        ball(c, w * 0.5f, h * 0.775f, w * 0.62f, h * 0.045f, 0xFF8C6239);
        for (int i = 0; i < 6; i++) {
            float x = w * (0.08f + i * 0.168f);
            float y = h * 0.77f;
            if (Math.abs(x - w * 0.5f) < w * 0.12f) continue;
            for (int k = -1; k <= 1; k++) {
                c.save();
                c.rotate(k * 24 + (float) Math.sin(time * 1.6 + i) * 4, x, y);
                ball(c, x, y - 24 * s, 6 * s, 24 * s, k == 0 ? 0xFF4E9A40 : 0xFF63B24F);
                c.restore();
            }
            ball(c, x, y + 4 * s, 15 * s, 10 * s, 0xFFFF8C2E);
        }
        flower(c, w * 0.06f, h * 0.68f, s, 0xFFFFFFFF);
        flower(c, w * 0.93f, h * 0.7f, s, 0xFFFF9EC4);
        butterfly(c, w, h, 0.7f, 0xFFFFD84A);
    }

    @Override
    void draw(Canvas c) {
        float y = -attention * 10;
        float squash = (float) Math.sin(time * 2.4) * 0.012f + bounce * 0.04f;

        glow(c, 0, 300, 210 - hop * 0.25f, 34, 0x66203018);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        c.translate(0, -hop);
        c.save();
        c.rotate(tilt, 0, 150);
        // Füße und Körper
        for (int sx = -1; sx <= 1; sx += 2) {
            ball(c, sx * 108, 288 + y * 0.2f, 82, 34, BLUE);
            ball(c, sx * 128, 292 + y * 0.2f, 34, 18, LIGHT);
        }
        ball(c, 0, 150 + y, 168 * (1 + squash), 148 * (1 - squash), BLUE);
        ball(c, 0, 180 + y, 108, 104, LIGHT);
        for (int sx = -1; sx <= 1; sx += 2) ball(c, sx * 72, 214 + y, 34, 44, BLUE);

        // Ohren: wackeln von selbst, stellen sich beim Zuhören auf
        float wiggle = (float) Math.sin(time * 2.1) * 4 + (float) Math.sin(time * 9) * mouth * 4;
        for (int sx = -1; sx <= 1; sx += 2) {
            float bx = sx * 62;
            float by = -185 + y;
            float angle = sx * (14 - attention * 10 + Math.min(1, scared * 2) * -8) + wiggle * sx;
            c.save();
            c.rotate(angle, bx, by);
            // Ohr: unten schmal, in der Mitte breit, oben rund
            float len = sx < 0 ? 290 : 272;
            path.rewind();
            path.moveTo(bx - 26, by + 20);
            path.cubicTo(bx - 62, by - 90, bx - 58, by - len + 36, bx, by - len);
            path.cubicTo(bx + 58, by - len + 36, bx + 62, by - 90, bx + 26, by + 20);
            path.close();
            fillPath(c, BLUE, bx, by - len / 2, 60, len / 2);
            path.rewind();
            path.moveTo(bx - 10, by - 6);
            path.cubicTo(bx - 38, by - 90, bx - 34, by - len + 66, bx, by - len + 30);
            path.cubicTo(bx + 34, by - len + 66, bx + 38, by - 90, bx + 10, by - 6);
            path.close();
            fillPath(c, INNER, bx, by - len / 2, 36, len / 2);
            c.restore();
        }

        // Kopf
        ball(c, 0, -70 + y, 176 * (1 + squash * 0.5f), 150, BLUE);
        eye(c, -70, -92 + y, 36, IRIS, BLUE);
        eye(c, 70, -92 + y, 36, IRIS, BLUE);
        glow(c, -118, -22 + y, 38, 24, 0xB0FF8A9A);
        glow(c, 118, -22 + y, 38, 24, 0xB0FF8A9A);
        // Schnauze mit Barthaaren, Nase und zwei Zähnen
        mouthShape(c, 0, 30 + y, 30, 42, LINE);
        ball(c, -36, 0 + y, 50, 40, LIGHT);
        ball(c, 36, 0 + y, 50, 40, LIGHT);
        stroke(0x803B6E96, 3);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int k = -1; k <= 1; k++) {
                c.drawLine(sx * 70, y + k * 12, sx * 150, y + k * 26 - 6, paint);
            }
        }
        float twitch = (float) Math.sin(time * 18) * (state == LISTEN ? 3 : 1);
        ball(c, 0, -30 + y + twitch, 20, 14, NOSE);
        float teeth = 34 + y + mouth * 10;
        fill(c, -13, teeth - 14, 0, teeth + 6, WHITE);
        fill(c, 1, teeth - 14, 13, teeth + 6, WHITE);
        stroke(0x803B6E96, 2.5f);
        c.drawRect(-13, teeth - 14, 13, teeth + 6, paint);
        c.drawLine(0.5f, teeth - 14, 0.5f, teeth + 6, paint);
        paint.setStyle(android.graphics.Paint.Style.FILL);
        c.restore();
        c.restore();
    }
}
