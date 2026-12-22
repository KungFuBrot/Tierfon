package de.kungfubrot.tierfon;

import android.content.Intent;
import android.app.Activity;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Der Startbildschirm des Telefons: Tiere anrufen, Musik, Wetter und Weltall, jeweils nur, wenn
 * die Eltern sie nicht abgeschaltet haben. Galerie und Kamera erscheinen nur, wenn die Eltern sie
 * freigegeben haben.
 */
public class HomeActivity extends BaseActivity {
    private static final long PARENT_HOLD_MS = 3000;

    @Override
    protected void onResume() {
        super.onResume();
        // Jedes Mal neu aufbauen, weil die Eltern im Elternbereich Kacheln an- und abschalten.
        FracLayout root = new FracLayout(this);
        root.setBackground(new Backdrop());
        Sfx.warmUp();

        List<TileView> tiles = new ArrayList<>();
        if (Kiosk.appAllowed(this, "call") && !Kiosk.allowedAnimals(this).isEmpty()) {
            tiles.add(tile(0xFF5CC46A, "call", AnimalsActivity.class));
        }
        if (Kiosk.appAllowed(this, "music")) tiles.add(tile(0xFFFF9F43, "note", MusicActivity.class));
        if (Kiosk.appAllowed(this, "weather")) {
            tiles.add(tile(0xFF4FA8E8, "weather", WeatherActivity.class));
        }
        if (Kiosk.appAllowed(this, "planet")) tiles.add(tile(0xFF2E3A78, "planet", SolarActivity.class));
        if (Kiosk.cameraAllowed(this)) {
            TileView camera = new TileView(this, 0xFF5B9BF0, "camera");
            camera.setOnClickListener(v -> launch(Kiosk.CAMERA));
            tiles.add(camera);
        }
        if (Kiosk.galleryAllowed(this)) {
            TileView gallery = new TileView(this, 0xFFB57BEA, "gallery");
            gallery.setOnClickListener(v -> launch(Kiosk.GALLERY));
            tiles.add(gallery);
        }

        // Zwei Spalten; eine einzelne Kachel in der letzten Reihe steht in der Mitte.
        int rows = (tiles.size() + 1) / 2;
        float top = 0.09f;
        float gap = 0.03f;
        float rh = (0.96f - top - gap * (rows - 1)) / rows;
        for (int i = 0; i < tiles.size(); i++) {
            boolean alone = i == tiles.size() - 1 && tiles.size() % 2 == 1;
            float x0 = alone ? 0.29f : i % 2 == 0 ? 0.06f : 0.52f;
            float y0 = top + (i / 2) * (rh + gap);
            root.add(tiles.get(i), x0, y0, x0 + 0.42f, y0 + rh);
        }

        // Versteckter Zugang zum Elternbereich: rechte obere Ecke drei Sekunden gedrückt halten.
        View corner = new View(this);
        Runnable open = () -> startActivity(new Intent(this, ParentActivity.class));
        corner.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                v.postDelayed(open, PARENT_HOLD_MS);
            } else if (e.getAction() == MotionEvent.ACTION_UP
                    || e.getAction() == MotionEvent.ACTION_CANCEL) {
                v.removeCallbacks(open);
            }
            return true;
        });
        root.add(corner, 0.8f, 0f, 1f, 0.08f);

        setContentView(root);
    }

    private TileView tile(int color, String icon, Class<? extends Activity> screen) {
        TileView t = new TileView(this, color, icon);
        t.setOnClickListener(v -> startActivity(new Intent(this, screen)));
        return t;
    }

    private void launch(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) return;
        try {
            startActivity(i);
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    public void onBackPressed() {
        // Vom Startbildschirm geht es nirgendwohin zurück.
    }
}
