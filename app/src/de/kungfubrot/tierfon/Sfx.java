package de.kungfubrot.tierfon;

/**
 * Kurze Comicgeräusche für die Bedienung: Tippen, Hüpfen, Landen, Abnehmen, Auflegen. Sie werden
 * einmal im Hintergrund gerechnet und bleiben geladen, damit sie ohne Verzögerung kommen und auch
 * dann ausklingen, wenn der Bildschirm wechselt.
 */
final class Sfx {
    static final int TAP = 0;
    static final int BOING = 1;
    static final int LAND = 2;
    static final int PICKUP = 3;
    static final int BYE = 4;
    static final int SPARKLE = 5;

    private static final Synth.Clip[] CLIPS = new Synth.Clip[6];
    private static boolean started;

    private Sfx() {
    }

    /** Rechnet die Geräusche im Hintergrund aus; mehrfach aufrufen schadet nicht. */
    static synchronized void warmUp() {
        if (started) return;
        started = true;
        new Thread(() -> {
            put(TAP, Synth.tap());
            put(PICKUP, Synth.pickup());
            put(BYE, Synth.bye());
            put(BOING, Synth.boing());
            put(LAND, Synth.land());
            put(SPARKLE, Synth.sparkle());
        }).start();
    }

    private static void put(int k, short[] data) {
        Synth.Clip clip = new Synth.Clip(data);
        synchronized (CLIPS) {
            CLIPS[k] = clip;
        }
    }

    static void play(int k) {
        play(k, 1);
    }

    static void play(int k, float pitch) {
        Synth.Clip clip;
        synchronized (CLIPS) {
            clip = CLIPS[k];
        }
        if (clip != null) clip.play(pitch);
    }
}
