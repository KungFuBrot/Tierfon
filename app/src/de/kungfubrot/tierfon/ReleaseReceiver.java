package de.kungfubrot.tierfon;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Rückwege vom PC. Nur die adb-Shell darf diese Nachrichten schicken:
 * RELEASE hebt die Sperre auf, SET_USED setzt die heute verbrauchte Spielzeit (Minuten),
 * SET_PIN setzt die Eltern-PIN, LOCK beendet den Elternmodus sofort,
 * STATUS meldet Spielzeit und Freigaben, FORGET_WIFI löscht alle gespeicherten WLANs,
 * SET_LIMIT setzt die Spielzeit pro Tag (Minuten), SET_APPS und SET_ANIMALS geben genau die
 * genannten Apps bzw. Tiere frei (durch Komma getrennt), SET_ALBUMS gibt die Musikalben frei,
 * deren Name eines der Wörter enthält (z. B. "schlaf,ritter"), PARENT öffnet den Elternmodus wie
 * nach richtiger PIN (zum Testen vom PC; adb kann mit RELEASE ohnehin mehr).
 */
public class ReleaseReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = String.valueOf(intent.getAction());
        if (action.endsWith(".STATUS")) {
            StringBuilder apps = new StringBuilder();
            for (String id : Kiosk.APPS) {
                if (Kiosk.appAllowed(context, id)) apps.append(apps.length() > 0 ? "," : "").append(id);
            }
            if (Kiosk.cameraAllowed(context)) apps.append(",camera");
            if (Kiosk.galleryAllowed(context)) apps.append(",gallery");
            setResultData("used_min=" + Usage.usedMs(context) / 60_000
                + " used_s=" + Usage.usedMs(context) / 1000
                + " limit_min=" + Usage.limitMinutes(context)
                + " parent=" + Kiosk.parentMode(context)
                + " apps=" + apps
                + " animals=" + android.text.TextUtils.join(",", Kiosk.allowedAnimals(context))
                + " albums=" + albums(context));
        } else if (action.endsWith(".FORGET_WIFI")) {
            final PendingResult result = goAsync();
            final Context app = context.getApplicationContext();
            new Thread(() -> {
                result.setResultData(Kiosk.forgetWifi(app));
                result.finish();
            }).start();
        } else if (action.endsWith(".SET_LIMIT")) {
            int m = intent.getIntExtra("minutes", 0);
            if (m > 0) Usage.setLimitMinutes(context, m);
        } else if (action.endsWith(".SET_APPS")) {
            java.util.List<String> ids = list(intent.getStringExtra("ids"));
            for (String id : Kiosk.APPS) Kiosk.setAppAllowed(context, id, ids.contains(id));
            Kiosk.setCameraAllowed(context, ids.contains("camera"));
            Kiosk.setGalleryAllowed(context, ids.contains("gallery"));
        } else if (action.endsWith(".SET_ANIMALS")) {
            java.util.List<String> ids = list(intent.getStringExtra("ids"));
            for (String id : Kiosk.ANIMALS) Kiosk.setAnimalAllowed(context, id, ids.contains(id));
        } else if (action.endsWith(".SET_ALBUMS")) {
            // Wörter statt ganzer Ordnernamen, damit Umlaute und Leerzeichen nicht durch die
            // adb-Shell müssen: Ein Album ist an, wenn sein Name eines der Wörter enthält.
            java.util.Locale de = java.util.Locale.GERMAN;
            String[] words = String.valueOf(intent.getStringExtra("match")).toLowerCase(de).split(",");
            for (Player.Album a : Player.find()) {
                boolean on = false;
                for (String w : words) {
                    w = w.trim();
                    if (!w.isEmpty() && a.name.toLowerCase(de).contains(w)) on = true;
                }
                Kiosk.setAlbumAllowed(context, a.name, on);
            }
            Player.get(context).scan();
        } else if (action.endsWith(".PARENT")) {
            Kiosk.setParentMode(context, true);
        } else if (action.endsWith(".SET_USED")) {
            Usage.setUsedMs(context, intent.getIntExtra("minutes", 0) * 60_000L);
        } else if (action.endsWith(".SET_PIN")) {
            String pin = intent.getStringExtra("pin");
            if (pin != null && pin.matches("\\d{4,}")) {
                Kiosk.prefs(context).edit().putString("pin", pin).apply();
            }
        } else if (action.endsWith(".LOCK")) {
            Kiosk.setParentMode(context, false);
        } else if (action.endsWith(".RELEASE")) {
            Kiosk.release(context);
            Kiosk.setParentMode(context, true);
        }
    }

    /** Alle Alben mit an oder aus, z. B. „+Album A|-Album B“. */
    private static String albums(Context c) {
        StringBuilder s = new StringBuilder();
        for (Player.Album a : Player.find()) {
            s.append(s.length() > 0 ? "|" : "").append(Kiosk.albumAllowed(c, a.name) ? "+" : "-").append(a.name);
        }
        return s.toString();
    }

    private static java.util.List<String> list(String csv) {
        return java.util.Arrays.asList(String.valueOf(csv).replace(" ", "").split(","));
    }
}
