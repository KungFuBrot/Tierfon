package de.kungfubrot.tierfon;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.SystemClock;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Erzeugt Töne rechnerisch: Klingelton, Comicgeräusche ({@link Sfx}) und Ersatz für Tierlaute,
 * zu denen es keine Aufnahme gibt ({@link Recordings}).
 *
 * Tierstimmen ({@link Call}) entstehen wie in einem Kehlkopf: Ein summender Grundton (die
 * „Stimmbänder“) läuft durch drei Resonanzfilter (den „Mundraum“). Tonhöhe, Lautstärke, Lage der
 * Resonanzen, Zittern und Hauch folgen je einem Verlauf ({@link Curve}). So entsteht ein Miau,
 * ein Mäh oder ein Wiehern. Geräusche ohne Stimme (Schnüffeln, Klopfen, Knabbern, Fauchen) sind
 * gefiltertes Rauschen. Die Rezepte für die einzelnen Laute stehen bei den Tieren.
 */
final class Synth {
    static final int RATE = 22050;
    /** Mundbewegung: so viele Lautstärkewerte pro Sekunde merkt sich ein Clip. */
    private static final int ENV_RATE = 50;

    private Synth() {}

    /**
     * Ein Ton, der mit wechselnder Tonhöhe abgespielt werden kann. Android gibt nur eine begrenzte
     * Zahl von AudioTracks her; wer zu viele anlegt, bekommt stumme. Deshalb wird ein Track erst
     * beim Abspielen geladen, und höchstens {@link #MAX_LOADED} bleiben geladen. Das alles passiert
     * in einem eigenen Thread, damit das Bild nicht ruckelt.
     */
    static final class Clip {
        private static final int MAX_LOADED = 8;
        private static final ExecutorService SOUND = Executors.newSingleThreadExecutor();
        /** Clips mit geladenem Track, der am längsten nicht benutzte zuerst; nur in SOUND benutzen. */
        private static final List<Clip> LOADED = new ArrayList<>();

        private final short[] data;
        private final float seconds;
        /** Lautstärkeverlauf 0 bis 1, damit sich der Mund passend zum Laut bewegt. */
        private final float[] env;
        private AudioTrack track;
        private long endsAt;

        Clip(short[] data) {
            this.data = data;
            seconds = data.length / (float) RATE;
            env = envelope(data);
        }

        /** Spielt den Ton ab und liefert seine Dauer in Sekunden. */
        float play(float pitch) {
            SOUND.execute(() -> start(pitch));
            return seconds / pitch;
        }

        private void start(float pitch) {
            if (track == null && !load()) return;
            LOADED.remove(this);
            LOADED.add(this);
            try {
                if (track.getPlayState() != AudioTrack.PLAYSTATE_STOPPED) track.stop();
                track.reloadStaticData();
                track.setPlaybackRate((int) (RATE * pitch));
                track.play();
                endsAt = SystemClock.uptimeMillis() + (long) (1000 * seconds / pitch) + 100;
            } catch (IllegalStateException e) {
                Log.w("Tierfon", "Ton nicht abspielbar", e);
            }
        }

        private boolean load() {
            while (LOADED.size() >= MAX_LOADED) LOADED.get(idle()).unload();
            for (int attempt = 0; attempt < 2; attempt++) {
                AudioTrack a = new AudioTrack(AudioManager.STREAM_MUSIC, RATE,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    data.length * 2, AudioTrack.MODE_STATIC);
                a.write(data, 0, data.length);
                if (a.getState() == AudioTrack.STATE_INITIALIZED) {
                    track = a;
                    return true;
                }
                a.release();
                // Kein Platz mehr: alles andere freigeben und noch einmal versuchen
                while (!LOADED.isEmpty()) LOADED.get(0).unload();
            }
            Log.w("Tierfon", "Kein AudioTrack frei, Ton bleibt stumm");
            return false;
        }

        /** Der am längsten nicht benutzte Clip, der gerade nicht klingt; sonst der älteste. */
        private static int idle() {
            long now = SystemClock.uptimeMillis();
            for (int i = 0; i < LOADED.size(); i++) if (LOADED.get(i).endsAt < now) return i;
            return 0;
        }

        private void unload() {
            LOADED.remove(this);
            if (track == null) return;
            try {
                track.stop();
            } catch (IllegalStateException ignored) {
            }
            track.release();
            track = null;
        }

        /** Lautstärke 0 bis 1 an der Stelle t (Sekunden seit dem Start, bei Tonhöhe pitch). */
        float level(float t, float pitch) {
            int i = (int) (t * pitch * ENV_RATE);
            return i < 0 || i >= env.length ? 0 : env[i];
        }

        /** Hält den Ton an und gibt den Track frei; er lässt sich danach wieder abspielen. */
        void release() {
            SOUND.execute(this::unload);
        }
    }

    private static float[] envelope(short[] data) {
        int step = RATE / ENV_RATE;
        float[] e = new float[data.length / step + 1];
        float max = 1;
        for (int k = 0; k < e.length; k++) {
            double sum = 0;
            int end = Math.min(data.length, (k + 1) * step);
            for (int i = k * step; i < end; i++) sum += data[i] * (double) data[i];
            e[k] = (float) Math.sqrt(sum / step);
            max = Math.max(max, e[k]);
        }
        for (int k = 0; k < e.length; k++) e[k] = (float) Math.pow(e[k] / max, 0.6);
        return e;
    }

    // --- Verläufe

    /** Ein Verlauf aus Stützpunkten (Zeit in Sekunden, Wert); dazwischen wird gerade verbunden. */
    static final class Curve {
        private final float[] t;
        private final float[] v;

        /** Paare aus Zeit und Wert, z. B. of(0, 400, 0.3f, 700, 0.8f, 450). */
        static Curve of(float... tv) {
            return new Curve(tv);
        }

        private Curve(float[] tv) {
            t = new float[tv.length / 2];
            v = new float[tv.length / 2];
            for (int k = 0; k < t.length; k++) {
                t[k] = tv[2 * k];
                v[k] = tv[2 * k + 1];
            }
        }

        float at(double time) {
            if (time <= t[0]) return v[0];
            for (int k = 1; k < t.length; k++) {
                if (time <= t[k]) {
                    double u = (time - t[k - 1]) / Math.max(1e-6, t[k] - t[k - 1]);
                    return (float) (v[k - 1] + (v[k] - v[k - 1]) * u);
                }
            }
            return v[v.length - 1];
        }
    }

    // --- Stimme

    /** Ein Ruf mit Stimme: alle Werte als Verlauf über die Zeit. */
    static final class Call {
        final float dur;
        /** Grundton in Hz. */
        Curve f0 = Curve.of(0, 200);
        /** Lautstärke der Stimme, 0 bis 1. */
        Curve voice = Curve.of(0, 1);
        /** Hauch (Rauschen durch den Mundraum), 0 bis 1. */
        Curve breath = Curve.of(0, 0);
        /** Die drei Resonanzen des Mundraums in Hz. */
        Curve f1 = Curve.of(0, 700);
        Curve f2 = Curve.of(0, 1500);
        Curve f3 = Curve.of(0, 2600);
        /** Zittern der Tonhöhe (Anteil, z. B. 0,04) und wie oft pro Sekunde. */
        Curve wobble = Curve.of(0, 0);
        float wobbleHz = 6;
        /** Pulsieren der Lautstärke (0 bis 1) und wie oft pro Sekunde: Blöken, Wiehern, Gurren. */
        Curve pulse = Curve.of(0, 0);
        float pulseHz = 8;
        /** Zweiter, tieferer Ton (Pferde wiehern mit zwei Tönen zugleich): Stärke und Verhältnis. */
        float second;
        float secondRatio = 0.5f;
        /** Rauheit: unregelmäßige Schwingung wie bei einer kratzigen Stimme, 0 bis 1. */
        float rough;
        /** Durch die Nase: dämpft die oberen Resonanzen, 0 bis 1. */
        float nasal;
        /** Klangfarbe der Stimmbänder: klein = weich, 1 = hell und schneidend. */
        float bright = 0.5f;
        /** Breite der Resonanzen, 1 = normal. */
        float width = 1;
        /** Nur für sing: Mund zu (0, summt wie „m“) bis offen (1). */
        Curve mouth = Curve.of(0, 1);

        Call(float dur) {
            this.dur = dur;
        }
    }

    /** Bandbreiten der drei Resonanzen in Hz. */
    private static final float[] WIDTH = {120, 150, 220};

    static float[] render(Call c, Random r) {
        int n = (int) (c.dur * RATE);
        float[] out = new float[n];
        Biquad[] res = {new Biquad(), new Biquad(), new Biquad()};
        double phase = 0;
        double phase2 = 0;
        double soft = 0;
        double soft2 = 0;
        double drift = 0;
        double shimmer = 1;
        double g2 = 0.7 * (1 - 0.7 * c.nasal);
        double g3 = 0.4 * (1 - 0.85 * c.nasal);
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            if ((i & 15) == 0) {
                res[0].bandpass(c.f1.at(t), c.f1.at(t) / (WIDTH[0] * c.width));
                res[1].bandpass(c.f2.at(t), c.f2.at(t) / (WIDTH[1] * c.width));
                res[2].bandpass(c.f3.at(t), c.f3.at(t) / (WIDTH[2] * c.width));
            }
            double noise = r.nextFloat() * 2 - 1;
            // langsames Schwanken der Tonhöhe, damit sie nicht wie eine Orgel klingt
            drift += (noise - drift) * 0.003;
            double hz = c.f0.at(t)
                * (1 + c.wobble.at(t) * Math.sin(2 * Math.PI * c.wobbleHz * t))
                * (1 + (0.02 + 0.2 * c.rough) * drift);
            phase += hz / RATE;
            if (phase >= 1) {
                phase -= 1;
                // jede Schwingung etwas anders laut: kratzige Stimme
                shimmer = 1 - c.rough * 0.7 * r.nextFloat();
            }
            soft += (1 - 2 * phase - soft) * c.bright;
            double voiced = soft * shimmer;
            if (c.second > 0) {
                phase2 += hz * c.secondRatio / RATE;
                if (phase2 >= 1) phase2 -= 1;
                soft2 += (1 - 2 * phase2 - soft2) * c.bright;
                voiced += c.second * soft2;
            }
            double p = c.pulse.at(t);
            double gate = 1;
            if (p > 0) {
                double shape = Math.pow(0.5 - 0.5 * Math.cos(2 * Math.PI * c.pulseHz * t), 1.5);
                gate = 1 - p + p * shape;
            }
            double excite = gate * (c.voice.at(t) * voiced + c.breath.at(t) * noise);
            out[i] = (float) (res[0].run(excite) + g2 * res[1].run(excite)
                + g3 * res[2].run(excite));
        }
        return out;
    }

    /** Wie stark eine breite Resonanz bei mid mit Breite width die Frequenz f anhebt (0 bis 1). */
    private static double peak(double f, double mid, double width) {
        double d = (f - mid) / width;
        return 1 / (1 + d * d);
    }

    /**
     * Für hohe Stimmen wie die der Katze: Die Stimme wird aus ihren Obertönen zusammengesetzt,
     * deren Stärke drei breite Resonanzen bestimmen. Bei 600 Hz Grundton liegen die Obertöne
     * so weit auseinander, dass die schmalen Filter von render sie meist verfehlen; die Stimme
     * pfeift dann, statt zu miauen. Nutzt f0, voice, breath, f1 bis f3, wobble, pulse, rough,
     * bright, width und mouth.
     */
    static float[] sing(Call c, Random r) {
        int n = (int) (c.dur * RATE);
        float[] out = new float[n];
        final int most = 24;
        double[] amp = new double[most + 1];
        Biquad air = new Biquad();
        // Abfall der Obertöne: weich bei bright 0, hell und näselnd bei 1
        double slope = 1.4 - 0.9 * c.bright;
        double phase = 0;
        double drift = 0;
        double shimmer = 1;
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double noise = r.nextFloat() * 2 - 1;
            drift += (noise - drift) * 0.003;
            double hz = c.f0.at(t)
                * (1 + c.wobble.at(t) * Math.sin(2 * Math.PI * c.wobbleHz * t))
                * (1 + (0.015 + 0.2 * c.rough) * drift);
            if ((i & 15) == 0) {
                double f1 = c.f1.at(t);
                double f2 = c.f2.at(t);
                double f3 = c.f3.at(t);
                double open = c.mouth.at(t);
                for (int k = 1; k <= most; k++) {
                    double f = k * hz;
                    if (f > 0.45 * RATE) {
                        amp[k] = 0;
                        continue;
                    }
                    double e = peak(f, f1, 300 * c.width) + 0.75 * peak(f, f2, 420 * c.width)
                        + 0.45 * peak(f, f3, 600 * c.width) + 0.02;
                    // Geschlossener Mund: nur das tiefe Summen kommt durch die Nase
                    e *= open + (1 - open) * Math.min(1, 600 / f);
                    amp[k] = e * Math.pow(k, -slope);
                }
                air.bandpass(f2, 1.4);
            }
            phase += hz / RATE;
            if (phase >= 1) {
                phase -= 1;
                shimmer = 1 - c.rough * 0.7 * r.nextFloat();
            }
            double voiced = 0;
            for (int k = 1; k <= most; k++) {
                if (amp[k] > 0) voiced += amp[k] * Math.sin(2 * Math.PI * k * phase);
            }
            double p = c.pulse.at(t);
            double gate = 1;
            if (p > 0) {
                double shape = Math.pow(0.5 - 0.5 * Math.cos(2 * Math.PI * c.pulseHz * t), 1.5);
                gate = 1 - p + p * shape;
            }
            out[i] = (float) (gate * (c.voice.at(t) * voiced * shimmer
                + c.breath.at(t) * 3 * air.run(noise)));
        }
        return out;
    }

    // --- Geräusche

    /**
     * Rauschen durch ein Band (hz, q) mit Lautstärkeverlauf env. flutter pulsiert es mit
     * flutterHz, wie bei flatternden Nüstern oder Lippen.
     */
    static float[] noise(float dur, float hz, float q, Curve env, Curve flutter, float flutterHz,
            Random r) {
        int n = (int) (dur * RATE);
        float[] out = new float[n];
        Biquad band = new Biquad();
        band.bandpass(hz, q);
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            double f = flutter.at(t);
            double gate = f > 0
                ? 1 - f + f * (0.5 - 0.5 * Math.cos(2 * Math.PI * flutterHz * t)) : 1;
            out[i] = (float) (band.run(r.nextFloat() * 2 - 1) * env.at(t) * gate);
        }
        return out;
    }

    /** Dumpfer Schlag: ein schnell abfallender, tiefer werdender Ton mit Knack am Anfang. */
    static float[] thud(float hz, float dur, Random r) {
        int n = (int) (dur * RATE);
        float[] out = new float[n];
        Biquad click = new Biquad();
        click.bandpass(hz * 3, 0.8);
        double ph = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) RATE;
            ph += hz * (1 - 0.45 * Math.min(1, t / dur)) / RATE;
            double body = Math.exp(-t * 28) * Math.sin(2 * Math.PI * ph);
            double sharp = click.run(r.nextFloat() * 2 - 1) * Math.exp(-t * 300);
            out[i] = (float) (body + 0.7 * sharp);
        }
        return out;
    }

    /**
     * Knacken, z. B. beim Knabbern: count kurze Knackser, zufällig über dur verteilt, durch ein
     * Band um hz.
     */
    static float[] crackle(float dur, int count, float hz, Random r) {
        int n = (int) (dur * RATE);
        float[] x = new float[n];
        for (int k = 0; k < count; k++) {
            int at = r.nextInt(Math.max(1, n - 40));
            float a = (0.3f + r.nextFloat()) * (r.nextBoolean() ? 1 : -1);
            for (int j = 0; j < 3; j++) x[at + j] += a * (1 - j * 0.35f);
        }
        Biquad b1 = new Biquad();
        Biquad b2 = new Biquad();
        b1.bandpass(hz, 0.9);
        b2.bandpass(hz * 0.4, 1.2);
        float[] out = new float[n];
        for (int i = 0; i < n; i++) out[i] = (float) (b1.run(x[i]) + 0.6 * b2.run(x[i]));
        return out;
    }

    // --- Zusammensetzen

    /** Legt die Teile hintereinander, zwischen je zwei Teilen gap Sekunden Pause. */
    static float[] join(float gap, float[]... parts) {
        int g = (int) (gap * RATE);
        int n = 0;
        for (float[] p : parts) n += p.length + g;
        float[] out = new float[n];
        int at = 0;
        for (float[] p : parts) {
            System.arraycopy(p, 0, out, at, p.length);
            at += p.length + g;
        }
        return out;
    }

    /** Mischt src ab Sekunde at mit der Lautstärke gain in dst. */
    static void add(float[] dst, float[] src, float at, float gain) {
        int start = (int) (at * RATE);
        for (int i = 0; i < src.length && start + i < dst.length; i++) {
            if (start + i >= 0) dst[start + i] += src[i] * gain;
        }
    }

    /** Leerer Puffer von dur Sekunden. */
    static float[] silence(float dur) {
        return new float[(int) (dur * RATE)];
    }

    /** Zufallszahl zwischen a und b. */
    static float rnd(Random r, float a, float b) {
        return a + r.nextFloat() * (b - a);
    }

    // --- Telefon

    /** Ein Schlag auf ein Holz-Xylophon mit der Tonhöhe hz, ab der Stelle at (Sekunden). */
    private static void bar(float[] x, float at, double hz, float volume, double decay) {
        int start = (int) (at * RATE);
        for (int i = start; i < x.length; i++) {
            double t = (i - start) / (double) RATE;
            double env = Math.exp(-t * decay) * Math.min(1, t * 500);
            if (t > 0.01 && env < 0.001) break;
            double a = 2 * Math.PI * hz * t;
            // Grundton, etwas Oktave, dazu der kurze helle Anschlag des Schlägels
            x[i] += (float) (volume * env * (Math.sin(a) + 0.18 * Math.sin(2 * a)
                + 0.3 * Math.exp(-t * 30) * Math.sin(3.93 * a)
                + 0.1 * Math.exp(-t * 60) * Math.sin(9.2 * a)));
        }
    }

    /** Klingelton: eine kleine, hüpfende Melodie mit Begleitung wie auf einem Xylophon. */
    static short[] ring() {
        float[] melody = {784, 1047, 1319, 1568, 1319, 0, 1397, 1175, 1397, 1760, 1568, 2093};
        float[] bass = {523, 0, 659, 0, 523, 0, 587, 0, 698, 0, 659, 0};
        float step = 0.135f;
        float[] x = new float[(int) (1.75f * RATE)];
        for (int k = 0; k < melody.length; k++) {
            float at = k * step + (k % 2 == 1 ? 0.02f : 0);  // leicht geschwungen
            if (melody[k] > 0) bar(x, at, melody[k], 1, 8);
            if (bass[k] > 0) bar(x, at, bass[k], 0.55f, 6);
        }
        return finish(x, 0.42f);
    }

    /** „Plopp“ beim Antippen eines Knopfes. */
    static short[] tap() {
        return sweep(0.07f, 520, 1050, 0, 0, 0.34f);
    }

    /** „Boing“ beim Hüpfen: Die Tonhöhe schnellt hoch und federt nach wie ein Gummiband. */
    static short[] boing() {
        return sweep(0.42f, 300, 640, 17, 0.2f, 0.42f);
    }

    /** Weiches „Pumm“ bei der Landung. */
    static short[] land() {
        return sweep(0.12f, 420, 170, 0, 0, 0.36f);
    }

    /**
     * Gleitender Ton von from nach to; wobble federt ihn wobbleHz-mal pro Sekunde, immer schwächer.
     * Die Obertöne sind nötig, weil der kleine Lautsprecher tiefe Töne kaum wiedergibt.
     */
    private static short[] sweep(float dur, double from, double to, double wobbleHz, double wobble,
            float peak) {
        float[] x = new float[(int) (dur * RATE)];
        double ph = 0;
        for (int i = 0; i < x.length; i++) {
            double u = i / (double) x.length;
            double t = i / (double) RATE;
            double hz = from + (to - from) * Math.sqrt(u);
            hz *= 1 + wobble * (1 - u) * Math.sin(2 * Math.PI * wobbleHz * t);
            ph += 2 * Math.PI * hz / RATE;
            double env = Math.min(1, t * 300) * (1 - u) * (1 - u * 0.4);
            x[i] = (float) (env * (Math.sin(ph) + 0.35 * Math.sin(2 * ph) + 0.18 * Math.sin(3 * ph)));
        }
        return finish(x, peak);
    }

    /** Auflegen: zwei Töne abwärts, „tü-dü“. */
    static short[] bye() {
        float[] x = new float[(int) (0.6f * RATE)];
        bar(x, 0, 1319, 1, 9);
        bar(x, 0.14f, 880, 1, 8);
        return finish(x, 0.34f);
    }

    /** Glitzern beim Streicheln: drei helle, leise Töne aufwärts. */
    static short[] sparkle() {
        float[] x = new float[(int) (0.6f * RATE)];
        bar(x, 0, 1568, 1, 12);
        bar(x, 0.07f, 2093, 0.9f, 12);
        bar(x, 0.14f, 2637, 0.8f, 10);
        return finish(x, 0.2f);
    }

    /** „Blubb“ beim Abnehmen. */
    static short[] pickup() {
        float dur = 0.2f;
        int n = (int) (dur * RATE);
        float[] x = new float[n];
        double ph = 0;
        for (int i = 0; i < n; i++) {
            double u = i / (double) n;
            ph += (360 + 760 * u * u) / RATE;
            double env = Math.pow(Math.sin(Math.PI * u), 0.7);
            x[i] = (float) (env * (Math.sin(2 * Math.PI * ph) + 0.2 * Math.sin(4 * Math.PI * ph)));
        }
        return finish(x, 0.38f);
    }

    // --- Klangerzeugung

    /** Bandpass mit 0 dB in der Mitte (Formel aus dem „Audio EQ Cookbook“). */
    static final class Biquad {
        private double b0;
        private double b2;
        private double a1;
        private double a2;
        private double x1;
        private double x2;
        private double y1;
        private double y2;

        void bandpass(double hz, double q) {
            double w = 2 * Math.PI * Math.max(40, Math.min(hz, 0.45 * RATE)) / RATE;
            double alpha = Math.sin(w) / (2 * Math.max(0.3, q));
            double a0 = 1 + alpha;
            b0 = alpha / a0;
            b2 = -alpha / a0;
            a1 = -2 * Math.cos(w) / a0;
            a2 = (1 - alpha) / a0;
        }

        double run(double x) {
            double y = b0 * x + b2 * x2 - a1 * y1 - a2 * y2;
            x2 = x1;
            x1 = x;
            y2 = y1;
            y1 = y;
            return y;
        }
    }

    /**
     * Gleichanteil weg, etwas Raumklang dazu, Stille am Ende kürzen und auf eine einheitliche
     * Lautheit bringen: Ziel ist eine Spitze von peak, bei gleich laut wirkenden Tönen. Laute mit
     * hohen Spitzen bei wenig Lautheit (Klopfen, Knabbern) dürfen bis 0,8 hinauf.
     */
    static short[] finish(float[] x, float peak) {
        double px = 0;
        double py = 0;
        for (int i = 0; i < x.length; i++) {
            double y = x[i] - px + 0.995 * py;
            px = x[i];
            py = y;
            x[i] = (float) y;
        }
        int d1 = (int) (0.031 * RATE);
        int d2 = (int) (0.047 * RATE);
        for (int i = x.length - 1; i >= 0; i--) {
            // rückwärts, damit der Nachhall nicht erneut nachhallt
            if (i >= d1) x[i] += 0.2f * x[i - d1];
            if (i >= d2) x[i] += 0.12f * x[i - d2];
        }
        float max = 1e-6f;
        for (float f : x) max = Math.max(max, Math.abs(f));
        int end = x.length;
        while (end > 1 && Math.abs(x[end - 1]) < max * 0.004f) end--;
        double sum = 0;
        for (int i = 0; i < end; i++) sum += x[i] * (double) x[i];
        float rms = (float) Math.sqrt(sum / end) + 1e-9f;
        float gain = Math.min(0.8f / max, peak * 0.2f / rms);
        int fadeIn = RATE / 500;
        int fadeOut = Math.min(end, RATE / 50);
        short[] s = new short[end];
        for (int i = 0; i < end; i++) {
            float g = gain;
            if (i < fadeIn) g *= i / (float) fadeIn;
            if (i > end - fadeOut) g *= (end - i) / (float) fadeOut;
            s[i] = (short) (Math.max(-1, Math.min(1, x[i] * g)) * 32767);
        }
        return s;
    }
}
