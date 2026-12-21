package de.kungfubrot.tierfon;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.HashMap;
import java.util.Map;

/**
 * Zeichnet Sonne, Planeten, Mond und Rakete für das Weltall. Körper 0 ist die Sonne, 1 bis 8 die
 * Planeten von innen nach außen, {@link #MOON} der Mond. Maße der Oberflächen sind relativ zum
 * Radius r: (u, v) ist die Lage, ru und rv die Größe.
 */
final class SpaceArt {
    static final int MOON = 9;
    /** Grundfarbe jedes Körpers. */
    private static final int[] BASE = {0xFFFFC93A, 0xFF9C958F, 0xFFE8C57E, 0xFF2F7FE0, 0xFFD8673A,
        0xFFE9D3B0, 0xFFEBD49F, 0xFF9EDCE4, 0xFF3F66D6, 0xFFC4C4C4};

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF oval = new RectF();
    private final RectF dst = new RectF();
    private final Path disc = new Path();
    private final Path shape = new Path();
    private final Path cut = new Path();
    /** Fertig gezeichnete Körper, damit die bewegte Karte nicht jedes Bild neu rechnen muss. */
    private final Map<Long, Bitmap> sprites = new HashMap<>();

    // Rakete in eigenen Einheiten: Fuß bei (0, 0), Spitze bei (0, -100)
    private final Path hull = new Path();
    private final Path nose = new Path();
    private final Path side = new Path();
    private final Path flame = new Path();

    SpaceArt() {
        hull.moveTo(-16, -6);
        hull.lineTo(-16, -55);
        hull.quadTo(-16, -85, 0, -100);
        hull.quadTo(16, -85, 16, -55);
        hull.lineTo(16, -6);
        hull.quadTo(0, -2, -16, -6);
        hull.close();
        Path box = new Path();
        box.addRect(-20, -110, 20, -76, Path.Direction.CW);
        nose.op(hull, box, Path.Op.INTERSECT);
        box.rewind();
        box.addRect(7, -110, 20, 0, Path.Direction.CW);
        side.op(hull, box, Path.Op.INTERSECT);
    }

    /** Wie weit ein Körper über seinen Radius hinausragt (Leuchten der Sonne, Ringe). */
    static float margin(int i) {
        return i == 0 ? 1.42f : i == 6 ? 2.12f : i == 7 ? 1.66f : 1.02f;
    }

    /** Gesteinsplaneten und der Mond haben festen Boden; dort landet die Rakete. */
    static boolean solid(int i) {
        return (i >= 1 && i <= 4) || i == MOON;
    }

    /**
     * Zeichnet Körper i mit Radius r um (x, y), aus einem Bild, das einmal mit Radius renderR
     * gezeichnet wurde. Beim Heran- und Wegzoomen wird dasselbe Bild nur skaliert.
     */
    void sprite(Canvas c, int i, float x, float y, float r, float renderR) {
        long key = i * 100_000L + Math.round(renderR);
        Bitmap b = sprites.get(key);
        if (b == null) {
            int n = (int) Math.ceil(2 * renderR * margin(i)) + 4;
            b = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
            b.setHasMipMap(true);
            body(new Canvas(b), i, n / 2f, n / 2f, renderR);
            sprites.put(key, b);
        }
        float half = b.getWidth() / 2f * r / renderR;
        dst.set(x - half, y - half, x + half, y + half);
        c.drawBitmap(b, null, dst, bitmapPaint);
    }

    void body(Canvas c, int i, float x, float y, float r) {
        if (i == 0) {
            sun(c, x, y, r);
            return;
        }
        if (i == 6) saturnRing(c, x, y, r, true);
        if (i == 7) uranusRing(c, x, y, r, true);
        disc.rewind();
        disc.addCircle(x, y, r, Path.Direction.CW);
        p.setShader(null);
        p.setColor(BASE[i]);
        c.drawCircle(x, y, r, p);
        surface(c, i, x, y, r);
        // Licht von links oben, Schatten nach rechts unten
        shade(new RadialGradient(x - r * 0.35f, y - r * 0.35f, r * 1.65f,
            new int[] {0x30FFFFFF, 0x00000000, 0xB0000000}, new float[] {0, 0.45f, 1},
            Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
        if (i == 6) saturnRing(c, x, y, r, false);
        if (i == 7) uranusRing(c, x, y, r, false);
    }

    private void sun(Canvas c, float x, float y, float r) {
        shade(new RadialGradient(x, y, r * 1.4f, new int[] {0xAAFFB43A, 0x00FF9A20},
            new float[] {0.68f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r * 1.4f, p);
        shade(new RadialGradient(x - r * 0.2f, y - r * 0.2f, r * 1.25f,
            new int[] {0xFFFFF7B8, 0xFFFFCB3A, 0xFFF2841C}, new float[] {0, 0.55f, 1},
            Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
        disc.rewind();
        disc.addCircle(x, y, r, Path.Direction.CW);
        blob(c, x, y, r, -0.3f, 0.25f, 0.12f, 0.1f, 0x33FFFFFF);
        blob(c, x, y, r, 0.35f, -0.2f, 0.1f, 0.08f, 0x33FFFFFF);
        blob(c, x, y, r, 0.1f, 0.55f, 0.14f, 0.08f, 0x22FFFFFF);
    }

    private void surface(Canvas c, int i, float x, float y, float r) {
        switch (i) {
            case 1: // Merkur: Krater
            case MOON:
                int crater = i == 1 ? 0xFF77706A : 0xFF9C9C9C;
                blob(c, x, y, r, -0.35f, -0.3f, 0.18f, 0.18f, crater);
                blob(c, x, y, r, 0.3f, 0.1f, 0.22f, 0.22f, crater);
                blob(c, x, y, r, -0.1f, 0.45f, 0.14f, 0.14f, crater);
                blob(c, x, y, r, 0.45f, -0.45f, 0.1f, 0.1f, crater);
                blob(c, x, y, r, -0.6f, 0.2f, 0.1f, 0.1f, crater);
                break;
            case 2: // Venus: Wolkenschleier
                blob(c, x, y, r, -0.2f, -0.35f, 0.9f, 0.14f, 0x66FFF1C9);
                blob(c, x, y, r, 0.1f, 0.05f, 1.0f, 0.12f, 0x66FFF1C9);
                blob(c, x, y, r, -0.1f, 0.42f, 0.8f, 0.1f, 0x66FFF1C9);
                blob(c, x, y, r, 0.2f, -0.12f, 0.9f, 0.07f, 0x40B8873A);
                blob(c, x, y, r, -0.3f, 0.22f, 0.7f, 0.07f, 0x40B8873A);
                break;
            case 3: // Erde: Land, Wolken, Eis an den Polen
                int land = 0xFF4CAF50;
                blob(c, x, y, r, -0.45f, -0.35f, 0.28f, 0.22f, land);
                blob(c, x, y, r, -0.35f, -0.05f, 0.18f, 0.25f, land);
                blob(c, x, y, r, -0.22f, 0.35f, 0.15f, 0.28f, land);
                blob(c, x, y, r, 0.32f, -0.4f, 0.26f, 0.15f, land);
                blob(c, x, y, r, 0.36f, 0.0f, 0.22f, 0.3f, land);
                blob(c, x, y, r, 0.45f, 0.35f, 0.12f, 0.15f, land);
                blob(c, x, y, r, 0, -1.0f, 0.6f, 0.22f, 0xFFF4F8FF);
                blob(c, x, y, r, 0, 1.0f, 0.5f, 0.18f, 0xFFF4F8FF);
                blob(c, x, y, r, -0.1f, -0.6f, 0.5f, 0.06f, 0xCCFFFFFF);
                blob(c, x, y, r, 0.25f, 0.55f, 0.45f, 0.05f, 0xCCFFFFFF);
                blob(c, x, y, r, -0.55f, 0.15f, 0.3f, 0.05f, 0xCCFFFFFF);
                break;
            case 4: // Mars: dunkle Flecken, Eiskappe
                blob(c, x, y, r, -0.3f, -0.1f, 0.4f, 0.15f, 0x668E3418);
                blob(c, x, y, r, 0.25f, 0.25f, 0.35f, 0.12f, 0x668E3418);
                blob(c, x, y, r, 0.1f, -0.42f, 0.25f, 0.08f, 0x668E3418);
                blob(c, x, y, r, 0, -1.0f, 0.45f, 0.2f, 0xFFF8F1EC);
                break;
            case 5: // Jupiter: Streifen und der rote Fleck
                band(c, x, y, r, -1, -0.72f, 0xFFC9A27E);
                band(c, x, y, r, -0.55f, -0.38f, 0xFFB9794E);
                band(c, x, y, r, -0.2f, -0.05f, 0xFFD8B48C);
                band(c, x, y, r, 0.08f, 0.26f, 0xFFB06A42);
                band(c, x, y, r, 0.42f, 0.55f, 0xFFC99A70);
                band(c, x, y, r, 0.7f, 1, 0xFFBFA084);
                blob(c, x, y, r, 0.3f, 0.34f, 0.29f, 0.16f, 0xFFE7A27F);
                blob(c, x, y, r, 0.3f, 0.34f, 0.24f, 0.12f, 0xFFC2553A);
                break;
            case 6: // Saturn: blasse Streifen
                band(c, x, y, r, -1, -0.7f, 0xFFD8BB7E);
                band(c, x, y, r, -0.4f, -0.25f, 0xFFDCC08A);
                band(c, x, y, r, 0.1f, 0.22f, 0xFFD4B272);
                band(c, x, y, r, 0.5f, 0.62f, 0xFFDCC08A);
                break;
            case 7: // Uranus: kaum Muster
                band(c, x, y, r, -0.25f, 0.0f, 0x22FFFFFF);
                break;
            case 8: // Neptun: Streifen, dunkler Sturm, weiße Wolken
                band(c, x, y, r, -0.5f, -0.35f, 0x332A3E9A);
                band(c, x, y, r, 0.3f, 0.42f, 0x332A3E9A);
                blob(c, x, y, r, -0.25f, 0.12f, 0.22f, 0.12f, 0xFF263F9E);
                blob(c, x, y, r, -0.1f, 0.32f, 0.25f, 0.04f, 0xCCFFFFFF);
                blob(c, x, y, r, 0.3f, -0.3f, 0.2f, 0.035f, 0xCCFFFFFF);
                break;
            default:
                break;
        }
    }

    /**
     * Setzt einen Farbverlauf. Die Deckkraft des Pinsels wirkt auch auf Verläufe, deshalb vorher
     * volle Deckkraft (sonst erbt die Sonne die Durchsichtigkeit des zuletzt gezeichneten Sterns).
     */
    private void shade(Shader s) {
        p.setColor(0xFFFFFFFF);
        p.setShader(s);
    }

    /** Füllt den Teil der Form, der auf der Kugel liegt (geglättete Kanten, anders als clipPath). */
    private void inside(Canvas c, int color) {
        cut.op(shape, disc, Path.Op.INTERSECT);
        p.setColor(color);
        c.drawPath(cut, p);
    }

    private void blob(Canvas c, float x, float y, float r, float u, float v, float ru, float rv, int color) {
        shape.rewind();
        shape.addOval(x + (u - ru) * r, y + (v - rv) * r, x + (u + ru) * r, y + (v + rv) * r,
            Path.Direction.CW);
        inside(c, color);
    }

    private void band(Canvas c, float x, float y, float r, float v0, float v1, int color) {
        shape.rewind();
        shape.addRect(x - r, y + v0 * r, x + r, y + v1 * r, Path.Direction.CW);
        inside(c, color);
    }

    /** Saturns Ringe, schräg: die hintere Hälfte vor der Kugel zeichnen, die vordere danach. */
    private void saturnRing(Canvas c, float x, float y, float r, boolean back) {
        float[] size = {1.42f, 1.66f, 1.88f, 2.04f};
        float[] width = {0.14f, 0.22f, 0.06f, 0.12f};
        int[] color = {0xBBC9AE7E, 0xEEE8D4A8, 0x88B89E70, 0xCCD8C596};
        c.save();
        c.rotate(-16, x, y);
        p.setStyle(Paint.Style.STROKE);
        for (int k = 0; k < size.length; k++) {
            float rx = size[k] * r;
            float ry = rx * 0.3f;
            p.setStrokeWidth(width[k] * r);
            p.setColor(color[k]);
            oval.set(x - rx, y - ry, x + rx, y + ry);
            c.drawArc(oval, back ? 180 : 0, 180, false, p);
        }
        p.setStyle(Paint.Style.FILL);
        c.restore();
    }

    /** Uranus' schwacher Ring steht fast senkrecht, weil der Planet auf der Seite liegt. */
    private void uranusRing(Canvas c, float x, float y, float r, boolean back) {
        c.save();
        c.rotate(10, x, y);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * 0.05f);
        p.setColor(0x77CFF3F7);
        oval.set(x - r * 0.4f, y - r * 1.55f, x + r * 0.4f, y + r * 1.55f);
        c.drawArc(oval, back ? 90 : 270, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        c.restore();
    }

    /**
     * Rakete mit dem Fuß bei (x, y), Spitze in Richtung angle (Bogenmaß, -π/2 = nach oben),
     * Länge len. flame 0 bis 1 ist die Flamme; time lässt sie flackern.
     */
    void rocket(Canvas c, float x, float y, float angle, float len, float flame, float time) {
        c.save();
        c.translate(x, y);
        c.rotate((float) Math.toDegrees(angle) + 90);
        c.scale(len / 100f, len / 100f);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        if (flame > 0.01f) {
            float f = flame * (1 + 0.16f * (float) Math.sin(time * 41) + 0.08f * (float) Math.sin(time * 67));
            flame(c, 12, 62 * f, 0xFFFF7A1A);
            flame(c, 7, 36 * f, 0xFFFFE36B);
        }
        p.setColor(0xFFE0413A);
        fin(c, -1);
        fin(c, 1);
        p.setColor(0xFFF2F4F8);
        c.drawPath(hull, p);
        p.setColor(0x26000000);
        c.drawPath(side, p);
        p.setColor(0xFFE0413A);
        c.drawPath(nose, p);
        p.setColor(0xFF8A93A3);
        c.drawRect(-9, -7, 9, 0, p);
        p.setColor(0xFF7EC8F5);
        c.drawCircle(0, -56, 9, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3.5f);
        p.setColor(0xFF9AA6B8);
        c.drawCircle(0, -56, 9, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFB8302B);
        c.drawRoundRect(-3, -28, 3, 4, 2, 2, p);
        c.restore();
    }

    private void fin(Canvas c, int s) {
        shape.rewind();
        shape.moveTo(s * 14, -38);
        shape.lineTo(s * 34, -4);
        shape.lineTo(s * 34, 6);
        shape.lineTo(s * 14, -6);
        shape.close();
        c.drawPath(shape, p);
    }

    private void flame(Canvas c, float half, float length, int color) {
        flame.rewind();
        flame.moveTo(-half, -3);
        flame.quadTo(-half, length * 0.45f, 0, length);
        flame.quadTo(half, length * 0.45f, half, -3);
        flame.close();
        p.setColor(color);
        c.drawPath(flame, p);
    }
}
