# Tierfon

Tierfon macht aus einem alten Android-Smartphone ein Spieltelefon für kleine Kinder. Das Kind kann Tiere „anrufen“, Musik und Hörspiele hören, mit dem Wetter spielen und das Weltall erkunden. Es gibt kein Internet, keine Werbung, keinen App-Store und keine echten Anrufe. Die Eltern bestimmen, wie lange am Tag gespielt wird, wie laut es werden darf und welche Apps, Tiere und Alben das Kind sieht.

| Startbildschirm | Tier anrufen | Wetter | Weltall |
|---|---|---|---|
| ![Startbildschirm](shots/home.png) | ![Pferd am Telefon](shots/horse.png) | ![Wetter](shots/weather.png) | ![Planetenbahnen](shots/solar.png) |

Für Eltern gibt es eine eigene [Anleitung](ANLEITUNG.md), die die Bedienung am Telefon erklärt.

## Warum?

In vielen Schubladen liegt ein altes Smartphone: zu langsam für aktuelle Apps, ohne Sicherheitsupdates, aber mit funktionierendem Bildschirm, Lautsprecher und Mikrofon. Kleine Kinder wollen gern ein eigenes Telefon „wie die Großen“. Ein normales Smartphone ist dafür aber nicht gedacht: Es hat Internet, Werbung, App-Stores und keine Grenze für die Spielzeit.

Tierfon nutzt so ein Gerät weiter, statt es wegzuwerfen, und macht daraus etwas, das genau für ein Kind passt:

- **Nichts lesen müssen:** große bunte Kacheln mit gezeichneten Bildern, wenige Knöpfe.
- **Nichts verlässt das Telefon:** kein Internet, kein Konto, keine Daten. Das Mikrofon misst nur, wie laut es ist; es wird nichts aufgenommen.
- **Eltern behalten die Kontrolle:** Spielzeit pro Tag, Lautstärkegrenze, Freigaben für Apps, Tiere und Musikalben, alles hinter einer PIN.
- **Kein Ausweg für das Kind, immer ein Rückweg für Eltern:** Das Kind kommt nicht aus Tierfon heraus, die Eltern jederzeit mit PIN oder über den PC.

Entstanden ist Tierfon für ein eigenes Kind auf einem Moto G der 3. Generation von 2015. Die vier Tiere sind dessen Kuscheltieren nachempfunden.

**Stand (21.12.2026):** Die App läuft auf dem Moto G, und die Sperre ist dort aktiv. Getestet sind die vier Tiere, der Musikplayer, die Wetter-App, das Weltall mit Raketenflug, das Zeitlimit, die Lautstärkegrenze, die Freigaben im Elternbereich, die Sperre und beide Rückwege. Noch nicht getestet ist Bluetooth.

## Die Apps

Der Startbildschirm zeigt bis zu vier große Kacheln: Tiere anrufen (Telefonhörer mit Pfote), Musik, Wetter und Weltall. Kamera und Galerie kommen als weitere Kacheln dazu, wenn die Eltern sie freigeben. Oben rechts zeigt eine Batterie, wie viel Spielzeit heute noch übrig ist. Alles andere auf dem Telefon ist ausgeblendet oder gesperrt.

### Tiere anrufen

| Tierauswahl | Es klingelt | Hase | Katze | Schaf |
|---|---|---|---|---|
| ![Tierauswahl](shots/animals.png) | ![Es klingelt](shots/ring.png) | ![Hase](shots/rabbit.png) | ![Katze](shots/cat.png) | ![Schaf](shots/sheep.png) |

Das Kind wählt ein Tier, es klingelt, und das Tier nimmt mit einem „Blubb“ ab. Es gibt einen blauen Hasen, ein braunes Pferd mit Zopf, eine graue Katze mit lila Augen und ein Schaf, jedes in seiner eigenen Kulisse (Gemüsegarten, Koppel, Kinderzimmer, Wiese mit Regenbogen).

- **Sprechen:** Spricht das Kind, hört das Tier zu: große Augen, Kopf schief. Wird es still, antwortet das Tier mit einem echten Tierlaut, der Mund bewegt sich, Noten steigen auf.
- **Antippen:** Das Tier lacht und hüpft, Herzen steigen auf.
- **Laut rufen:** Das Tier erschrickt und springt hoch.
- **Von selbst:** Alle paar Sekunden meldet sich das Tier, auch wenn nichts passiert.

Die Laute sind Aufnahmen echter Tiere von Freesound, alle unter der freien Lizenz CC0 ([Quellen](#quellen-der-tierlaute)):

| Tier | Antworten | Angetippt | Erschreckt |
|---|---|---|---|
| Hase | knabbert, niest, schnüffelt, grunzt leise | grunzt vor Freude | klopft zweimal mit den Hinterläufen |
| Pferd | wiehert, schnaubt, brummelt | brummelt und wiehert | schnaubt |
| Katze | miaut, maunzt wie ein Kätzchen, schnurrt | maunzt und schnurrt | faucht |
| Schaf | blökt | blökt hoch wie ein Lamm | blökt laut |

Schnüffeln und Grunzen des Hasen gibt es nicht als gute freie Aufnahme; sie werden im Code erzeugt.

### Musik

| Alben | Ein Album spielt |
|---|---|
| ![Alben als Kacheln](shots/music.png) | ![Titel eines Albums](shots/music-album.png) |

Ein einfacher Player für MP3-, M4A- und OGG-Dateien aus dem Ordner `Music` des Telefons, gedacht für Kinderlieder und Hörspiele. (Die Alben auf den Bildern sind Beispiele.) Wie Musik auf das Telefon kommt, steht unter [Neue Musik aufs Telefon](#neue-musik-aufs-telefon).

- Jeder Unterordner ist ein Album und erscheint als große Kachel mit Namen und einem Bild. Das Bild ergibt sich aus Wörtern im Ordnernamen: „schlaf“ oder „nacht“ gibt einen schlafenden Mond, „prinz“, „könig“ oder „ritter“ eine Krone, „gemüse“ oder „garten“ eine Möhre, „tier“ oder „katze“ eine Katze, alles andere eine Note. Dateien direkt in `Music` bilden das Album „Lieder“.
- Ein Tipp auf ein Album zeigt seine Titel. Unten sind drei große Tasten (zurück, Start/Pause, weiter), darüber ein Balken zum Springen im Titel und ◀◀/▶▶ für 15 Sekunden zurück und vor.
- Gespielt wird innerhalb eines Albums, nach dem letzten Titel wieder der erste. Die Reihenfolge ergibt sich aus den Dateinamen, also am besten „01 - Titel.mp3“.
- Musik spielt nur, solange der Player zu sehen ist. Zurück zum Startbildschirm, Home-Taste oder Bildschirm aus halten sie an; Start spielt später an derselben Stelle weiter. So läuft keine Musik an der Spielzeit vorbei.
- Im Elternbereich hat jedes Album einen Schalter. Ein neu aufgespielter Ordner ist sofort freigegeben.

### Wetter

![Wetter](shots/weather.png)

Ein Wetter zum Spielen, ohne echte Wetterdaten. Die App denkt sich eine Vorhersage für fünf Tage aus, die zur Jahreszeit passt und an einem Tag gleich bleibt: Sonne, Wolken, Regen, Gewitter, Schnee oder Wind. Oben steht der gewählte Tag groß mit Symbol und Temperatur, darunter zieht auf einem kleinen Regenradar das Wetter über eine ausgedachte Landkarte mit dem eigenen Haus. Unten tippt das Kind einen der fünf Tage an.

### Weltall

| Planetenbahnen | Liste | Planet angeflogen |
|---|---|---|
| ![Planetenbahnen](shots/solar.png) | ![Liste der Planeten](shots/solar-list.png) | ![Jupiter mit Rakete](shots/planet.png) |

Die Sonne und die acht Planeten, einfach gehalten (angelehnt an die Website [Unser Sonnensystem](https://github.com/KungFuBrot/SolarSystem)):

- **Planetenbahnen:** Die Planeten kreisen um die Sonne, innen schneller als außen, die Erde mit ihrem Mond. Auf der Erde steht eine Rakete.
- **Liste:** Der runde Knopf unten wechselt zu Sonne und Planeten untereinander, in ihrer Reihenfolge von der Sonne aus.
- **Raketenflug:** Tippt das Kind einen Himmelskörper an, startet die Rakete, fliegt in einem Bogen hin und landet. Auf Merkur, Venus, Erde und Mars steht sie auf dem Boden, über den Gasplaneten schwebt sie, an der Sonne hält sie Abstand.
- **Große Ansicht:** der Planet groß mit Namen und zwei kurzen Sätzen. Der Lautsprecher-Knopf oder ein Tipp auf den Planeten liest sie vor (deutsche Sprachausgabe des Telefons, ohne Internet). Pfeile oder Wischen fliegen zum Nachbarn.

### Kamera und Galerie

Beide sind für das Kind zunächst gesperrt. Die Eltern können sie im Elternbereich einzeln freigeben, dann erscheint jeweils eine weitere Kachel.

### Elternbereich

Auf dem Startbildschirm die Batterie oben rechts drei Sekunden gedrückt halten und die PIN eingeben. Dann ist die Sperre für 15 Minuten ausgesetzt, und die Eltern können einstellen:

- **Spielzeit pro Tag:** 10, 15, 20, 30, 45, 60 oder 90 Minuten. Gezählt wird jede Sekunde, in der der Bildschirm an ist. Ist die Zeit um, wird der Bildschirm schwarz und geht aus; am nächsten Tag ist sie wieder voll.
- **Lautstärkegrenze:** 40, 60, 80 oder 100 Prozent. Die Lauter-Taste wirkt nur bis dorthin.
- **Freigaben:** welche Kacheln auf dem Startbildschirm erscheinen, welche Tiere anrufbar sind und welche Musikalben im Player stehen.
- Außerdem: Bluetooth koppeln, Android-Einstellungen, PIN ändern, Sperre ganz aufheben, sofort wieder sperren.

Mehr dazu in der [Anleitung für Eltern](ANLEITUNG.md).

## Installation

### Voraussetzungen

**Telefon**

- Android 6 oder neuer. Getestet ist Tierfon bisher nur auf diesem Gerät:

  | | |
  |---|---|
  | Gerät | Motorola Moto G 3. Gen. (`osprey`, XT1541), 1 GB RAM, 8 GB Speicher |
  | System | LineageOS 14.1 (Android 7.1.2) |
  | Bildschirm | 5 Zoll, 720 × 1280, Hochformat |

  Die Oberfläche passt sich an andere Bildschirmgrößen an. Ob die Sperre auf anderen Android-Versionen genauso greift, ist nicht geprüft.
- **Kein Konto auf dem Telefon** (kein Google-Konto oder anderes). Android erlaubt den Gerätebesitz, den die Sperre braucht, nur ohne Konto. Am einfachsten ist ein frisch zurückgesetztes Telefon, bei dessen Einrichtung man kein Konto anmeldet.
- Ein Mikrofon (für die Tiere) und eine Sprachausgabe mit Deutsch (zum Vorlesen im Weltall, zum Beispiel die Google-Sprachausgabe; sie arbeitet ohne Internet).
- Freier Speicher für die Musik. MP3 mit 128 kbit/s braucht rund 1 MB pro Minute.

**PC**

- Windows mit [Git for Windows](https://git-scm.com/download/win) (Git Bash). Die Skripte sind für Git Bash geschrieben; unter Linux oder macOS müssen die Pfade in `build.sh` und den Skripten angepasst werden.
- JDK 17, zum Beispiel [Temurin](https://adoptium.net/).
- Android SDK mit `platform-tools`, `build-tools;35.0.0` und `platforms;android-35`. Android Studio ist nicht nötig; die [Kommandozeilen-Tools](https://developer.android.com/studio#command-line-tools-only) mit `sdkmanager` reichen. Gradle wird nicht gebraucht.
- Die Umgebungsvariablen `JAVA_HOME` und `ANDROID_HOME` zeigen auf JDK und SDK (ohne sie sucht `build.sh` unter `%LOCALAPPDATA%`).
- Ein USB-Kabel, das Daten überträgt (nicht nur ein Ladekabel).

### Vorgehen

1. **Telefon vorbereiten.** Wichtige Daten sichern. Telefon auf Werkseinstellungen zurücksetzen oder unter Einstellungen → Konten alle Konten entfernen. Bei der Einrichtung kein Konto anmelden und das WLAN überspringen. Datum und Uhrzeit richtig stellen, denn ohne Internet stellt sich die Uhr nicht selbst, und sie bestimmt, wann ein neuer Spieltag beginnt.
2. **USB-Debugging einschalten.** Einstellungen → Über das Telefon → siebenmal auf „Build-Nummer“ tippen. Dann unter Einstellungen → Entwickleroptionen „USB-Debugging“ einschalten.
3. **Projekt holen und bauen** (in Git Bash):

   ```bash
   git clone https://github.com/KungFuBrot/tierfon.git
   cd tierfon
   bash build.sh
   ```

   Das ergibt `build/tierfon.apk`. Beim ersten Mal legt `build.sh` einen Test-Schlüssel zum Signieren an (`~/.android/debug.keystore`).
4. **Telefon verbinden.** Per USB anschließen und am Telefon die Frage „USB-Debugging zulassen?“ bestätigen. Prüfen:

   ```bash
   adb devices
   ```

   Das Telefon muss mit `device` erscheinen (nicht `unauthorized` oder `offline`). `adb` liegt im SDK unter `platform-tools`; am besten diesen Ordner in den `PATH` aufnehmen. Bei `offline` hilft meist: am Telefon unter Entwickleroptionen die USB-Debugging-Autorisierungen widerrufen, Kabel neu stecken, Frage erneut bestätigen.
5. **Einrichten, mit einer eigenen PIN** (mindestens vier Ziffern):

   ```bash
   bash scripts/einrichten.sh 4711
   ```

   Das Skript installiert die App, setzt die Eltern-PIN, **deinstalliert alle vom Nutzer installierten Apps**, trägt Tierfon als Gerätebesitzer ein und startet es. Beim Start blendet Tierfon alle anderen Apps aus, schaltet das WLAN ab und sperrt das Telefon.
6. **Musik aufspielen** (optional), wie unter [Neue Musik aufs Telefon](#neue-musik-aufs-telefon) beschrieben.
7. **Einstellen und prüfen.** Auf dem Telefon erscheint der Startbildschirm von Tierfon. Die Batterie oben rechts drei Sekunden drücken, PIN eingeben und Spielzeit, Lautstärke, Apps, Tiere und Alben einstellen. Zum Schluss ganz unten „Wieder sperren“ tippen.

**Neue Version aufspielen:** nach `bash build.sh` einfach

```bash
adb install -t -r build/tierfon.apk
```

Das geht auch bei aktiver Sperre; PIN und Einstellungen bleiben erhalten.

### Wichtige Hinweise

- **`einrichten.sh` löscht Apps.** Alle vom Nutzer installierten Apps werden ohne Rückfrage deinstalliert, mit ihren Daten. Vorher sichern, was bleiben soll.
- **Eigene PIN wählen.** Ohne Angabe setzt `einrichten.sh` die PIN `2580`; die sollte man ändern (im Elternbereich oder mit `SET_PIN`). Die eigene PIN gehört nicht in ein öffentliches Repository.
- **Kein Konto, sonst kein Gerätebesitz.** Meldet `einrichten.sh` beim Eintragen als Gerätebesitzer einen Fehler wegen vorhandener Konten, zuerst alle Konten entfernen und das Skript noch einmal starten.
- **Neustart ist kein Ausweg.** Nach dem Aus- und Einschalten startet Tierfon von selbst und sperrt wieder; der abgesicherte Modus ist gesperrt.
- **USB-Debugging eingeschaltet lassen.** Es ist der Rückweg, falls die PIN vergessen wird. Das Kind kommt an die Einstellungen nicht heran.
- **Rückwege für Eltern:**
  1. Am Telefon: Batterie oben rechts drei Sekunden drücken, PIN eingeben. Im Elternbereich lässt sich die Sperre auch ganz aufheben.
  2. Am PC: `bash scripts/freigeben.sh` hebt die Sperre über USB auf, blendet alle Apps wieder ein und öffnet die Android-Einstellungen.
- **Sperre wieder einrichten, ohne die PIN zu ändern** (falls sie aufgehoben wurde):

  ```bash
  adb shell dpm set-device-owner de.kungfubrot.tierfon/.AdminReceiver
  adb shell am broadcast -a de.kungfubrot.tierfon.LOCK -n de.kungfubrot.tierfon/.ReleaseReceiver
  adb shell am start -n de.kungfubrot.tierfon/.HomeActivity
  ```

  Die mittlere Zeile beendet einen noch laufenden Elternmodus, sonst greift die Sperre erst nach dessen 15 Minuten.

- **Die App ist als `testOnly` gebaut.** Deshalb braucht `adb install` das `-t`. Dafür lässt sich der Gerätebesitz notfalls mit `adb shell dpm remove-active-admin de.kungfubrot.tierfon/.AdminReceiver` entfernen, ohne das Telefon zurückzusetzen.
- **Beim Ausprobieren zählt die Spielzeit mit.** Im Elternbereich (oder nach dem PC-Befehl `PARENT`) zählt sie nicht.
- **Bluetooth-Kopfhörer oder -Boxen** sind noch nicht getestet; ob die Lautstärkegrenze dort greift, ist offen.

## Neue Musik aufs Telefon

Das Telefon hat kein Internet, Musik kommt deshalb per USB-Kabel vom PC.

### Dateien vorbereiten

- **Format:** MP3, M4A (AAC) oder OGG. WAV und WMA spielt der Player nicht. CDs am besten gleich als MP3 einlesen, zum Beispiel mit dem Windows Media Player (Rip-Einstellungen → Format → MP3). 128 kbit/s reichen für Lieder und Hörspiele und brauchen rund 1 MB pro Minute.
- **Ein Ordner je Album.** Der Ordnername steht auf der Kachel. Wörter darin wählen das Bild: „schlaf“ oder „nacht“ einen Mond, „prinz“, „könig“ oder „ritter“ eine Krone, „gemüse“ oder „garten“ eine Möhre, „tier“ oder „katze“ eine Katze, sonst eine Note.
- **Dateinamen mit Nummer vorn:** „01 - Titel.mp3“, „02 - Titel.mp3“ usw. Der Player zeigt den Dateinamen ohne Endung und spielt in dieser Reihenfolge; Angaben in den Dateien selbst (ID3-Tags) liest er nicht.
- **Platz:** Wie viel frei ist, zeigt der Explorer am Speicher des Telefons (beim Moto G rund 1 GB).

### Weg 1: mit dem Explorer (ohne Zusatzprogramme)

1. Das Telefon per USB-Kabel an den PC anschließen.
2. Am Telefon in den Elternbereich gehen (Batterie oben rechts drei Sekunden drücken, PIN eingeben).
3. Vom oberen Bildschirmrand zweimal nach unten wischen. Die Meldung „Gerät wird über USB aufgeladen“ antippen und **Dateien übertragen** wählen. Das geht nur im Elternbereich; bei aktiver Sperre lässt sich die Leiste nicht öffnen.
4. Am PC im Explorer unter „Dieser PC“ das Telefon öffnen (das Moto G heißt dort „MotoG3“), dann **Interner gemeinsamer Speicher** → **Music**.
5. Den Album-Ordner hineinziehen und warten, bis das Kopieren fertig ist.
6. Am Telefon die Meldung „USB für die Dateiübertragung“ antippen und wieder **Dieses Gerät aufladen** wählen. Dann im Elternbereich ganz unten **Wieder sperren** tippen.

### Weg 2: mit adb

Wer das Android SDK ohnehin installiert hat, kopiert ohne Elternbereich, auch bei aktiver Sperre:

```powershell
adb push "Mein Album" /sdcard/Music/
```

In Git Bash verwandelt die Shell `/sdcard/...` in einen Windows-Pfad; dort `MSYS_NO_PATHCONV=1` voranstellen (`MSYS_NO_PATHCONV=1 adb push "Mein Album" /sdcard/Music/`). Umlaute und Leerzeichen in Namen sind kein Problem. Per adb kopierte Ordner zeigt der Explorer (Weg 1) unter Umständen erst nach einem Neustart des Telefons an; der Player sieht sie sofort.

### Danach

- Das neue Album steht sofort im Player und ist gleich freigegeben. Soll es noch warten, im Elternbereich unter **Musik** ausschalten.
- Ein Album nur vorübergehend verstecken: im Elternbereich ausschalten statt löschen. Ganz entfernen: den Ordner im Explorer (Weg 1) löschen.

## Steuerung vom PC

Für Eltern mit PC und zum Testen nimmt Tierfon Befehle über `adb` an, jeweils an `de.kungfubrot.tierfon/.ReleaseReceiver`. Nur die adb-Shell darf sie schicken, andere Apps nicht. Beispiel:

```bash
adb shell am broadcast -a de.kungfubrot.tierfon.STATUS -n de.kungfubrot.tierfon/.ReleaseReceiver
```

| Aktion | Wirkung |
|---|---|
| `de.kungfubrot.tierfon.STATUS` | Meldet verbrauchte Spielzeit, Spielzeit pro Tag, ob der Elternmodus läuft, freigegebene Apps und Tiere, alle Musikalben mit `+` (an) oder `-` (aus) |
| `de.kungfubrot.tierfon.SET_USED --ei minutes 0` | Setzt die heute verbrauchte Spielzeit |
| `de.kungfubrot.tierfon.SET_LIMIT --ei minutes 15` | Setzt die Spielzeit pro Tag |
| `de.kungfubrot.tierfon.SET_PIN --es pin 1234` | Setzt die Eltern-PIN |
| `de.kungfubrot.tierfon.SET_APPS --es ids call,music,weather,planet` | Gibt genau diese Kacheln frei (dazu möglich: `camera`, `gallery`) |
| `de.kungfubrot.tierfon.SET_ANIMALS --es ids horse,sheep` | Gibt genau diese Tiere frei (`rabbit`, `horse`, `cat`, `sheep`) |
| `de.kungfubrot.tierfon.SET_ALBUMS --es match wort1,wort2` | Gibt genau die Musikalben frei, deren Ordnername eines der Wörter enthält (Groß- und Kleinschreibung egal); alle anderen sind aus. Wörter statt ganzer Namen, damit Umlaute und Leerzeichen nicht durch die adb-Shell müssen |
| `de.kungfubrot.tierfon.PARENT` | Öffnet den Elternmodus wie nach richtiger PIN, zum Testen |
| `de.kungfubrot.tierfon.LOCK` | Beendet den Elternmodus sofort |
| `de.kungfubrot.tierfon.RELEASE` | Hebt die Sperre vollständig auf |
| `de.kungfubrot.tierfon.FORGET_WIFI` | Löscht alle gespeicherten WLANs und lässt das WLAN aus. Schaltet es dafür kurz ein, weil Android 7 die Liste nur bei laufendem WLAN herausgibt; meldet `removed=… left=…` |

## So funktioniert die Sperre

Tierfon wird per `adb` als „Gerätebesitzer“ (Device Owner) eingetragen. Damit kann die App:

- der einzige Startbildschirm sein,
- das Telefon in den Sperrmodus von Android versetzen: Statusleiste, Home-Taste und App-Übersicht führen nirgendwo anders hin, erlaubt ist nur Tierfon,
- alle anderen Apps mit Start-Symbol und die Google-Dienste ausblenden (rückgängig machbar, nichts wird gelöscht),
- WLAN-Einstellungen und den abgesicherten Modus sperren,
- den Bildschirm ausschalten, wenn die Spielzeit vorbei ist.

Die App selbst hat keine Internet-Berechtigung. Ein Wächter dreht die Lautstärke jede Sekunde zurück, falls sie über der Grenze steht.

## Technik

- Native Android-App in Java, ohne Bibliotheken, gebaut ohne Gradle (`build.sh`: `aapt2` → `javac` → `d8` → `zipalign` → `apksigner`). Die APK ist rund 1,7 MB groß; fast alles davon sind die Tieraufnahmen (41 Sekunden).
- Alle Bilder werden im Code gezeichnet. Die Tierlaute sind CC0-Aufnahmen von Freesound, alle übrigen Töne (Klingeln, Abnehmen) werden im Code erzeugt. Sonst enthält das Projekt keine fremden Bild- oder Tondateien.
- Die Tiere bestehen aus schattierten Ovalen und Pfaden (Farbverläufe mit Licht von oben links). Augen haben Iris, Glanzpunkte und ein Lid zum Blinzeln; die Katze hat schmale Pupillen, die beim Zuhören rund werden.
- Die Aufnahmen liegen als kurze WAV-Dateien in `app/assets/tiere/` (Mono, 22050 Hz). `scripts/tierlaute/` lädt die Originale, wandelt sie um und schneidet die einzelnen Rufe aus (Stille an den Rändern weg, Brummen unter 70 Hz weg, gleiche Lautheit).
- Fehlt eine Aufnahme, rechnet die App den Laut: ein Ton mit Tonhöhenverlauf durch drei Resonanzfilter (sie bestimmen den Vokal), dazu Zittern, Pulsieren, Rauheit und Nasenklang; Geräusche wie Schnüffeln oder Fauchen sind gefiltertes Rauschen. Für die hohe Katzenstimme werden einzelne Obertöne addiert, weil schmale Filter dort pfeifen.
- Im Weltall (`SolarActivity`, Zeichnungen in `SpaceArt`) sind die Planeten Kugeln mit Farbverlauf; Streifen, Flecken, Kontinente und Krater werden mit `Path.op` auf die Kugel zugeschnitten, damit die Ränder glatt bleiben. Für die bewegte Karte wird jeder Körper einmal in ein Bild gezeichnet und dann nur noch verschoben und skaliert. Die Rakete fliegt auf einer Bézierkurve zum sich weiterbewegenden Ziel. Gezeichnet wird nur, solange sich etwas bewegt.
- Bis zum 21.12.2026 lief im Weltall die Website „Unser Sonnensystem“ in einem WebView. Für ein kleines Kind war sie zu voll; die gezeichnete Fassung übernimmt nur Planetenbahnen und Raketenflug.
- Ein neues Tier ist eine Klasse, die von `Animal` ableitet und Aussehen, Kulisse und Stimme liefert. Weitere Notizen für Entwickler stehen in [CLAUDE.md](CLAUDE.md).
- Der erste Versuch mit Godot 4 lief am PC, stürzte auf dem Moto G aber im alten Grafiktreiber (Adreno 306) ab. Er liegt noch in der Git-Historie.

## Offene Punkte

- Bluetooth ist noch nicht getestet.
- Wie gut die Erkennung „Kind spricht“ eingestellt ist, muss ein Mensch ausprobieren. Die Tieraufnahmen sind nach Spektrogrammen ausgewählt, nicht nach Gehör; einzelne Rufe lassen sich in `scripts/tierlaute/schneiden.js` austauschen.
- Der Google-Dienst `com.google.android.gms` ließ sich nicht ausblenden. Ohne Konto und Internet hat er keine Funktion.
- Die Uhr des Telefons bestimmt, wann ein neuer Tag beginnt. Ohne Internet stellt sie sich nicht selbst nach.
- Wird die Galerie freigegeben, ist noch zu prüfen, ob sich aus ihr heraus etwas Unerwünschtes öffnen lässt (zum Beispiel „Teilen“).

## Quellen der Tierlaute

Alle Aufnahmen stammen von [Freesound](https://freesound.org) und stehen unter [CC0](https://creativecommons.org/publicdomain/zero/1.0/deed.de) (gemeinfrei, keine Namensnennung nötig). Danke an alle, die sie aufgenommen haben.

| Tier | Aufnahme | Von |
|---|---|---|
| Pferd | [Horse_Whinny.wav](https://freesound.org/people/foxen10/sounds/149024/) | foxen10 |
| Pferd | [horse's whinny](https://freesound.org/people/Kubuzz/sounds/347036/) | Kubuzz |
| Pferd | [horse neigh shortened.wav](https://freesound.org/people/shadoWisp/sounds/269571/) | shadoWisp |
| Pferd | [G38-16-Four Horse Snorts.wav](https://freesound.org/people/craigsmith/sounds/437111/) | craigsmith |
| Pferd | [Horse(snort)_3.wav](https://freesound.org/people/o_ciz/sounds/475483/) | o_ciz |
| Pferd | [Horses - Soft Nicker](https://freesound.org/people/TheKingOfGeeks360/sounds/861234/) | TheKingOfGeeks360 |
| Katze | [cat meow](https://freesound.org/people/tuberatanka/sounds/110011/) | tuberatanka |
| Katze | [Cat Meowing](https://freesound.org/people/lextrack/sounds/333916/) | lextrack |
| Katze | [cat meow short](https://freesound.org/people/skymary/sounds/412017/) | skymary |
| Katze | [Kitten Meowing.wav](https://freesound.org/people/lolamadeus/sounds/196251/) | lolamadeus |
| Katze | [Cat purr.wav](https://freesound.org/people/Trautwein/sounds/260881/) | Trautwein |
| Katze | [cat purring and meow](https://freesound.org/people/skymary/sounds/412016/) | skymary |
| Katze | [catHisses1.wav](https://freesound.org/people/Zabuhailo/sounds/146963/) | Zabuhailo |
| Schaf | [Sheep bleating](https://freesound.org/people/zachrau/sounds/362283/) | zachrau |
| Schaf | [sheep 3.mp3](https://freesound.org/people/esperar/sounds/171149/) | esperar |
| Schaf | [sheep 2.mp3](https://freesound.org/people/esperar/sounds/171151/) | esperar |
| Schaf | [sheep 1](https://freesound.org/people/esperar/sounds/171152/) | esperar |
| Schaf | [Lamb and Mother](https://freesound.org/people/swiftoid/sounds/182509/) | swiftoid |
| Hase | [Rabbit Thump on Soil](https://freesound.org/people/kessir/sounds/386007/) | kessir |
| Hase | [bunny sneeze](https://freesound.org/people/lucyve/sounds/205576/) | lucyve |
| Hase | [rabbit eating.wav](https://freesound.org/people/BeeProductive/sounds/380890/) | BeeProductive |

## Was nicht ins Repository gehört

- Die eigene Eltern-PIN, Seriennummern und IMEI des Geräts
- Eigene MP3-Dateien (Urheberrecht)
- Fotos oder Tonaufnahmen von Kindern
