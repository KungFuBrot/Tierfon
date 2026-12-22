package de.kungfubrot.tierfon;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Große, bunte Schaltfläche mit gezeichnetem Symbol. Kinder müssen nichts lesen können. */
class TileView extends View {
    private static final int WHITE = 0xFFFFFFFF;

    int color;
    String icon;
    boolean round;
    /** Optionale Beschriftung unten (z. B. Albumname); " - " trennt zwei Zeilen. */
    String label;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private Shader shine;
    private int shineColor;
    private int shineHeight;
    private final Path path = new Path();
    /** Für Tier-Kacheln: dasselbe Tier wie im Anruf, nur kleiner und ohne Bewegung. */
    private Animal animal;

    TileView(Context c, int color, String icon) {
        super(c);
        this.color = color;
        this.icon = icon;
        setClickable(true);
        setSoundEffectsEnabled(false);  // statt des Android-Klicks kommt ein eigenes „Plopp“
    }

    @Override
    public boolean performClick() {
        Sfx.play(icon.equals("hangup") ? Sfx.BYE : Sfx.TAP);
        return super.performClick();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        // Wie ein dicker Spielzeugknopf: unten eine dunkle Kante, in die er beim Drücken sinkt.
        // Durchscheinende Knöpfe (über Bildern) bleiben flach.
        boolean solid = color >>> 24 == 255;
        boolean down = isPressed() && isEnabled();
        float edge = solid ? Math.min(getWidth(), getHeight()) * 0.05f : 0;
        float sink = down ? edge * 0.8f : 0;
        float inset = down && !solid ? 8 : 0;
        r.set(inset, inset, getWidth() - inset, getHeight() - edge - inset);
        float s = Math.min(r.width(), r.height());
        float rad = s * (round ? 0.5f : 0.2f);
        int face = background();
        p.setStyle(Paint.Style.FILL);
        if (solid) {
            p.setColor(Animal.mix(face, 0xFF1A2238, 0.32f));
            c.drawRoundRect(r.left, r.top + edge, r.right, r.bottom + edge, rad, rad, p);
        }
        r.offset(0, sink);
        if (solid) {
            if (shine == null || shineColor != face || shineHeight != getHeight()) {
                shineColor = face;
                shineHeight = getHeight();
                shine = new LinearGradient(0, 0, 0, getHeight() * 0.45f,
                    Animal.mix(face, WHITE, 0.28f), face, Shader.TileMode.CLAMP);
            }
            p.setColor(0xFF000000);
            p.setShader(shine);
        } else {
            p.setColor(face);
        }
        c.drawRoundRect(r, rad, rad, p);
        p.setShader(null);
        if (solid && !round) {
            // kleiner Glanz oben links
            p.setColor(0x80FFFFFF);
            c.drawRoundRect(r.left + s * 0.13f, r.top + s * 0.055f, r.left + s * 0.36f,
                r.top + s * 0.095f, s * 0.02f, s * 0.02f, p);
            c.drawCircle(r.left + s * 0.42f, r.top + s * 0.075f, s * 0.02f, p);
        }

        // Symbole sind für ein Feld von 200 x 200 gezeichnet, Mittelpunkt bei (0, 0).
        c.save();
        if (label == null) {
            c.translate(r.centerX(), r.centerY());
            c.scale(s / 200f, s / 200f);
        } else {
            float k = Math.min(r.width(), r.height() * 0.62f);
            c.translate(r.centerX(), r.top + r.height() * 0.37f);
            c.scale(k / 200f, k / 200f);
        }
        drawIcon(c);
        c.restore();
        if (label != null) drawLabel(c);
    }

    private void drawLabel(Canvas c) {
        String[] lines = label.split(" - ", 2);
        float size = r.height() * 0.085f;
        p.setColor(WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(size);
        float y = r.bottom - r.height() * 0.07f - (lines.length - 1) * size * 1.2f;
        for (int i = 0; i < lines.length; i++) {
            p.setFakeBoldText(i == lines.length - 1);
            c.drawText(fit(lines[i].trim(), r.width() * 0.88f), r.centerX(), y + i * size * 1.2f, p);
        }
        p.setFakeBoldText(false);
    }

    /** Kürzt einen Text mit „…“, bis er in die Breite passt. */
    private String fit(String t, float width) {
        if (p.measureText(t) <= width) return t;
        while (t.length() > 1 && p.measureText(t + "…") > width) t = t.substring(0, t.length() - 1);
        return t.trim() + "…";
    }

    private int background() {
        return isEnabled() ? color : 0xFFC9CED6;
    }

    /** Fünfzackiger Stern mit Außenradius ro um (x, y). */
    private void star(Canvas c, float x, float y, float ro) {
        path.rewind();
        for (int k = 0; k < 10; k++) {
            double a = -Math.PI / 2 + k * Math.PI / 5;
            float rr = k % 2 == 0 ? ro : ro * 0.45f;
            float px = x + (float) Math.cos(a) * rr;
            float py = y + (float) Math.sin(a) * rr;
            if (k == 0) path.moveTo(px, py); else path.lineTo(px, py);
        }
        path.close();
        c.drawPath(path, p);
    }

    private void poly(Canvas c, float... xy) {
        path.rewind();
        path.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i], xy[i + 1]);
        path.close();
        c.drawPath(path, p);
    }

    private void drawIcon(Canvas c) {
        p.setColor(WHITE);
        switch (icon) {
            case "rabbit":
            case "horse":
            case "cat":
            case "sheep":
                if (animal == null) animal = Animal.create(icon);
                c.save();
                animal.drawIcon(c);
                c.restore();
                break;
            case "call":
                // Telefonhörer mit einer Pfote in der Biegung: steht für alle Tiere.
                // Der Griff ist ein Bogen um (cx, cy); Hör- und Sprechmuschel zeigen zur Mitte.
                float cx = 18;
                float cy = -16;
                float rr = 78;
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(30);
                p.setStrokeCap(Paint.Cap.ROUND);
                c.drawArc(cx - rr, cy - rr, cx + rr, cy + rr, 70, 130, false, p);
                p.setStyle(Paint.Style.FILL);
                for (int angle = 70; angle <= 200; angle += 130) {
                    c.save();
                    c.rotate(angle, cx, cy);
                    c.drawRoundRect(cx + 38, cy - 25, cx + rr + 16, cy + 25, 18, 18, p);
                    c.restore();
                }
                float px = cx + 18;
                float py = cy - 18;
                c.drawOval(px - 26, py - 14, px + 26, py + 30, p);
                c.drawCircle(px - 27, py - 15, 11, p);
                c.drawCircle(px - 10, py - 33, 11, p);
                c.drawCircle(px + 12, py - 33, 11, p);
                c.drawCircle(px + 29, py - 15, 11, p);
                break;
            case "weather":
                WeatherActivity.icon(c, p, path, WeatherActivity.CLOUDS, 0, 4, 1.45f);
                break;
            case "planet":
                // Planet mit Ring zwischen ein paar Sternen
                for (float[] st : new float[][] {{-70, -62, 5}, {62, -74, 4}, {74, 52, 5},
                        {-58, 66, 4}, {-80, 10, 3}, {30, 80, 3}}) {
                    c.drawCircle(st[0], st[1], st[2], p);
                }
                c.save();
                c.rotate(-22);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(9);
                p.setColor(0xFFE9E4FF);
                c.drawOval(-86, -22, 86, 22, p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFFFFC25A);
                c.drawCircle(0, 0, 44, p);
                p.setColor(0xFFF39C3A);
                c.drawRect(-42, -8, 42, 6, p);
                p.setStyle(Paint.Style.STROKE);
                p.setColor(0xFFE9E4FF);
                c.drawArc(-86, -22, 86, 22, 0, 180, false, p);
                p.setStyle(Paint.Style.FILL);
                c.restore();
                break;
            case "note":
                c.drawCircle(-34, 40, 22, p);
                c.drawCircle(36, 26, 22, p);
                c.drawRect(-22, -52, -12, 40, p);
                c.drawRect(48, -66, 58, 26, p);
                poly(c, -22, -52, 58, -66, 58, -42, -22, -28);
                break;
            case "mond":
                // schlafender Mond: Sichel, zwei Sterne, „z z z“
                c.drawCircle(-18, 12, 60, p);
                p.setColor(background());
                c.drawCircle(12, -12, 52, p);
                p.setColor(WHITE);
                star(c, -60, -62, 11);
                star(c, 60, 66, 9);
                p.setTextAlign(Paint.Align.CENTER);
                p.setFakeBoldText(true);
                p.setTextSize(26);
                c.drawText("z", 26, 4, p);
                p.setTextSize(36);
                c.drawText("z", 48, -26, p);
                p.setTextSize(48);
                c.drawText("z", 74, -62, p);
                p.setFakeBoldText(false);
                break;
            case "krone":
                poly(c, -72, 36, -76, -34, -36, 0, 0, -56, 36, 0, 76, -34, 72, 36);
                c.drawRoundRect(-78, 36, 78, 62, 8, 8, p);
                c.drawCircle(-76, -40, 11, p);
                c.drawCircle(0, -62, 13, p);
                c.drawCircle(76, -40, 11, p);
                p.setColor(background());
                c.drawCircle(-42, 49, 7, p);
                c.drawCircle(0, 49, 8, p);
                c.drawCircle(42, 49, 7, p);
                break;
            case "moehre":
                c.save();
                c.rotate(-24);
                path.rewind();
                path.moveTo(-28, -30);
                path.quadTo(-26, 34, 0, 86);
                path.quadTo(26, 34, 28, -30);
                path.close();
                c.drawPath(path, p);
                poly(c, -10, -32, -42, -84, 2, -42);
                poly(c, -4, -34, 0, -98, 10, -34);
                poly(c, 6, -32, 42, -82, 12, -26);
                p.setColor(background());
                p.setStrokeWidth(5);
                p.setStrokeCap(Paint.Cap.ROUND);
                c.drawLine(-20, -2, -6, -2, p);
                c.drawLine(6, 24, 18, 24, p);
                c.drawLine(-12, 48, -2, 48, p);
                c.restore();
                break;
            case "katze":
                c.drawCircle(0, 16, 64, p);
                poly(c, -62, -4, -56, -88, -10, -44);
                poly(c, 62, -4, 56, -88, 10, -44);
                p.setColor(background());
                c.drawOval(-34, -6, -16, 20, p);
                c.drawOval(16, -6, 34, 20, p);
                poly(c, -9, 32, 9, 32, 0, 42);
                p.setStrokeWidth(4);
                p.setStrokeCap(Paint.Cap.ROUND);
                c.drawLine(-20, 42, -58, 34, p);
                c.drawLine(-20, 48, -58, 52, p);
                c.drawLine(20, 42, 58, 34, p);
                c.drawLine(20, 48, 58, 52, p);
                break;
            case "camera":
                c.drawRoundRect(-66, -38, 66, 50, 14, 14, p);
                c.drawRoundRect(-30, -56, 14, -30, 8, 8, p);
                p.setColor(isEnabled() ? color : 0xFFC9CED6);
                c.drawCircle(0, 6, 30, p);
                p.setColor(WHITE);
                c.drawCircle(0, 6, 16, p);
                break;
            case "gallery":
                c.drawRoundRect(-66, -52, 66, 52, 14, 14, p);
                p.setColor(isEnabled() ? color : 0xFFC9CED6);
                c.drawCircle(-30, -18, 13, p);
                poly(c, -54, 40, -14, -2, 10, 22, 30, 4, 54, 40);
                break;
            case "back":
                poly(c, -46, 0, 14, -52, 14, -20, 50, -20, 50, 20, 14, 20, 14, 52);
                break;
            case "hangup":
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(26);
                p.setStrokeCap(Paint.Cap.ROUND);
                c.drawArc(-70, -10, 70, 130, 215, 110, false, p);
                p.setStyle(Paint.Style.FILL);
                break;
            case "play":
                poly(c, -34, -52, 54, 0, -34, 52);
                break;
            case "pause":
                c.drawRoundRect(-42, -50, -12, 50, 6, 6, p);
                c.drawRoundRect(12, -50, 42, 50, 6, 6, p);
                break;
            case "next":
                poly(c, -46, -46, 22, 0, -46, 46);
                c.drawRoundRect(26, -46, 46, 46, 6, 6, p);
                break;
            case "prev":
                poly(c, 46, -46, -22, 0, 46, 46);
                c.drawRoundRect(-46, -46, -26, 46, 6, 6, p);
                break;
            case "rew":
                poly(c, 0, -38, -52, 0, 0, 38);
                poly(c, 52, -38, 0, 0, 52, 38);
                break;
            case "ffw":
                poly(c, -52, -38, 0, 0, -52, 38);
                poly(c, 0, -38, 52, 0, 0, 38);
                break;
            case "left":
                poly(c, 36, -56, -48, 0, 36, 56);
                break;
            case "right":
                poly(c, -36, -56, 48, 0, -36, 56);
                break;
            case "list":
                // drei Zeilen mit Punkt: die Planeten untereinander
                for (int k = -1; k <= 1; k++) {
                    c.drawCircle(-46, k * 42, 13, p);
                    c.drawRoundRect(-24, k * 42 - 9, 62, k * 42 + 9, 9, 9, p);
                }
                break;
            case "orbit":
                // Sonne mit zwei Bahnen und zwei Planeten
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(6);
                c.drawCircle(0, 0, 44, p);
                c.drawCircle(0, 0, 76, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(0, 0, 20, p);
                c.drawCircle(34, -28, 11, p);
                c.drawCircle(-66, 38, 14, p);
                break;
            case "speak":
                // Lautsprecher mit zwei Schallbögen
                c.drawRoundRect(-66, -22, -36, 22, 4, 4, p);
                poly(c, -40, -22, -2, -54, -2, 54, -40, 22);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(11);
                p.setStrokeCap(Paint.Cap.ROUND);
                c.drawArc(-24, -30, 36, 30, -50, 100, false, p);
                c.drawArc(-26, -58, 66, 58, -50, 100, false, p);
                p.setStyle(Paint.Style.FILL);
                break;
            case "unknown":
                p.setTextSize(120);
                p.setTextAlign(Paint.Align.CENTER);
                p.setFakeBoldText(true);
                c.drawText("?", 0, 42, p);
                break;
            default:
                break;
        }
    }
}
