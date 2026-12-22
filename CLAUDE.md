# Entwicklungsnotizen

Notizen für die Weiterarbeit an Tierfon. Was die App kann, steht im [README](README.md); wie Eltern sie bedienen, in der [Anleitung](ANLEITUNG.md).

## Stand (22.12.2026)

- Die App ist auf dem Moto G installiert, Tierfon ist dort Gerätebesitzer, die Sperre ist aktiv.
- Auf dem Gerät getestet: Tiere, Musikplayer, Zeitlimit, Lautstärkegrenze, Sperre, beide Rückwege.
- 18.12.2026: Tiere neu gezeichnet, neue Stimmen (Formant-Synthese), Füttern entfernt, Befehle `STATUS` und `FORGET_WIFI`. Auf dem Telefon waren keine WLANs gespeichert, das WLAN ist aus.
- 18.12.2026, später: Frosch, Igel und Dinos ersetzt durch Hase, Pferd, Katze, Schaf (nach den Kuscheltieren des Kindes, als eigene Comicfiguren). Es sollen genau vier Tiere sein. Die Startkachel zeigt einen Telefonhörer mit Pfote statt eines Tieres.
- 18.12.2026, abends: Wetter-App (ausgedachtes Wetter) und Sonnensystem (Website aus dem Repository `SolarSystem`, offline im WebView) als weitere Kacheln. Tiere springen jetzt mit dem ganzen Körper, Schafbeine mit Hufen, Hasenohren neu. Statt Fantasiesprache machen die Tiere nachgebaute echte Laute. Alles auf dem Telefon getestet.
- 18.12.2026, danach auf Wunsch vereinfacht: Wetter nur noch Vorhersage und kleines Regenradar (keine Landschaft, keine Geräusche); Sonnensystem in einer Kinderansicht (nur Sonne, Planeten, Mond; keine Zeitsteuerung, keine anderen Ansichten; große Infokarte). Die Katze klang nicht nach Katze und hat jetzt eine eigene Klangerzeugung (`Synth.sing`).
- 18.12.2026, spät: Die gerechneten Tierlaute (besonders das Pferd) gefielen nicht. Jetzt spielen die Tiere CC0-Aufnahmen von Freesound ab (`app/assets/tiere/`, `Recordings.java`, Werkzeuge in `scripts/tierlaute/`). Der Grundsatz „keine fremden Tondateien“ gilt für Tierlaute damit nicht mehr; es dürfen aber nur CC0-Aufnahmen sein (öffentliches Repository). Musik: drei Hörspielalben als MP3 auf dem Telefon (je ein Unterordner in `Music`); der Player zeigt Alben als Kacheln mit Symbol, hat einen Fortschrittsbalken zum Springen und ◀◀/▶▶ für 15 Sekunden.
- 21.12.2026: Spielzeit pro Tag, Kacheln und Tiere im Elternbereich einstellbar (`Usage.limitMinutes`, `Kiosk.appAllowed`, `Kiosk.animalAllowed`; gespeichert wird, was aus ist). Eingestellt: 15 Minuten, nur Pferd und Schaf. Beim Aufspielen fiel auf: Tierfon war nicht mehr Gerätebesitzer, die Sperre war vollständig aufgehoben (wann und wodurch, ist unklar). Nach Rückfrage wieder eingerichtet: `dpm set-device-owner`, `LOCK`, Tierfon starten. Das ganze `einrichten.sh` war unnötig, weil es die PIN neu setzt und keine fremden Apps installiert waren.
- 21.12.2026, später: Musik hält an, sobald der Musikbereich nicht mehr zu sehen ist (Zurück, Home, Bildschirm aus; `MusicActivity.onStop` → `Player.pause`, die Stelle bleibt). Musikalben im Elternbereich einzeln abschaltbar (`Kiosk.albumAllowed`, gemerkt am Ordnernamen in `albumsOff`; PC-Befehl `SET_ALBUMS --es match wort1,wort2`). Eingestellt: zwei der drei Alben an. Das Weltall ist keine Website mehr, sondern gezeichnet (`SolarActivity`, `SpaceArt`): Planetenbahnen (Start), Liste, große Ansicht mit Vorlesen auf Tipp (auf Wunsch nicht automatisch nach der Landung), dazwischen der Raketenflug. Die Website-Fassung (WebView, `app/assets/sonnensystem`, `scripts/sonnensystem*.sh/js`, alte Fotos) liegt nur lokal in `git stash` („Sonnensystem als Website im WebView …“), sie war nie committet.
- 22.12.2026: Animals, scenery and tiles redrawn in a comic style (outlines, cel shading, bigger eyes); animals wave, can be stroked and squash on landing; comic UI sounds (`Sfx.java`), new ring tone; recordings denoised and levelled for the phone speaker (`klang.js`). The user requires it to **stay smooth on the phone**, see "Frame rate" below. Sounds and look approved by the user on 22.12.2026.
- Offen: Bluetooth, Tageswechsel um Mitternacht.

## Werkzeuge auf dem Entwicklungsrechner (Windows)

| Was | Wo |
|---|---|
| JDK 17 (Temurin, ZIP) | `%LOCALAPPDATA%\Programs\Temurin17\jdk-17.0.21+9` (`JAVA_HOME`) |
| Android SDK | `%LOCALAPPDATA%\Android\Sdk` (`ANDROID_HOME`), mit platform-tools, build-tools 35.0.0, platforms/android-35 |
| Signaturschlüssel | `%USERPROFILE%\.android\debug.keystore`, wird von `build.sh` bei Bedarf erzeugt |

`adb` und `fastboot` liegen in `platform-tools` und stehen nicht im `PATH`. Gradle, Python und ffmpeg sind nicht installiert.

## Bauen und aufspielen

```bash
bash build.sh
```

```bash
adb install -t -r build/tierfon.apk
```

`build.sh` baut ohne Gradle: `aapt2` → `javac` → `d8` → `aapt add` (Code und `app/assets`) → `zipalign` → `apksigner`. Das `-t` beim Installieren ist nötig, weil die App `testOnly` ist. `testOnly` erlaubt es, den Gerätebesitz notfalls mit `dpm remove-active-admin` zu entfernen.

## Aufbau des Codes

| Datei | Aufgabe |
|---|---|
| `Kiosk.java` | Sperre, Elternmodus, PIN, Freigaben, Lautstärkegrenze |
| `Usage.java`, `UsageService.java` | Spielzeit zählen, Batterie-Fenster über fremden Apps, schwarzen Bildschirm auslösen |
| `BaseActivity.java` | Vollbild, Sperre, Batteriesymbol und Lauter-Taste für alle Bildschirme |
| `HomeActivity.java`, `TileView.java` | Startbildschirm: Kacheln im Raster aus einer Liste, `TileView` zeichnet alle Kachelbilder |
| `Animal.java` | Verhalten aller Tiere (Zuhören, Antworten, Freuen, Erschrecken, Hüpfen, Blick) und Zeichenhilfen (`ball`, `glow`, `eye`, `lashes`, `mouthShape`, Himmel, Wolken). `merged` draws a group of shapes with one common outline, `sprite` caches a body part as a bitmap |
| `Rabbit`, `Horse`, `Cat`, `Sheep` | Je ein Tier: `draw`, `drawScenery` (static, drawn once into a bitmap), `drawLife` (moving parts), `makeSound`, `id`, `mouthY`, bei Bedarf `drawIcon` |
| `CallActivity.java` | Anruf: Klingeln mit Tierbild, Laute im Hintergrund berechnen, Mikrofon, Herzen und Noten |
| `Recordings.java` | Lädt die Tieraufnahmen aus `assets/tiere/<id>/` (`antwort-N.wav`, `freude.wav`, `schreck.wav`) |
| `Sfx.java` | Comic UI sounds (tap, boing, landing, pick up, hang up, sparkle), computed once and kept loaded |
| `Backdrop.java` | Sky and meadow behind the home screen and the animal choice |
| `Synth.java` | Alle gerechneten Töne: Bausteine für Tierlaute (Ersatz, wenn eine Aufnahme fehlt), Klingelton, Abnehmen |
| `WeatherActivity.java` | Wetter: ausgedachte Vorhersage (`forecast`), Tageskarte, Regenradar (Zellen aus Kreisflecken, die über eine gezeichnete Karte ziehen), Tagesleiste; `icon` zeichnet auch das Kachelbild |
| `SolarActivity.java` | Weltall: Ansichten `MAP` (Bahnen), `LIST`, `DETAIL` und der Flug (`Flight`: `OUT` herauszoomen, `IGNITE`, `FLY` auf einer Bézierkurve zum bewegten Ziel, `IN` hineinzoomen). `pose` sagt, wo die Rakete an einem Körper steht (fester Boden: drauf; Gasplanet: darüber; Sonne: daneben; Uranus: links neben dem Ring). `Speech` liest mit Android-`TextToSpeech` vor (Pico, wenn die Standardstimme kein Deutsch kann). Neu gezeichnet wird nur, solange sich etwas bewegt (`moving`) |
| `SpaceArt.java` | Zeichnet Sonne, Planeten, Mond und Rakete. `sprite` legt jeden Körper einmal als Bild ab (mit Mipmaps, damit er beim Zoomen klein sauber aussieht); Oberflächen werden mit `Path.op` auf die Kugel zugeschnitten, weil `clipPath` keine glatten Kanten hat |
| `Player.java`, `MusicService.java`, `MusicActivity.java` | Musik: `Player.find` macht aus jedem Ordner unter `Music` ein `Album`, `Player.scan` behält davon die freigegebenen (und stoppt, wenn das laufende Album aus ist); gespielt wird innerhalb des Albums; `Player.symbol` rät das Kachelsymbol aus allgemeinen Wörtern im Ordnernamen (keine Albumtitel im Code, das Repository ist öffentlich). `MusicActivity` zeigt Kacheln (`GridView`) oder Titel (`ListView`); `Progress` ist der Balken zum Springen |
| `ReleaseReceiver.java` | Befehle vom PC (`SET_USED`, `SET_LIMIT`, `SET_APPS`, `SET_ANIMALS`, `SET_ALBUMS`, `SET_PIN`, `PARENT`, `LOCK`, `RELEASE`, `STATUS`, `FORGET_WIFI`) |

Ein neues Tier braucht: eine Klasse, die von `Animal` ableitet, einen Eintrag in `Animal.create`, in `AnimalsActivity` und in `TileView.drawIcon` (die Kachel zeichnet das Tier selbst, verkleinert über `drawIcon`). Beim Zeichnen nach dem Schatten (`shadow`) `jump(c, feet)` aufrufen, damit das ganze Tier abhebt.

Eine neue Kachel auf dem Startbildschirm: einen Eintrag in der Liste in `HomeActivity`, ein Bild in `TileView` und die Activity im Manifest.

### Frame rate

The Moto G has 16.7 ms per frame. Drawing outlines and gradients live took 26 ms (median) and stuttered. So everything that keeps its shape goes through `sprite` (drawn once by `cacheParts`, then only moved, rotated, stretched) and the static scenery into one bitmap; only eyes, mouth and small moving things are drawn live. Baseline on 22.12.2026: median 10–11 ms, 95th percentile 13 ms, under 1 % janky frames. Measure after every drawing change, during a call:

```bash
adb shell dumpsys gfxinfo de.kungfubrot.tierfon reset
```

```bash
adb shell dumpsys gfxinfo de.kungfubrot.tierfon | grep -E "Janky|percentile"
```

The bounds passed to `sprite` must include the outline, otherwise the part is cut off.

### Tierlaute

Zuerst gelten Aufnahmen: `Animal.prepare(assets)` lädt `assets/tiere/<id>/antwort-*.wav` als Antworten, `freude.wav` fürs Antippen und `schreck.wav` fürs Erschrecken. Fehlende Antworten füllt es mit gerechneten Lauten in der Reihenfolge von `synthFill()` auf (der Hase schnüffelt und grunzt gerechnet). Im Log steht je Anruf z. B. „horse: 8 Antworten aufgenommen, Freude, Schreck“.

Aufnahmen austauschen oder neu schneiden:

```bash
bash scripts/tierlaute/laden.sh /tmp/tierlaute
```

Dann in PowerShell `scripts/tierlaute/zu-wav.ps1` (Mono, 22050 Hz, mit dem in Windows eingebauten Media Foundation) und zum Schluss:

```bash
node scripts/tierlaute/schneiden.js <Ordner mit den WAVs>
```

`schneiden.js` runs every clip through `klang.js`: noise reduction, added overtones for low sounds (the horse's nicker was 17 dB too quiet on the phone speaker), equal loudness measured above 400 Hz. The clips in `app/assets/tiere` are already processed; do not run `klang.js` on them again.

In `schneiden.js` steht für jeden Clip, aus welcher Aufnahme und welchem Zeitabschnitt er stammt. Nur CC0-Aufnahmen verwenden (das Repository ist öffentlich) und neue Quellen im README eintragen. Ohne Hören hilft ein Spektrogramm bei der Auswahl: Wiehern und Blöken zeigen zitternde Obertöne, Schnauben und Fauchen breites Rauschen, Hufe und Hantieren senkrechte Striche.

Gerechnete Laute: Jedes Tier liefert mit `makeSound(r, i)` einen Laut: `i` 0 bis 7 sind die Antworten, `Animal.HAPPY` der Laut beim Antippen, `Animal.STARTLE` der beim Erschrecken. Die Klassen leiten das an eine statische Methode `sound(r, i)` weiter, damit die Laute am PC prüfbar sind.

Bausteine in `Synth`:

- `Call` ist ein stimmhafter Laut: Tonhöhe `f0` als `Curve` (Stützpunkte über der Zeit), drei Resonanzen `f1` bis `f3` (bestimmen den Vokal), Zittern (`wobble`), Pulsieren (`pulse`, zum Beispiel beim Schnurren), zweiter Ton (`second`, das Quietschen im Wiehern), Rauheit, Nasenklang, Helligkeit. `render` macht daraus den Klang (Sägezahn durch drei schmale Bandfilter).
- `sing` ist die Alternative für hohe Stimmen (Katze): Summe der Obertöne, deren Stärke drei breite Resonanzen bestimmen, dazu `mouth` (Mund zu = Summen). Mit `render` pfiff die Katze, weil bei 600 Hz Grundton die Obertöne die schmalen Filter verfehlen. `sing` braucht mehr Rechenzeit (Katze auf dem Telefon rund 0,8 s statt 0,3 s).
- `noise` (gefiltertes Rauschen, auch flatternd: Schnüffeln, Schnauben, Fauchen), `thud` (tiefer Schlag: Klopfen), `crackle` (Knacken: Knabbern).
- `join`, `add`, `silence` setzen Laute zusammen, `finish` bringt alle auf dieselbe Lautheit. Jeder `Clip` merkt sich seinen Lautstärkeverlauf, danach bewegt `Animal` den Mund.

Laute lassen sich am PC prüfen, ohne Telefon: alle Quellen mit `android.jar` und `-encoding UTF-8` kompilieren und eine kleine `main` aufrufen, die `Rabbit.sound(new Random(1), i)` in eine WAV-Datei schreibt. Die Animal-Klassen dürfen dafür nicht instanziiert werden (die Stubs in `android.jar` werfen), statische Methoden gehen.

## Stolperfallen

- **Godot 4 läuft auf dem Moto G nicht.** Der Treiber des Adreno 306 stürzt beim Laden der Shader ab (`libsc-a3xx.so`, `__link_shaders`). Deshalb ist die App nativ.
- **Sperre wieder einrichten, ohne die PIN zu ändern.** `adb shell dpm set-device-owner de.kungfubrot.tierfon/.AdminReceiver`, dann `LOCK` schicken und Tierfon starten (`am start -n de.kungfubrot.tierfon/.HomeActivity`); beim Start blendet die App die übrigen Apps wieder aus. Prüfen: `dumpsys device_policy | grep "Device Owner"` und `mLockTaskModeState=LOCKED`.
- **Gerätebesitzer geht nur ohne Konto.** `dpm set-device-owner` schlägt fehl, solange ein Konto auf dem Telefon eingerichtet ist.
- **Elternmodus hält die Sperre 15 Minuten auf.** Wenn die Sperre beim Testen nicht greift, hilft die Aktion `LOCK`.
- **Kein `DISALLOW_INSTALL_APPS` setzen.** Diese Einschränkung blockiert auch `adb install`, also jedes Update.
- **Ausgeblendeter Play Store.** Er erzeugt Fehlermeldungen, wenn die Google-Dienste noch laufen. Deshalb blendet `Kiosk.ALSO_HIDE` sie mit aus. `com.google.android.gms` lässt sich nicht ausblenden.
- **Spielzeit beim Testen.** Jede Sekunde mit eingeschaltetem Bildschirm zählt, auch die der Tests (außer im Elternmodus). Den Elternbereich vom PC aus testen, ohne die PIN einzugeben: `PARENT` schicken, dann die Ecke oben rechts drei Sekunden drücken (`adb shell input swipe 650 60 650 60 3600`), danach `LOCK`. Vorher mit `STATUS` den Stand ablesen und danach mit `SET_USED` wieder setzen, damit das Kind weder Zeit verliert noch geschenkt bekommt. Bei wenig Restzeit vorher `SET_USED --ei minutes 0`, sonst erscheint mitten im Test der schwarze Bildschirm.
- **adb zeigt „offline“.** Am Telefon unter Entwickleroptionen die USB-Debugging-Autorisierungen widerrufen, Debugging aus- und einschalten, Kabel neu stecken, Abfrage bestätigen.
- **`uiautomator dump` ist wackelig.** Er liefert manchmal „null root node“; einfach wiederholen. Eigene Views (Kacheln) haben keinen Text, dort helfen nur Koordinaten und Bildschirmfotos.
- **Gespeicherte WLANs sieht Android 7 nur bei laufendem WLAN.** Bei ausgeschaltetem WLAN liefert `getConfiguredNetworks` eine leere Liste. `FORGET_WIFI` schaltet es deshalb kurz ein. `adb root` ist auf dem Telefon abgeschaltet (Entwickleroptionen, „Root-Zugriff“).
- **`Shader.setLocalMatrix` vor `Paint.setShader`.** Die Farbverläufe werden einmal pro Farbe angelegt und über eine Matrix verschoben; die Matrix muss gesetzt sein, bevor der Shader an den Pinsel geht.
- **Auf dem Telefon gibt es kein `awk`.** Ausgaben von `adb shell` auf dem PC auswerten.
- **Git Bash und Sonderzeichen.** Mehrzeilige Änderungen mit Backticks oder Anführungszeichen als Node-Skript in eine Datei schreiben, nicht als Heredoc übergeben.
- **`aapt2 link -A` unter Windows.** Es speichert Asset-Pfade mit `\` (`assets/tiere\horse\…`), `AssetManager` findet die Dateien dann nicht (früher meldete der WebView `ERR_FILE_NOT_FOUND`). Deshalb fügt `build.sh` die Assets mit `aapt add` aus `app/` heraus hinzu. Prüfen mit `jar tf build/tierfon.apk`.
- **`java.util.Random` mit aufeinanderfolgenden Startwerten.** Die ersten Zahlen sind dann fast gleich (die Vorhersage hatte an fast allen Tagen dieselbe Temperatur). Startwert vorher mischen, siehe `WeatherActivity.forecast`.
- **Deckkraft des Pinsels wirkt auch auf Farbverläufe.** Wer nach halbdurchsichtigen Sternen mit demselben `Paint` einen Verlauf zeichnet, bekommt eine trübe Sonne. `SpaceArt.shade` setzt deshalb vorher volle Deckkraft.
- **Activities lassen sich nicht per `am start` öffnen.** Sie sind nicht exportiert („Permission Denial“). Zum Testen über den Startbildschirm tippen; für Wetterbilder vorübergehend die Vorhersage im Code überschreiben.
- **Musik aufs Telefon.** Der Player nimmt nur MP3, M4A und OGG, und auf dem Telefon ist nur rund 1 GB frei. CD-Rips (WAV) vorher umwandeln. Ohne zusätzliche Programme geht das mit dem in Windows eingebauten MP3-Encoder über WinRT (`Windows.Media.Transcoding.MediaTranscoder` mit `MediaEncodingProfile.CreateMp3`) aus PowerShell 5.1. Pfade mit Umlauten überträgt `adb push` korrekt.
- **Git Bash verwandelt `/sdcard/...` in einen Windows-Pfad.** `adb shell ls /sdcard/Music/` oder `adb push x /sdcard/Music/` landen dann bei `C:/Program Files/Git/sdcard/...`. `export MSYS_NO_PATHCONV=1` davor.
- **Musik per Explorer (MTP).** Geht nur im Elternmodus, weil nur dann die Benachrichtigungsleiste aufgeht („Gerät wird über USB aufgeladen“ → „Dateien übertragen“). Getestet am 21.12.2026: Explorer zeigt „MotoG3 → Interner gemeinsamer Speicher → Music“, ein hineinkopierter Ordner ist sofort ein freigegebenes Album. Per `adb push` kopierte Ordner zeigt MTP erst nach einem Medienscan; nach `rm` per adb hilft `am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Music/<Ordner>`, damit kein Geisterordner im Explorer bleibt.
- **PIN-Entsperren simulieren.** `PARENT` beendet eine laufende Sperre (Lock Task) nicht, erst die PIN-Eingabe ruft `stopLockTask`. Zum Testen ohne PIN: `adb shell am task lock stop`, am Ende `LOCK` und Tierfon starten. Nach einem Neustart sperrt Tierfon von selbst (getestet am 21.12.2026: LOCKED, WLAN aus); kommt aber direkt nach dem Start `PARENT`, bleibt die Sperre aus, bis `LOCK` kommt. Der Neustart selbst kostet rund 40 Sekunden Spielzeit (Bildschirm an).
- **Bildschirmfotos vom Musikplayer** nie mit den echten Alben (Titel der Hörspiele des Kindes). Für `shots/music*.png` wurden Beispielordner mit einer selbst erzeugten Melodie aufgespielt, die echten Alben mit `SET_ALBUMS` kurz ausgeblendet und danach alles gelöscht und zurückgestellt. Vor dem Löschen die Beispielordner einmal freigeben, sonst bleiben ihre Namen in `albumsOff` stehen.
- **Bildschirm geht beim Testen aus.** Nach einer Minute ohne Berührung; Fotos sind dann schwarz, und Tipps verpuffen. Vorher `adb shell input keyevent KEYCODE_WAKEUP` und nach oben wischen, nach einer Installation erneut (`dumpsys power | grep mWakefulness` muss `Awake` zeigen).

- **Too many AudioTracks are silent.** Android hands out a limited number; further ones fail without an exception ("no more track names available" in logcat), so the sheep's tap sound was mute. `Synth.Clip` therefore loads a track only when played and keeps at most eight. To check which clip plays, compare `fCount` in `dumpsys media.audio_flinger` with the number of samples in the WAV.
- **Unit-size paths get blurry.** Android rasterises a `Path` at its own size and then scales it; a heart of size 1 with `c.scale(21, 21)` was a smudge. Build paths at real size.

## Testen auf dem Gerät

Bildschirmfoto:

```bash
adb exec-out screencap -p > foto.png
```

Welcher Bildschirm ist vorn, und ist die Sperre aktiv:

```bash
adb shell "dumpsys window | grep mCurrentFocus; dumpsys activity activities | grep mLockTaskModeState"
```

Wie viel Spielzeit ist heute verbraucht (vor und nach Tests, um sie danach zurückzustellen):

```bash
adb shell am broadcast -a de.kungfubrot.tierfon.STATUS -n de.kungfubrot.tierfon/.ReleaseReceiver
```

Wie lange die Stimme eines Tieres zum Berechnen braucht:

```bash
adb logcat -d | grep "Stimme fertig"
```

Ob im Weltall vorgelesen wird:

```bash
adb logcat -d | grep TTS
```

Im Weltall bewegen sich die Planeten; zum Antippen auf der Karte ist nur die Sonne in der Mitte fest (360, 602 auf dem Moto G). Für feste Ziele über die Liste gehen (Knopf unten Mitte, dann die Zeile).

Läuft gerade Ton (Tiere, Vorlesen, Musik). MP3 spielt das Telefon über einen eigenen Ausgabekanal (OFFLOAD); deshalb alle Zeilen ansehen, nicht nur die erste:

```bash
adb shell dumpsys media.audio_flinger | grep "are active"
```

## Was nicht ins Repository gehört

- Die echte Eltern-PIN, Seriennummer und IMEI des Telefons
- Eigene Musik (Urheberrecht) und Namen der Alben oder Titel, die das Kind hört
- Fotos oder Tonaufnahmen des Kindes
- Tierlaute, die nicht unter CC0 stehen

## Ideen für später

- Bluetooth-Box koppeln und prüfen, ob die Lautstärkegrenze dort wirkt
- Eigenes Kamerabild in der Ecke des Anrufs („wie FaceTime“)
