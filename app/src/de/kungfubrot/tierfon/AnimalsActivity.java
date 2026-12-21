package de.kungfubrot.tierfon;

import android.content.Intent;

import java.util.List;

/** Auswahl, welches Tier angerufen wird. Zu sehen sind nur die Tiere, die die Eltern freigeben. */
public class AnimalsActivity extends BaseActivity {
    @Override
    protected void onResume() {
        super.onResume();
        FracLayout root = new FracLayout(this);
        root.setBackgroundColor(0xFFE3F6FF);

        TileView back = new TileView(this, 0xFF7A8794, "back");
        back.round = true;
        back.setOnClickListener(v -> finish());
        root.add(back, 0.04f, 0.02f, 0.24f, 0.1325f);

        List<String> ids = Kiosk.allowedAnimals(this);
        // Zwei Spalten, senkrecht mittig; eine einzelne Kachel in der letzten Reihe steht in der Mitte.
        int rows = (ids.size() + 1) / 2;
        float h = 0.34f;
        float gap = 0.04f;
        float top = 0.18f + (0.72f - rows * h - (rows - 1) * gap) / 2;
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            TileView t = new TileView(this, color(id), id);
            t.setOnClickListener(v ->
                startActivity(new Intent(this, CallActivity.class).putExtra("animal", id)));
            boolean alone = i == ids.size() - 1 && ids.size() % 2 == 1;
            float x = alone ? 0.29f : i % 2 == 0 ? 0.06f : 0.52f;
            float y = top + (i / 2) * (h + gap);
            root.add(t, x, y, x + 0.42f, y + h);
        }
        setContentView(root);
    }

    private static int color(String id) {
        switch (id) {
            case "rabbit": return 0xFFCDE8FA;
            case "horse": return 0xFFF6DDC2;
            case "cat": return 0xFFE6DDF5;
            default: return 0xFFD3F0C4;
        }
    }
}
