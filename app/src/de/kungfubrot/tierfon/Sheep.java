package de.kungfubrot.tierfon;

import android.graphics.Canvas;

import de.kungfubrot.tierfon.Synth.Call;
import de.kungfubrot.tierfon.Synth.Curve;

import java.util.Random;

/** Das Schaf: weiße Wolle, große Augen, Schlappohren. Steht unter dem Regenbogen und blökt. */
final class Sheep extends Animal {
    private static final int WOOL = 0xFFF8F6F1;
    private static final int FACE = 0xFFFBE7DA;
    private static final int LEGS = 0xFFF1D6C6;
    private static final int HOOF = 0xFFB98572;
    private static final int INNER = 0xFFF7B9C6;
    private static final int NOSE = 0xFFF29BAE;
    private static final int LINE = 0xFF9A5E58;
    private static final int IRIS = 0xFF1F6B66;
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
        c.scale(0.27f, 0.27f);
        c.translate(0, -10);
        draw(c);
    }

    @Override
    void drawBackground(Canvas c, float w, float h) {
        float s = w / 720f;
        sky(c, w, h, 0xFF8FD0F8, 0xFFE8F7FF, 0.58f);
        // Regenbogen
        int[] bands = {0x66FF6B6B, 0x66FFB347, 0x66FFE66D, 0x6687E08B, 0x666FB7FF, 0x66B48CFF};
        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setStrokeWidth(16 * s);
        for (int i = 0; i < bands.length; i++) {
            float rr = w * 0.62f - i * 16 * s;
            paint.setColor(bands[i]);
            c.drawArc(w * 0.62f - rr, h * 0.6f - rr, w * 0.62f + rr, h * 0.6f + rr, 180, 180,
                false, paint);
        }
        paint.setStyle(android.graphics.Paint.Style.FILL);
        sun(c, w * 0.12f, h * 0.08f, w * 0.065f);
        clouds(c, w, h, 2, 9, 0.12f, 0.1f);
        ball(c, w * 0.1f, h * 0.61f, w * 0.5f, h * 0.1f, 0xFFA9DD8F);
        ball(c, w * 0.8f, h * 0.6f, w * 0.55f, h * 0.085f, 0xFF9AD583);
        // Baum auf dem Hügel
        float tx = w * 0.86f;
        float ty = h * 0.55f;
        ball(c, tx, ty, 12 * s, 40 * s, 0xFF8A5A36);
        ball(c, tx, ty - 60 * s, 62 * s, 54 * s, 0xFF5DB04F);
        ball(c, tx - 30 * s, ty - 40 * s, 40 * s, 34 * s, 0xFF6CC05C);
        ball(c, tx + 32 * s, ty - 44 * s, 38 * s, 32 * s, 0xFF55A548);
        // Zwei kleine Schafe in der Ferne, die grasen
        for (int k = 0; k < 2; k++) {
            float fx = w * (0.18f + k * 0.2f);
            float fy = h * (0.565f + k * 0.012f);
            float nod = (float) Math.max(0, Math.sin(time * 0.9 + k * 2)) * 6 * s;
            ball(c, fx, fy, 30 * s, 20 * s, WOOL);
            ball(c, fx + 26 * s, fy + 6 * s + nod, 11 * s, 10 * s, 0xFF6B5A57);
            fill(c, fx - 16 * s, fy + 14 * s, fx - 11 * s, fy + 26 * s, 0xFF6B5A57);
            fill(c, fx + 11 * s, fy + 14 * s, fx + 16 * s, fy + 26 * s, 0xFF6B5A57);
        }
        ground(c, w, h, 0.6f, 0xFFA2DB86, 0xFF69B055);
        for (int i = 0; i < 6; i++) {
            float x = w * (0.06f + i * 0.18f);
            float y = h * (0.7f + (i % 3) * 0.05f);
            if (Math.abs(x - w * 0.5f) < w * 0.22f && y < h * 0.8f) continue;
            flower(c, x, y, s, i % 2 == 0 ? 0xFFFFFFFF : 0xFFFFE066);
        }
        butterfly(c, w, h, 0.4f, 0xFFFF9EC4);
    }

    /** Ein Bein von top bis bottom, Breite w, unten ein runder Huf mit Spalt. */
    private void leg(Canvas c, float x, float top, float bottom, float w, int color) {
        path.rewind();
        path.addRoundRect(x - w / 2, top, x + w / 2, bottom, w / 2, w / 2,
            android.graphics.Path.Direction.CW);
        fillPath(c, color, x, (top + bottom) / 2, w / 2, (bottom - top) / 2);
        float r = w * 0.45f;
        path.rewind();
        path.addRoundRect(new android.graphics.RectF(x - w / 2, bottom - 30, x + w / 2, bottom),
            new float[] {6, 6, 6, 6, r, r, r, r}, android.graphics.Path.Direction.CW);
        fillPath(c, HOOF, x, bottom - 15, w / 2, 15);
        stroke(0x80603A2E, 3);
        c.drawLine(x, bottom - 18, x, bottom - 2, paint);
        paint.setStyle(android.graphics.Paint.Style.FILL);
    }

    @Override
    void draw(Canvas c) {
        float y = 0;
        float puff = (float) Math.sin(time * 2) * 0.015f + bounce * 0.04f;

        glow(c, 0, 322, 230 - hop * 0.25f, 32, 0x66203018);
        // Beim Springen hebt das ganze Tier ab, der Schatten bleibt am Boden
        c.save();
        c.translate(0, -hop);
        // Beine: hinten etwas dunkler und kürzer, unten Hufe
        int back = mix(LEGS, 0xFF1A2238, 0.14f);
        leg(c, -138, 190, 308, 40, back);
        leg(c, 138, 190, 308, 40, back);
        leg(c, -64, 200, 326, 46, LEGS);
        leg(c, 64, 200, 326, 46, LEGS);
        // Wollkörper aus vielen Bällchen
        float bx = 188 * (1 + puff);
        float by = 100 * (1 - puff);
        for (int k = 0; k < 14; k++) {
            double a = Math.PI * 2 * k / 14;
            float px = (float) Math.cos(a) * bx;
            float py = 115 + y + (float) Math.sin(a) * by;
            ball(c, px, py, 58, 52, WOOL);
        }
        ball(c, 0, 115 + y, bx, by, WOOL);
        // Schwänzchen wackelt
        float wag = (float) Math.sin(time * 6) * (4 + mouth * 8);
        ball(c, 226 + wag, 72 + y, 34, 32, WOOL);

        c.save();
        c.rotate(tilt, 0, 0 + y);
        // Schlappohren: hängen, heben sich beim Zuhören etwas
        float flap = (float) Math.sin(time * 1.6) * 3;
        for (int sx = -1; sx <= 1; sx += 2) {
            c.save();
            c.rotate(sx * (-62 + attention * 22 - Math.min(1, scared * 2) * 18 + flap), sx * 118,
                -150 + y);
            ball(c, sx * 118, -88 + y, 46, 82, WOOL);
            ball(c, sx * 118, -78 + y, 26, 56, INNER);
            c.restore();
        }
        // Kopf: oben breit, unten schmalere Schnauze
        ball(c, 0, -40 + y, 112, 92, FACE);
        ball(c, 0, -112 + y, 148, 118, FACE);
        // Wollmütze mit Locke obendrauf
        for (int k = -3; k <= 3; k++) {
            ball(c, k * 40, -212 + y + Math.abs(k) * 12, 44, 40, WOOL);
        }
        ball(c, 6, -262 + y, 30, 30, WOOL);
        for (int sx = -1; sx <= 1; sx += 2) {
            eye(c, sx * 66, -104 + y, 48, IRIS, FACE);
            lashes(c, sx * 66, -104 + y, 48, sx, LASH);
        }
        glow(c, -104, -38 + y, 32, 22, 0x90FF7A90);
        glow(c, 104, -38 + y, 32, 22, 0x90FF7A90);
        ball(c, 0, 0 + y, 22, 15, NOSE);
        mouthShape(c, 0, 30 + y, 26, 36, LINE);
        c.restore();
        c.restore();
    }
}
