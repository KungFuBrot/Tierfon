package de.kungfubrot.tierfon;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Environment;
import android.os.PowerManager;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Spielt die Musikdateien aus dem Ordner „Music“ des Telefons. Jeder Unterordner mit Musik ist
 * ein Album; Dateien direkt in „Music“ bilden das Album „Lieder“. Gespielt wird immer innerhalb
 * eines Albums: Nach dem letzten Titel geht es mit dem ersten desselben Albums weiter.
 */
final class Player {
    private static Player instance;

    /** Ein Album: Name (Ordnername) und seine Titel, nach Dateinamen sortiert. */
    static final class Album {
        final String name;
        final List<File> tracks = new ArrayList<>();

        Album(String name) {
            this.name = name;
        }
    }

    final List<Album> albums = new ArrayList<>();
    /** Das Album, aus dem gespielt wird; null, solange noch nichts gewählt ist. */
    Album album;
    /** Die Titel dieses Albums (die Warteschlange) und der aktuelle Titel darin. */
    final List<File> tracks = new ArrayList<>();
    int index = -1;

    private final Context app;
    private MediaPlayer mp;

    private Player(Context app) {
        this.app = app;
    }

    static Player get(Context c) {
        if (instance == null) instance = new Player(c.getApplicationContext());
        return instance;
    }

    /**
     * Liest die Alben neu ein, nur die von den Eltern freigegebenen. Ein laufender Titel bleibt
     * der aktuelle; gehört er zu einem abgeschalteten Album, hört die Musik auf.
     */
    void scan() {
        File current = index >= 0 && index < tracks.size() ? tracks.get(index) : null;
        albums.clear();
        for (Album a : find()) {
            if (Kiosk.albumAllowed(app, a.name)) albums.add(a);
        }
        album = null;
        tracks.clear();
        index = -1;
        for (Album a : albums) {
            int i = a.tracks.indexOf(current);
            if (i >= 0) {
                use(a);
                index = i;
            }
        }
        if (current != null && album == null) stop();
    }

    /** Alle Alben im Ordner „Music“, auch abgeschaltete (für den Elternbereich), nach Namen sortiert. */
    static List<Album> find() {
        List<Album> found = new ArrayList<>();
        File root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC);
        collect(root, root, 0, found);
        Collections.sort(found, (a, b) -> a.name.compareToIgnoreCase(b.name));
        return found;
    }

    private static void collect(File dir, File root, int depth, List<Album> found) {
        File[] files = dir.listFiles();
        if (files == null || depth > 4) return;
        Album here = new Album(dir.equals(root) ? "Lieder" : dir.getName());
        for (File f : files) {
            String n = f.getName().toLowerCase(Locale.ROOT);
            if (f.isDirectory()) {
                collect(f, root, depth + 1, found);
            } else if (n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".ogg")) {
                here.tracks.add(f);
            }
        }
        if (here.tracks.isEmpty()) return;
        Collections.sort(here.tracks);
        found.add(here);
    }

    private void use(Album a) {
        album = a;
        tracks.clear();
        tracks.addAll(a.tracks);
    }

    /** Spielt Titel i aus Album a; die Warteschlange wird dieses Album. */
    void play(Album a, int i) {
        if (a != album) use(a);
        play(i);
    }

    /**
     * Symbol für ein Album, geraten aus allgemeinen Wörtern im Ordnernamen. So muss kein
     * Albumtitel im Code stehen, und neue Alben bekommen von selbst ein passendes Bild.
     */
    static String symbol(String name) {
        String n = name.toLowerCase(Locale.GERMAN);
        if (has(n, "schlaf", "schläf", "schlaef", "nacht", "traum", "mond")) return "mond";
        if (has(n, "prinz", "könig", "koenig", "königin", "ritter", "schloss")) return "krone";
        if (has(n, "gemüse", "gemuese", "garten", "möhre", "moehre", "bauernhof")) return "moehre";
        if (has(n, "katze", "kater", "tier", "hund", "pferd")) return "katze";
        return "note";
    }

    private static boolean has(String n, String... words) {
        for (String w : words) {
            if (n.contains(w)) return true;
        }
        return false;
    }

    /** Kachelfarbe passend zum Symbol. */
    static int color(String symbol) {
        switch (symbol) {
            case "mond": return 0xFF4A5FA8;
            case "krone": return 0xFFC2569B;
            case "moehre": return 0xFF5CA845;
            case "katze": return 0xFFE07B2E;
            default: return 0xFFFF9F43;
        }
    }

    static String title(File f) {
        String n = f.getName();
        int dot = n.lastIndexOf('.');
        return dot > 0 ? n.substring(0, dot) : n;
    }

    boolean playing() {
        try {
            return mp != null && mp.isPlaying();
        } catch (IllegalStateException e) {
            return false;
        }
    }

    void play(int i) {
        if (tracks.isEmpty()) return;
        index = ((i % tracks.size()) + tracks.size()) % tracks.size();
        stop();
        try {
            mp = new MediaPlayer();
            mp.setDataSource(tracks.get(index).getPath());
            // Hält das Telefon wach, solange gespielt wird. Geht der Bildschirm aus, hält
            // MusicActivity.onStop die Musik ohnehin an.
            mp.setWakeMode(app, PowerManager.PARTIAL_WAKE_LOCK);
            mp.setOnCompletionListener(m -> play(index + 1));
            mp.prepare();
            mp.start();
            app.startService(new Intent(app, MusicService.class));
        } catch (Exception e) {
            stop();
        }
    }

    /** Stelle im aktuellen Titel in Millisekunden; 0, wenn keiner geladen ist. */
    int position() {
        try {
            return mp == null ? 0 : mp.getCurrentPosition();
        } catch (IllegalStateException e) {
            return 0;
        }
    }

    /** Länge des aktuellen Titels in Millisekunden; 0, wenn keiner geladen ist. */
    int duration() {
        try {
            return mp == null ? 0 : Math.max(0, mp.getDuration());
        } catch (IllegalStateException e) {
            return 0;
        }
    }

    /** Springt im aktuellen Titel an die Stelle ms. Läuft er, läuft er von dort weiter. */
    void seekTo(int ms) {
        if (mp == null) return;
        try {
            mp.seekTo(Math.max(0, Math.min(ms, duration() - 500)));
        } catch (IllegalStateException ignored) {
        }
    }

    /** Springt ms Millisekunden vor (positiv) oder zurück (negativ). */
    void skip(int ms) {
        seekTo(position() + ms);
    }

    void toggle() {
        if (mp == null) {
            play(Math.max(index, 0));
        } else if (playing()) {
            mp.pause();
            app.stopService(new Intent(app, MusicService.class));
        } else {
            mp.start();
            app.startService(new Intent(app, MusicService.class));
        }
    }

    /** Hält an, behält aber die Stelle im Titel; Start spielt von dort weiter. */
    void pause() {
        if (playing()) mp.pause();
        app.stopService(new Intent(app, MusicService.class));
    }

    void stop() {
        if (mp != null) {
            mp.release();
            mp = null;
        }
        app.stopService(new Intent(app, MusicService.class));
    }
}
