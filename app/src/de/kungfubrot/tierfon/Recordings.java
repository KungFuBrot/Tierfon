package de.kungfubrot.tierfon;

import android.content.res.AssetManager;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Aufnahmen echter Tiere aus {@code assets/tiere/<id>/}: {@code antwort-1.wav} usw. für Antworten,
 * {@code freude.wav} fürs Antippen, {@code schreck.wav} fürs Erschrecken. Mono, 22050 Hz, 16 Bit.
 * Die Dateien entstehen mit {@code scripts/tierlaute/schneiden.js} aus CC0-Aufnahmen von Freesound.
 */
final class Recordings {
    private Recordings() {
    }

    /** Alle Antworten eines Tieres, sortiert; leer, wenn es keine gibt. */
    static List<short[]> answers(AssetManager assets, String id) {
        List<short[]> out = new ArrayList<>();
        if (assets == null) return out;
        try {
            String[] names = assets.list("tiere/" + id);
            if (names == null) return out;
            Arrays.sort(names);
            for (String n : names) {
                if (!n.startsWith("antwort")) continue;
                short[] s = load(assets, id, n.substring(0, n.length() - 4));
                if (s != null) out.add(s);
            }
        } catch (IOException e) {
            Log.w("Tierfon", "Aufnahmen nicht lesbar: " + id, e);
        }
        return out;
    }

    /** Eine Aufnahme ohne Endung, z. B. "freude"; null, wenn es sie nicht gibt. */
    static short[] load(AssetManager assets, String id, String name) {
        if (assets == null) return null;
        try (InputStream in = assets.open("tiere/" + id + "/" + name + ".wav")) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[16384];
            for (int n; (n = in.read(chunk)) > 0; ) buf.write(chunk, 0, n);
            return pcm(buf.toByteArray());
        } catch (IOException e) {
            return null;
        }
    }

    /** Liest die Abtastwerte aus einer WAV-Datei; null bei falschem Format. */
    private static short[] pcm(byte[] b) {
        int pos = 12;
        boolean ok = false;
        while (pos + 8 <= b.length) {
            String id = new String(b, pos, 4, java.nio.charset.StandardCharsets.US_ASCII);
            int len = le32(b, pos + 4);
            if (id.equals("fmt ")) {
                ok = le16(b, pos + 10) == 1 && le32(b, pos + 12) == Synth.RATE && le16(b, pos + 22) == 16;
            } else if (id.equals("data") && ok) {
                int n = Math.min(len, b.length - pos - 8) / 2;
                short[] s = new short[n];
                for (int i = 0; i < n; i++) s[i] = (short) le16(b, pos + 8 + 2 * i);
                return s;
            }
            pos += 8 + len + (len & 1);
        }
        return null;
    }

    private static int le16(byte[] b, int i) {
        return (b[i] & 0xff) | (b[i + 1] << 8);
    }

    private static int le32(byte[] b, int i) {
        return (b[i] & 0xff) | (b[i + 1] & 0xff) << 8 | (b[i + 2] & 0xff) << 16 | (b[i + 3] & 0xff) << 24;
    }
}
