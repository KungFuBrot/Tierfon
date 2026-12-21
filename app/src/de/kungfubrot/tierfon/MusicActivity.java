package de.kungfubrot.tierfon;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.TextView;

/**
 * Der Musikplayer. Oben die Alben als Kacheln mit Symbol; ein Tipp zeigt die Titel des Albums,
 * der Zurück-Pfeil wieder die Alben. Darunter ein Balken zum Springen im Titel mit je einer
 * Taste für 15 Sekunden zurück und vor, ganz unten drei große Tasten.
 */
public class MusicActivity extends BaseActivity {
    private Player player;
    private TileView playButton;
    private TextView empty;
    private ListView list;
    private GridView grid;
    private TextView title;
    /** Das Album, dessen Titel gerade zu sehen sind; null zeigt die Übersicht der Alben. */
    private Player.Album shown;
    private Progress progress;
    /** So weit springen die Tasten ◀◀ und ▶▶. */
    private static final int JUMP_MS = 15000;
    private boolean askedPermission;
    private int shownIndex = -2;
    private boolean shownPlaying;

    private final BaseAdapter adapter = new BaseAdapter() {
        @Override
        public int getCount() {
            return shown == null ? 0 : shown.tracks.size();
        }

        @Override
        public Object getItem(int i) {
            return shown.tracks.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public View getView(int i, View old, ViewGroup parent) {
            TextView t = old instanceof TextView ? (TextView) old : new TextView(MusicActivity.this);
            t.setText(Player.title(shown.tracks.get(i)));
            t.setTextSize(24);
            t.setSingleLine(true);
            t.setPadding(36, 34, 36, 34);
            boolean current = shown == player.album && i == player.index;
            t.setTextColor(current ? 0xFFFFFFFF : 0xFF4A3520);
            t.setBackgroundColor(current ? 0xFFFF9F43 : (i % 2 == 0 ? 0xFFFFF1E0 : 0xFFFFE2C2));
            return t;
        }
    };

    private final BaseAdapter albumAdapter = new BaseAdapter() {
        @Override
        public int getCount() {
            return player.albums.size();
        }

        @Override
        public Object getItem(int i) {
            return player.albums.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public View getView(int i, View old, ViewGroup parent) {
            Player.Album a = player.albums.get(i);
            String symbol = Player.symbol(a.name);
            TileView t = old instanceof TileView ? (TileView) old
                : new TileView(MusicActivity.this, 0, symbol);
            t.color = Player.color(symbol);
            t.icon = symbol;
            t.label = a.name;
            // Kacheln sollen nicht selbst klicken, sonst kommt der Tipp nicht beim Raster an
            t.setClickable(false);
            int h = (int) (getResources().getDisplayMetrics().heightPixels * 0.25f);
            t.setLayoutParams(new AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));
            t.invalidate();
            return t;
        }
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            refresh();
            list.postDelayed(this, 400);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        player = Player.get(this);
        FracLayout root = new FracLayout(this);
        root.setBackgroundColor(0xFFFFE2C2);

        TileView back = new TileView(this, 0xFF7A8794, "back");
        back.round = true;
        back.setOnClickListener(v -> onBackPressed());
        root.add(back, 0.04f, 0.02f, 0.24f, 0.1325f);

        list = new ListView(this);
        list.setAdapter(adapter);
        list.setDividerHeight(0);
        list.setOnItemClickListener((p, v, i, id) -> {
            player.play(shown, i);
            refresh();
        });
        root.add(list, 0.04f, 0.15f, 0.96f, 0.70f);

        grid = new GridView(this);
        grid.setNumColumns(2);
        grid.setHorizontalSpacing(24);
        grid.setVerticalSpacing(24);
        grid.setSelector(new android.graphics.drawable.ColorDrawable(0));
        grid.setAdapter(albumAdapter);
        grid.setOnItemClickListener((p, v, i, id) -> showAlbum(player.albums.get(i)));
        root.add(grid, 0.04f, 0.15f, 0.96f, 0.70f);

        title = new TextView(this);
        title.setTextSize(22);
        title.setTextColor(0xFF4A3520);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.add(title, 0.27f, 0.03f, 0.80f, 0.12f);

        empty = new TextView(this);
        empty.setText("Noch keine Musik.\nMP3-Dateien in den Ordner „Music“ kopieren,\ngern ein Unterordner je Album.");
        empty.setTextSize(22);
        empty.setTextColor(0xFF4A3520);
        empty.setGravity(Gravity.CENTER);
        root.add(empty, 0.08f, 0.15f, 0.92f, 0.70f);

        TileView rew = new TileView(this, 0xFFFF9F43, "rew");
        rew.round = true;
        rew.setOnClickListener(v -> {
            player.skip(-JUMP_MS);
            progress.invalidate();
        });
        root.add(rew, 0.04f, 0.715f, 0.18f, 0.79f);

        progress = new Progress(this);
        root.add(progress, 0.19f, 0.71f, 0.81f, 0.795f);

        TileView ffw = new TileView(this, 0xFFFF9F43, "ffw");
        ffw.round = true;
        ffw.setOnClickListener(v -> {
            player.skip(JUMP_MS);
            progress.invalidate();
        });
        root.add(ffw, 0.82f, 0.715f, 0.96f, 0.79f);

        TileView prev = new TileView(this, 0xFFFF9F43, "prev");
        prev.round = true;
        prev.setOnClickListener(v -> player.play(player.index - 1));
        root.add(prev, 0.06f, 0.83f, 0.30f, 0.965f);

        playButton = new TileView(this, 0xFFE8590C, "play");
        playButton.round = true;
        playButton.setOnClickListener(v -> {
            // Was soll laufen: das gezeigte Album, sonst das zuletzt gespielte, sonst das erste
            Player.Album want = shown != null ? shown : player.album != null ? player.album
                : player.albums.isEmpty() ? null : player.albums.get(0);
            if (want != null && want != player.album && !player.playing()) {
                player.play(want, 0);
            } else {
                player.toggle();
            }
            refresh();
        });
        root.add(playButton, 0.36f, 0.81f, 0.64f, 0.9675f);

        TileView next = new TileView(this, 0xFFFF9F43, "next");
        next.round = true;
        next.setOnClickListener(v -> player.play(player.index + 1));
        root.add(next, 0.70f, 0.83f, 0.94f, 0.965f);

        show(null);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            player.scan();
            String was = shown == null ? null : shown.name;
            shown = null;
            for (Player.Album a : player.albums) {
                if (a.name.equals(was)) shown = a;
            }
            // Läuft gerade Musik, gleich deren Album zeigen
            if (shown == null && player.playing()) shown = player.album;
            show(shown);
        } else if (!askedPermission) {
            askedPermission = true;
            requestPermissions(new String[] {Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
        }
        shownIndex = -2;
        list.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        list.removeCallbacks(tick);
    }

    /**
     * Musik gibt es nur, solange der Musikbereich zu sehen ist: Zurück zum Startbildschirm,
     * Home-Taste oder Bildschirm aus halten sie an. So läuft auch keine Musik ohne Spielzeit
     * (die zählt nur bei eingeschaltetem Bildschirm).
     */
    @Override
    protected void onStop() {
        super.onStop();
        player.pause();
    }

    @Override
    public void onBackPressed() {
        if (shown != null) {
            show(null);
        } else {
            super.onBackPressed();
        }
    }

    private void showAlbum(Player.Album a) {
        show(a);
        if (a == player.album && player.index >= 0) list.setSelection(Math.max(0, player.index - 1));
    }

    /** Zeigt die Titel von Album a oder, bei null, die Übersicht der Alben. */
    private void show(Player.Album a) {
        shown = a;
        list.setVisibility(a == null ? View.GONE : View.VISIBLE);
        grid.setVisibility(a == null ? View.VISIBLE : View.GONE);
        title.setText(a == null ? "" : a.name.replace(" - ", ": "));
        adapter.notifyDataSetChanged();
        albumAdapter.notifyDataSetChanged();
        if (a == null) grid.setSelection(0); else list.setSelection(0);
        shownIndex = -2;
        refresh();
    }

    private void refresh() {
        progress.invalidate();
        boolean playing = player.playing();
        if (player.index == shownIndex && playing == shownPlaying) return;
        shownIndex = player.index;
        shownPlaying = playing;
        empty.setVisibility(player.albums.isEmpty() ? View.VISIBLE : View.GONE);
        playButton.icon = playing ? "pause" : "play";
        playButton.invalidate();
        adapter.notifyDataSetChanged();
    }

    /** Minuten und Sekunden, z. B. 3:07. */
    static String time(int ms) {
        int sec = ms / 1000;
        return sec / 60 + ":" + (sec % 60 < 10 ? "0" : "") + sec % 60;
    }

    /** Balken mit dem Fortschritt des Titels. Tippen oder Ziehen springt an die Stelle. */
    private final class Progress extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** Während der Finger auf dem Balken liegt: seine Stelle (0 bis 1), sonst -1. */
        private float drag = -1;

        Progress(Context c) {
            super(c);
        }

        private float inset() {
            return getHeight() * 0.3f;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int d = player.duration();
            if (d <= 0) return true;
            float f = (e.getX() - inset()) / (getWidth() - 2 * inset());
            f = Math.max(0, Math.min(1, f));
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                    drag = f;
                    break;
                case MotionEvent.ACTION_UP:
                    player.seekTo((int) (f * d));
                    drag = -1;
                    break;
                default:
                    drag = -1;
                    break;
            }
            invalidate();
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            int d = player.duration();
            int pos = drag >= 0 ? (int) (drag * d) : player.position();
            float f = d > 0 ? Math.min(1, pos / (float) d) : 0;
            float left = inset();
            float right = w - inset();
            float y = h * 0.36f;
            float half = h * 0.08f;
            p.setColor(0xFFFFF1E0);
            c.drawRoundRect(left, y - half, right, y + half, half, half, p);
            if (d <= 0) return;
            float x = left + f * (right - left);
            p.setColor(0xFFE8590C);
            c.drawRoundRect(left, y - half, Math.max(left + 2 * half, x), y + half, half, half, p);
            p.setColor(0x33000000);
            c.drawCircle(x, y + h * 0.03f, h * 0.22f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(x, y, h * 0.22f, p);
            p.setColor(0xFFE8590C);
            c.drawCircle(x, y, h * 0.11f, p);
            p.setColor(0xFF4A3520);
            p.setTextSize(h * 0.25f);
            p.setTextAlign(Paint.Align.LEFT);
            c.drawText(time(pos), left - h * 0.1f, h * 0.95f, p);
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText(time(d), right + h * 0.1f, h * 0.95f, p);
        }
    }
}
