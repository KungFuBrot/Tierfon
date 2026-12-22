package de.kungfubrot.tierfon;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Der „Videoanruf“: erst klingelt es, dann nimmt das Tier ab. Das Kind kann mit dem Tier
 * sprechen, es antippen (dann hüpft es), es streicheln und es mit einem lauten Ruf erschrecken.
 */
public class CallActivity extends BaseActivity {
    private CallView view;
    private MicMeter mic;
    private boolean askedPermission;
    private String animalId;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        animalId = String.valueOf(getIntent().getStringExtra("animal"));
        FracLayout root = new FracLayout(this);
        view = new CallView(this);
        root.add(view, 0, 0, 1, 1);

        TileView hangup = new TileView(this, 0xFFE5484D, "hangup");
        hangup.round = true;
        hangup.setOnClickListener(v -> finish());
        root.add(hangup, 0.38f, 0.845f, 0.62f, 0.98f);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            mic = new MicMeter();
            mic.start();
        } else if (!askedPermission) {
            askedPermission = true;
            requestPermissions(new String[] {Manifest.permission.RECORD_AUDIO}, 1);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mic != null) {
            mic.shutdown();
            mic = null;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Bildschirm aus oder App verlassen: Der Anruf ist vorbei.
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        view.release();
    }

    private final class CallView extends View {
        private static final int HEART = 0;
        private static final int NOTE = 1;
        private static final int DUST = 2;
        private static final int STAR = 3;
        /** Farben der Noten: fröhlich bunt, reihum. */
        private final int[] noteColors = {0x5B6BE8, 0xF0508C, 0x18A890, 0xF08A24};

        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Random rng = new Random();
        private final Synth.Clip ring = new Synth.Clip(Synth.ring());
        /** Die unbewegte Kulisse, einmal gezeichnet: spart in jedem Bild viel Rechenzeit. */
        private Bitmap scenery;
        private Bitmap heart;
        private Bitmap star;
        /** Weg des Fingers beim Streicheln seit dem letzten Herz. */
        private float stroked;
        private int hearts;
        private float touchX;
        private float touchY;
        /** Schwebende Herzen, Noten, Sterne und Staub: x, y, vx, vy, Restzeit, Art, Farbe. */
        private final List<float[]> particles = new ArrayList<>();
        private final Animal animal = Animal.create(animalId);
        /** Die Stimme wird berechnet, während es klingelt. */
        private final Thread voice = new Thread(() -> {
            long t0 = SystemClock.uptimeMillis();
            animal.prepare(getContext().getAssets());
            Log.i("Tierfon", "Stimme fertig nach " + (SystemClock.uptimeMillis() - t0) + " ms");
        });
        private boolean answered;
        private float ringLeft = 1.8f;
        private float t;
        private float startleCooldown;
        private long last;
        private boolean released;

        CallView(Context c) {
            super(c);
            Sfx.warmUp();
            ring.play(1f);
            voice.start();
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            if (w <= 0 || h <= 0) return;
            scenery = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            scenery.setHasAlpha(false);
            animal.drawScenery(new Canvas(scenery), w, h);
            animal.cacheParts(w / 720f);
            heart = heart(21 * w / 720f);
            star = star(24 * w / 720f);
        }

        void release() {
            released = true;
            ring.release();
            waitForVoice();
            animal.release();
        }

        private void waitForVoice() {
            try {
                voice.join();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        private void spawn(int kind, float x, float y, int count) {
            for (int i = 0; i < count; i++) {
                particles.add(new float[] {
                    x + (rng.nextFloat() - 0.5f) * 120, y + (rng.nextFloat() - 0.5f) * 40,
                    (rng.nextFloat() - 0.5f) * 90, -120 - rng.nextFloat() * 90,
                    1.4f + rng.nextFloat() * 0.6f, kind, rng.nextInt(noteColors.length)});
            }
        }

        /** Staubwölkchen links und rechts der Füße oder Sterne rund um den Kopf. */
        private void burst(int kind, float x, float y, float speed, int count) {
            for (int i = 0; i < count; i++) {
                double a = kind == DUST ? (i % 2 == 0 ? Math.PI : 0) + (rng.nextFloat() - 0.5f) * 0.5f
                    : Math.PI * 2 * i / count;
                float vx = (float) Math.cos(a) * speed * (0.6f + 0.4f * rng.nextFloat());
                float vy = kind == DUST ? -30 * rng.nextFloat() : (float) Math.sin(a) * speed;
                particles.add(new float[] {x + vx * 0.35f, y + vy * 0.35f, vx, vy,
                    kind == DUST ? 0.5f : 0.9f, kind, i % noteColors.length});
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!answered) return true;
            float scale = getWidth() / 720f;
            float x = (e.getX() - getWidth() / 2f) / scale;
            float y = (e.getY() - getHeight() * 0.47f) / scale;
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                animal.lookAt(x, y);
                animal.poke();
                spawn(HEART, e.getX(), e.getY(), 3);
                stroked = 0;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                // Finger auf dem Tier hin und her: streicheln. Daneben schaut es dem Finger nach.
                animal.lookAt(x, y);
                if (Math.abs(x) < 230 && Math.abs(y) < 330) {
                    stroked += (float) Math.hypot(e.getX() - touchX, e.getY() - touchY) / scale;
                    if (stroked > 60) animal.pet();
                    if (stroked > 240) {
                        stroked = 61;
                        spawn(HEART, e.getX(), e.getY(), 1);
                        // Das Mikrofon hört nur zu, wenn es still ist; also nur leise und selten.
                        if (animal.isTalking() && ++hearts % 3 == 0) Sfx.play(Sfx.SPARKLE);
                    }
                }
            }
            touchX = e.getX();
            touchY = e.getY();
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            if (released) return;
            long now = System.nanoTime();
            float dt = last == 0 ? 0 : Math.min(0.1f, (now - last) / 1e9f);
            last = now;
            t += dt;
            float w = getWidth();
            float h = getHeight();
            float scale = w / 720f;
            float cx = w / 2;
            float cy = h * 0.47f;
            float mouthY = cy + animal.mouthY() * scale;

            animal.time = answered ? animal.time : t;
            c.drawBitmap(scenery, 0, 0, null);
            animal.drawLife(c, w, h);

            if (!answered) {
                // Klingeln: pulsierende Ringe um ein Bild des Tieres, das leicht wackelt
                ringLeft -= dt;
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(10 * scale);
                for (int i = 0; i < 3; i++) {
                    float ph = (t * 0.9f + i / 3f) % 1f;
                    p.setColor(0xFFFFFF | ((int) (255 * (1 - ph)) << 24));
                    c.drawCircle(cx, h / 2, w * (0.17f + 0.3f * ph), p);
                }
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFF4CC26A);
                c.drawCircle(cx, h / 2, w * 0.195f, p);
                p.setColor(0xFFFFFFFF);
                c.drawCircle(cx, h / 2, w * 0.178f, p);
                c.save();
                c.translate(cx, h / 2);
                c.rotate((float) Math.sin(t * 30) * 6);
                c.scale(scale * 1.15f, scale * 1.15f);
                animal.drawIcon(c);
                c.restore();
                if (ringLeft <= 0) {
                    ring.release();
                    waitForVoice();
                    Sfx.play(Sfx.PICKUP);
                    answered = true;
                    animal.start();
                }
                postInvalidateOnAnimation();
                return;
            }

            MicMeter m = mic;
            if (m != null) m.paused = animal.isTalking();
            startleCooldown -= dt;
            if (m != null && !animal.isTalking() && m.isLoud() && startleCooldown <= 0) {
                // Sehr lauter Ruf: das Tier erschrickt.
                animal.startle();
                burst(STAR, cx, cy - 110 * scale, 330 * scale, 8);
                startleCooldown = 3;
            }
            animal.update(dt, m != null && m.isVoice());
            if (animal.syllableStarted) {
                animal.syllableStarted = false;
                spawn(NOTE, cx + (rng.nextBoolean() ? 150 : -150) * scale, mouthY, 1);
            }

            if (animal.jumped) {
                animal.jumped = false;
                Sfx.play(Sfx.BOING, 0.92f + rng.nextFloat() * 0.2f);
            }
            if (animal.landed) {
                animal.landed = false;
                Sfx.play(Sfx.LAND);
                burst(DUST, cx, cy + 325 * scale, 330 * scale, 8);
            }

            c.save();
            c.translate(cx, cy);
            c.scale(scale, scale);
            animal.draw(c);
            c.restore();

            drawParticles(c, dt, scale);
            postInvalidateOnAnimation();
        }

        private void drawParticles(Canvas c, float dt, float scale) {
            p.setStyle(Paint.Style.FILL);
            for (Iterator<float[]> it = particles.iterator(); it.hasNext(); ) {
                float[] q = it.next();
                q[4] -= dt;
                if (q[4] <= 0) {
                    it.remove();
                    continue;
                }
                boolean floats = q[5] == HEART || q[5] == NOTE;
                q[0] += q[2] * dt + (floats ? (float) Math.sin(t * 3 + q[1] * 0.02f) * 20 * dt : 0);
                q[1] += q[3] * dt;
                int alpha = (int) (255 * Math.min(1, q[4] * 1.5f)) << 24;
                c.save();
                c.translate(q[0], q[1]);
                switch ((int) q[5]) {
                    case HEART:
                        p.setColor(alpha);
                        c.drawBitmap(heart, -heart.getWidth() / 2f, -heart.getHeight() / 2f, p);
                        break;
                    case STAR:
                        c.rotate(t * 200);
                        p.setColor(alpha);
                        c.drawBitmap(star, -star.getWidth() / 2f, -star.getHeight() / 2f, p);
                        break;
                    case DUST:
                        p.setColor(Math.min(200, (int) (400 * q[4])) << 24 | 0xFFFFFF);
                        c.drawCircle(0, 0, (14 + 34 * (0.5f - q[4])) * scale, p);
                        break;
                    default:
                        c.scale(scale, scale);
                        c.rotate((float) Math.sin(t * 5 + q[6]) * 12);
                        p.setColor(alpha | noteColors[(int) q[6]]);
                        c.drawOval(-15, -11, 13, 11, p);
                        c.drawRect(7, -44, 13, 0, p);
                        c.drawRoundRect(7, -46, 31, -33, 5, 5, p);
                        break;
                }
                c.restore();
            }
        }

        private Bitmap heart(float size) {
            Path path = new Path();
            path.moveTo(0, 0.95f * size);
            path.cubicTo(-1.7f * size, -0.2f * size, -0.9f * size, -1.35f * size, 0, -0.5f * size);
            path.cubicTo(0.9f * size, -1.35f * size, 1.7f * size, -0.2f * size, 0, 0.95f * size);
            path.close();
            return shape(path, size, 0xFFFF5C8A, 0xFFB02456);
        }

        private Bitmap star(float size) {
            Path path = new Path();
            for (int k = 0; k < 10; k++) {
                double a = -Math.PI / 2 + k * Math.PI / 5;
                float r = k % 2 == 0 ? size : size * 0.48f;
                if (k == 0) path.moveTo(0, -size);
                else path.lineTo((float) Math.cos(a) * r, (float) Math.sin(a) * r);
            }
            path.close();
            return shape(path, size, 0xFFFFD93B, 0xFFC07A10);
        }

        /** Zeichnet eine Form um (0, 0) mit Umriss in ein Bild; dessen Mitte ist (0, 0). */
        private Bitmap shape(Path path, float size, int fill, int line) {
            int n = (int) Math.ceil(size * 2.8f);
            Bitmap b = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            c.translate(n / 2f, n / 2f);
            p.setColor(line);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(size * 0.36f);
            c.drawPath(path, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(fill);
            c.drawPath(path, p);
            return b;
        }
    }
}
