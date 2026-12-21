# Tierfon 🧸📞

Tierfon macht aus einem alten Android-Smartphone ein Spieltelefon für kleine Kinder: Tiere anrufen, Musik und Hörspiele hören, mit dem Wetter spielen, das Weltall erkunden. Ohne Internet, ohne Werbung, ohne echte Anrufe. Die Eltern bestimmen Spielzeit, Lautstärke und was das Kind sieht.

| Startbildschirm | Tier anrufen | Wetter | Weltall |
|---|---|---|---|
| ![Startbildschirm](shots/home.png) | ![Pferd am Telefon](shots/horse.png) | ![Wetter](shots/weather.png) | ![Planetenbahnen](shots/solar.png) |

Die Bedienung am Telefon erklärt die [Anleitung für Eltern](ANLEITUNG.md).

## Warum?

Alte Smartphones sind für aktuelle Apps zu langsam und bekommen keine Updates mehr, Bildschirm, Lautsprecher und Mikrofon funktionieren aber noch. Statt in der Schublade zu liegen, wird so ein Gerät hier zum eigenen Telefon für ein Kind:

- **Nichts lesen müssen:** große Kacheln mit gezeichneten Bildern.
- **Nichts verlässt das Telefon:** kein Internet, kein Konto. Das Mikrofon misst nur, wie laut es ist.
- **Eltern behalten die Kontrolle:** Spielzeit pro Tag, Lautstärkegrenze und Freigaben hinter einer PIN.
- **Kein Ausweg für das Kind:** Es kommt nicht aus Tierfon heraus, auch nicht durch einen Neustart.

Entstanden für ein eigenes Kind auf einem Moto G (3. Generation, 2015); die vier Tiere sind seinen Kuscheltieren nachempfunden.

## Die Apps

### Tiere anrufen

| Tierauswahl | Es klingelt | Hase | Katze | Schaf |
|---|---|---|---|---|
| ![Tierauswahl](shots/animals.png) | ![Es klingelt](shots/ring.png) | ![Hase](shots/rabbit.png) | ![Katze](shots/cat.png) | ![Schaf](shots/sheep.png) |

Hase, Pferd, Katze oder Schaf anrufen. Spricht das Kind, hört das Tier zu und antwortet dann mit echten Tierlauten (Aufnahmen unter CC0, [Quellen](#quellen-der-tierlaute)). Antippen bringt es zum Lachen, laut rufen lässt es erschrecken.

### Musik

| Alben | Ein Album spielt |
|---|---|
| ![Alben als Kacheln](shots/music.png) | ![Titel eines Albums](shots/music-album.png) |

Spielt MP3, M4A und OGG aus dem Ordner `Music`, jeder Unterordner ist ein Album mit eigener Kachel (die Alben im Bild sind Beispiele). Große Tasten, ein Balken zum Springen im Titel. Die Musik hält an, sobald der Player nicht mehr zu sehen ist; Start spielt an derselben Stelle weiter.

### Wetter

Ein ausgedachtes Wetter für fünf Tage, passend zur Jahreszeit, mit kleinem Regenradar über einer Fantasie-Landkarte.

### Weltall

| Planetenbahnen | Liste | Planet angeflogen |
|---|---|---|
| ![Planetenbahnen](shots/solar.png) | ![Liste der Planeten](shots/solar-list.png) | ![Jupiter mit Rakete](shots/planet.png) |

Sonne und acht Planeten auf ihren Bahnen oder als Liste. Tippt das Kind einen Planeten an, fliegt eine Rakete hin und landet. Dann zeigt das Telefon den Planeten groß und liest auf Tipp zwei kurze Sätze vor.

### Elternbereich

Batterie oben rechts drei Sekunden drücken, PIN eingeben. Dort lassen sich einstellen:

- Spielzeit pro Tag (10 bis 90 Minuten); danach wird der Bildschirm schwarz
- Lautstärkegrenze (40 bis 100 %)
- welche Kacheln, Tiere und Musikalben das Kind sieht; Kamera und Galerie sind anfangs gesperrt

## Installation

### Voraussetzungen

- **Telefon:** Android 6 oder neuer, **ohne Konto** (am besten frisch zurückgesetzt), USB-Debugging eingeschaltet. Getestet nur auf einem Moto G 3. Gen. mit LineageOS 14.1 (Android 7.1).
- **PC:** Windows mit Git Bash, JDK 17 und Android SDK (`platform-tools`, `build-tools;35.0.0`, `platforms;android-35`; Android Studio und Gradle sind nicht nötig). `JAVA_HOME` und `ANDROID_HOME` zeigen darauf.

### Vorgehen

1. **Telefon vorbereiten:** Daten sichern, auf Werkseinstellungen zurücksetzen, bei der Einrichtung kein Konto anmelden und das WLAN überspringen. Datum und Uhrzeit stellen; ohne Internet stellt sich die Uhr nicht selbst.
2. **USB-Debugging:** Einstellungen → Über das Telefon → siebenmal auf „Build-Nummer“, dann in den Entwickleroptionen „USB-Debugging“ einschalten.
3. **Bauen:**

   ```bash
   git clone https://github.com/KungFuBrot/tierfon.git
   cd tierfon
   bash build.sh
   ```

4. **Verbinden:** Telefon per USB anschließen, die Frage am Telefon bestätigen. `adb devices` muss das Gerät als `device` zeigen.
5. **Einrichten** mit eigener PIN:

   ```bash
   bash scripts/einrichten.sh 4711
   ```

   Installiert die App, setzt die PIN, **deinstalliert alle vom Nutzer installierten Apps**, trägt Tierfon als Gerätebesitzer ein und sperrt das Telefon.
6. **Einstellen:** Im Elternbereich Spielzeit, Lautstärke und Freigaben wählen, dann „Wieder sperren“.

Neue Version aufspielen (PIN und Einstellungen bleiben):

```bash
bash build.sh && adb install -t -r build/tierfon.apk
```

### Wichtig

- **Ohne Konto auf dem Telefon** lehnt Android den Gerätebesitz ab, den die Sperre braucht.
- **Eigene PIN wählen.** Ohne Angabe setzt `einrichten.sh` die PIN `2580`.
- **USB-Debugging anlassen:** Es ist der Rückweg, falls die PIN vergessen wird. `bash scripts/freigeben.sh` hebt die Sperre dann über USB auf.

## Neue Musik aufs Telefon

Ein Ordner je Album, darin MP3-Dateien mit Nummer vorn („01 - Titel.mp3“). Der Ordnername steht auf der Kachel; Wörter wie „schlaf“, „ritter“, „garten“ oder „tier“ wählen das Bild. WAV (etwa direkt von CD) spielt der Player nicht.

**Mit dem Explorer:**

1. Telefon per USB anschließen und am Telefon den Elternbereich öffnen.
2. Die Leiste von oben herunterziehen, „Gerät wird über USB aufgeladen“ antippen, **Dateien übertragen** wählen (geht nur im Elternbereich).
3. Am PC unter „Dieser PC“ das Telefon öffnen (Moto G: „MotoG3“) → Interner gemeinsamer Speicher → **Music**, den Album-Ordner hineinziehen.
4. Am Telefon wieder „Dieses Gerät aufladen“ wählen und „Wieder sperren“ tippen.

**Mit adb** (auch bei aktiver Sperre; in Git Bash `MSYS_NO_PATHCONV=1` voranstellen):

```bash
adb push "Mein Album" /sdcard/Music/
```

Ein neues Album ist sofort freigegeben; im Elternbereich unter „Musik“ lässt es sich ausschalten.

## Technik

Native Android-App in Java, ohne Bibliotheken und ohne Gradle gebaut. Alle Bilder werden im Code gezeichnet. Die Sperre nutzt die Gerätebesitzer-Rechte von Android: Tierfon ist der einzige Startbildschirm, alle anderen Apps sind ausgeblendet, WLAN und abgesicherter Modus gesperrt. Ein Godot-Versuch scheiterte am Grafiktreiber des Moto G. Notizen für die Weiterentwicklung stehen in [CLAUDE.md](CLAUDE.md).

<details>
<summary>Befehle vom PC (für Tests und Wartung)</summary>

Jeweils `adb shell am broadcast -a <Aktion> -n de.kungfubrot.tierfon/.ReleaseReceiver`. Nur die adb-Shell darf sie schicken.

| Aktion | Wirkung |
|---|---|
| `de.kungfubrot.tierfon.STATUS` | Spielzeit, Freigaben, Alben |
| `de.kungfubrot.tierfon.SET_USED --ei minutes 0` | Heute verbrauchte Spielzeit setzen |
| `de.kungfubrot.tierfon.SET_LIMIT --ei minutes 15` | Spielzeit pro Tag |
| `de.kungfubrot.tierfon.SET_PIN --es pin 1234` | Eltern-PIN |
| `de.kungfubrot.tierfon.SET_APPS --es ids call,music,weather,planet` | Kacheln freigeben (auch `camera`, `gallery`) |
| `de.kungfubrot.tierfon.SET_ANIMALS --es ids horse,sheep` | Tiere freigeben (`rabbit`, `horse`, `cat`, `sheep`) |
| `de.kungfubrot.tierfon.SET_ALBUMS --es match wort1,wort2` | Alben freigeben, deren Ordnername eines der Wörter enthält |
| `de.kungfubrot.tierfon.PARENT` / `LOCK` | Elternmodus an / sofort beenden |
| `de.kungfubrot.tierfon.RELEASE` | Sperre ganz aufheben |
| `de.kungfubrot.tierfon.FORGET_WIFI` | Gespeicherte WLANs löschen |

</details>

## Offene Punkte

- Bluetooth ist noch nicht getestet.
- Wie empfindlich die Erkennung „Kind spricht“ sein sollte, muss sich im Alltag zeigen.
- Wird die Galerie freigegeben, ist noch zu prüfen, ob sich daraus etwas Unerwünschtes öffnen lässt (zum Beispiel „Teilen“).

## Quellen der Tierlaute

Alle Aufnahmen stammen von [Freesound](https://freesound.org) und stehen unter [CC0](https://creativecommons.org/publicdomain/zero/1.0/deed.de). Danke an alle, die sie aufgenommen haben.

<details>
<summary>Liste der 21 Aufnahmen</summary>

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

</details>
