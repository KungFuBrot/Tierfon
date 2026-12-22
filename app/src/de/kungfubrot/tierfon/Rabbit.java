package de.kungfubrot.tierfon;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Der blaue Hase: sitzt im Gemüsegarten, schnüffelt, knabbert, grunzt vor Freude und klopft. */
final class Rabbit extends Animal {
    private static final int INK = 0xFF2C5580;
    private static final int BLUE = 0xFF7CC4F4;
    private static final int LIGHT = 0xFFEAF6FF;
    private static final int INNER = 0xFFFFC9DC;
    private static final int NOSE = 0xFFFF8FAB;
    private static final int IRIS = 0xFF3A62B0;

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
        c.scale(0.25f, 0.25f);
        c.translate(0, 45);
        draw(c);
    }

    @Override
    void drawScenery(Canvas c, float w, float h) {
        float s = w / 720f;
        sky(c, w, h, 0xFF72C6F8, 0xFFE6F7FF, 0.56f);
        hill(c, w * 0.15f, h * 0.63f, w * 0.6f, h * 0.13f, 0xFFB5E3A0);
        hill(c, w * 0.88f, h * 0.63f, w * 0.55f, h * 0.1f, 0xFF9DD686);
        tree(c, w * 0.1f, h * 0.555f, s, 4);
        bush(c, w * 0.9f, h * 0.57f, 0.8f * s, 0xFF63BE5C);
        ground(c, w, h, 0.575f, 0xFF9FDC80, 0xFF5FAE50);
        fence(c, w, h * 0.588f, s, 7, 0xFFF0DDBE);
        meadow(c, w, h, 0xFFFFFFFF, 0xFFFF9EC4);
        // Gemüsebeet mit Möhren
        merged(c, 0xFF5E3C1E, 5 * s, () ->
            ball(c, w * 0.5f, h * 0.782f, w * 0.6f, h * 0.036f, 0xFF9A6C40));
        for (int i = 0; i < 6; i++) {
            float x = w * (0.08f + i * 0.168f);
            float y = h * 0.775f;
            if (Math.abs(x - w * 0.5f) < w * 0.12f) continue;
            merged(c, 0xFFB0521A, 4 * s, () -> ball(c, x, y + 8 * s, 18 * s, 14 * s, 0xFFFF9338));
            for (int k = -1; k <= 1; k++) {
                c.save();
                c.rotate(k * 26 + (i % 2) * 6 - 3, x, y);
                merged(c, 0xFF2F7A3C, 3 * s, () -> ball(c, x, y - 26 * s, 7 * s, 26 * s, 0xFF6AC25C));
                c.restore();
            }
        }
    }

    @Override
    void drawLife(Canvas c, float w, float h) {
        sun(c, w * 0.15f, h * 0.09f, w * 0.072f);
        clouds(c, w, h, 2, 12, 0.12f, 0.1f);
        birds(c, w, h);
        butterfly(c, w, h, 0.7f, 0xFFFFD84A);
    }

    @Override
    void draw(Canvas c) {
        float y = -attention * 8;
        float squash = (float) Math.sin(time * 2.4) * 0.012f + bounce * 0.04f;

        shadow(c, 316, 200);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        jump(c, 318);
        c.save();
        c.rotate(tilt, 0, 190);
        c.translate(0, y);
        // Körper mit hellem Bauch
        c.save();
        c.scale(1 + squash, 1 - squash, 0, 300);
        sprite(c, BODY, -144, 26, 144, 314, g -> {
            merged(g, INK, 5, () -> ball(g, 0, 170, 134, 134, BLUE));
            oval(g, 0, 196, 84, 92, LIGHT);
        });
        c.restore();
        // Füße mit Sohle und Zehen
        sprite(c, FEET, -168, 222, 168, 330, g -> {
            for (int sx = -1; sx <= 1; sx += 2) {
                float fx = sx * 100;
                merged(g, INK, 5, () -> ball(g, fx, 276, 58, 44, BLUE));
                oval(g, sx * 104, 284, 27, 22, INNER);
                for (int k = -1; k <= 1; k++) {
                    oval(g, sx * 104 + k * 21, 252 + Math.abs(k) * 7, 9, 9, INNER);
                }
            }
        });
        // Pfoten: die rechte winkt
        c.save();
        c.translate(-82, 0);
        paw(c);
        c.restore();
        c.save();
        c.translate(84, 0);
        c.rotate(waveAngle(), 4, 146);
        c.scale(1, 1 + wave() * 0.3f, 0, 140);
        paw(c);
        c.restore();

        // Ohren: wackeln von selbst, stellen sich beim Zuhören auf
        float wiggle = (float) Math.sin(time * 2.1) * 4 + (float) Math.sin(time * 9) * mouth * 4;
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.translate(sx * 66, -178);
            c.rotate(sx * (13 - attention * 9 - Math.min(1, scared * 2) * 8 + wiggle));
            if (sx > 0) c.scale(1, 0.94f);
            sprite(c, EAR, -62, -226, 62, 30, g -> {
                merged(g, INK, 5, () -> longEar(g, 0, 20, 50, 236, BLUE));
                longEar(g, 0, -14, 27, 170, INNER);
            });
            c.restore();
        }

        // Kopf mit Haarschopf, Wangen und Barthaaren
        sprite(c, HEAD, -186, -256, 186, 70, g -> {
            merged(g, INK, 5, () -> ball(g, 0, -76, 166, 136, BLUE));
            path.rewind();
            path.moveTo(-26, -200);
            path.quadTo(-30, -238, -4, -248);
            path.quadTo(-6, -226, 6, -222);
            path.quadTo(16, -240, 34, -236);
            path.quadTo(20, -218, 26, -200);
            path.close();
            merged(g, INK, 4, () -> fillPath(g, BLUE, 0, -220, 60, 60));
            for (int sx = -1; sx <= 1; sx += 2) {
                cheek(g, sx * 122, -28, 27);
                stroke(0xB0355F86, 4);
                for (int k = 0; k <= 1; k++) {
                    g.drawLine(sx * 84, -12 + k * 18, sx * 178, -24 + k * 32, paint);
                }
                paint.setStyle(Paint.Style.FILL);
            }
        });
        for (int sx = -1; sx <= 1; sx += 2) {
            eye(c, sx * 66, -98, 43, IRIS, BLUE);
            brow(c, sx * 66, -98, 43, sx, INK);
        }
        // Mund, zwei Zähne, Schnauze und Nase
        mouthShape(c, 0, 22, 30, 44, INK);
        c.save();
        c.translate(0, open() * 6);
        sprite(c, TEETH, -24, 12, 24, 52, g -> {
            path.rewind();
            path.addRoundRect(-17, 20, 17, 45, 6, 6, Path.Direction.CW);
            merged(g, INK, 3, () -> fillPath(g, WHITE, 0, 28, 30, 30));
            stroke(INK, 3);
            g.drawLine(0, 22, 0, 44, paint);
            paint.setStyle(Paint.Style.FILL);
        });
        c.restore();
        oval(c, -30, -2, 42, 32, LIGHT);
        oval(c, 30, -2, 42, 32, LIGHT);
        c.save();
        c.translate(0, (float) Math.sin(time * 18) * (state == LISTEN ? 3 : 1));
        sprite(c, SNOUT, -28, -50, 28, -8, g -> {
            merged(g, 0xFFA83E62, 3, () -> ball(g, 0, -28, 21, 15, NOSE));
            oval(g, -7, -34, 6, 4, 0xB0FFFFFF);
        });
        c.restore();
        c.restore();
        c.restore();
    }

    private void paw(Canvas c) {
        sprite(c, FRONT_LEG, -38, 122, 38, 226, g ->
            merged(g, INK, 5, () -> ball(g, 0, 174, 28, 42, BLUE)));
    }

    private void longEar(Canvas c, float x, float y, float r, float len, int color) {
        path.rewind();
        path.moveTo(x - r * 0.45f, y);
        path.cubicTo(x - r * 1.25f, y - len * 0.4f, x - r * 1.15f, y - len, x, y - len);
        path.cubicTo(x + r * 1.15f, y - len, x + r * 1.25f, y - len * 0.4f, x + r * 0.45f, y);
        path.close();
        fillPath(c, color, x, y - len / 2, r, len / 2);
    }
}
