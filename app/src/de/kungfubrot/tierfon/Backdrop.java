package de.kungfubrot.tierfon;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** Ruhiger Hintergrund für die Kachelseiten: Himmel mit Wölkchen, unten Wiese. */
final class Backdrop extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Shader sky;
    private int height;

    @Override
    public void draw(Canvas c) {
        float w = getBounds().width();
        float h = getBounds().height();
        if (sky == null || height != getBounds().height()) {
            height = getBounds().height();
            sky = new LinearGradient(0, 0, 0, h * 0.8f, 0xFF9ADBFB, 0xFFFFF6DC,
                Shader.TileMode.CLAMP);
        }
        p.setColor(0xFF000000);
        p.setShader(sky);
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        cloud(c, w * 0.16f, h * 0.045f, w * 0.0011f);
        cloud(c, w * 0.6f, h * 0.06f, w * 0.0009f);
        cloud(c, w * 0.96f, h * 0.35f, w * 0.0011f);
        cloud(c, w * 0.02f, h * 0.55f, w * 0.0011f);
        p.setColor(0xFFC4EBA8);
        c.drawOval(-w * 0.4f, h * 0.86f, w * 0.8f, h * 1.2f, p);
        p.setColor(0xFFA5DE8B);
        c.drawOval(w * 0.2f, h * 0.9f, w * 1.5f, h * 1.2f, p);
    }

    private void cloud(Canvas c, float x, float y, float s) {
        p.setColor(0xD0FFFFFF);
        c.drawCircle(x - 46 * s, y, 28 * s, p);
        c.drawCircle(x + 46 * s, y + 2 * s, 26 * s, p);
        c.drawCircle(x, y - 14 * s, 42 * s, p);
        c.drawRoundRect(x - 74 * s, y, x + 72 * s, y + 28 * s, 14 * s, 14 * s, p);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter f) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
