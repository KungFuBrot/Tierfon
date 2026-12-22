# Tierfon 🧸📞

Tierfon turns an old Android smartphone into a toy phone for small children: call animals, listen to music and audio plays, play with the weather, explore space. No internet, no ads, no real calls. Parents decide on play time, volume and what the child sees. The app's user interface is in German.

| Home screen | Call an animal | Weather | Space |
|---|---|---|---|
| ![Home screen](shots/home.png) | ![Horse on the phone](shots/horse.png) | ![Weather](shots/weather.png) | ![Planet orbits](shots/solar.png) |

Using the phone is explained in the [guide for parents](ANLEITUNG.md) (German).

## Why?

Old smartphones are too slow for current apps and get no more updates, but screen, speaker and microphone still work. Instead of lying in a drawer, such a device becomes a child's own phone here:

- **No reading needed:** large tiles with drawn pictures.
- **Nothing leaves the phone:** no internet, no account. The microphone only measures how loud it is.
- **Parents stay in control:** daily play time, volume limit and permissions behind a PIN.
- **No way out for the child:** it cannot leave Tierfon, not even by restarting.

Made for my own child on a Moto G (3rd generation, 2015); the four animals are modelled on their stuffed toys.

## The apps

### Call animals

| Animal choice | Ringing | Rabbit | Cat | Sheep |
|---|---|---|---|---|
| ![Animal choice](shots/animals.png) | ![Ringing](shots/ring.png) | ![Rabbit](shots/rabbit.png) | ![Cat](shots/cat.png) | ![Sheep](shots/sheep.png) |

Call a rabbit, horse, cat or sheep. When the child speaks, the animal listens and then answers with real animal sounds (CC0 recordings, [sources](#animal-sound-sources)). Tapping makes it laugh and hop, stroking it raises hearts, shouting startles it.

### Music

| Albums | An album playing |
|---|---|
| ![Albums as tiles](shots/music.png) | ![Tracks of an album](shots/music-album.png) |

Plays MP3, M4A and OGG from the `Music` folder; each subfolder is an album with its own tile (the albums in the pictures are examples). Large buttons and a bar for jumping within a track. The music stops as soon as the player is no longer visible; start resumes at the same place.

### Weather

Made-up weather for five days, matching the season, with a small rain radar over a fantasy map.

### Space

| Planet orbits | List | Visiting a planet |
|---|---|---|
| ![Planet orbits](shots/solar.png) | ![List of planets](shots/solar-list.png) | ![Jupiter with rocket](shots/planet.png) |

The Sun and eight planets on their orbits or as a list. When the child taps a planet, a rocket flies there and lands. Then the phone shows the planet large and reads two short sentences aloud on tap.

### Parents' area

Hold the battery at the top right for three seconds and enter the PIN. There you can set:

- daily play time (10 to 90 minutes); after that the screen turns black
- volume limit (40 to 100 %)
- which tiles, animals and music albums the child sees; camera and gallery are locked at first

## Installation

### Requirements

- **Phone:** Android 6 or newer, **without an account** (ideally freshly reset), USB debugging on. Tested only on a Moto G 3rd gen. with LineageOS 14.1 (Android 7.1).
- **PC:** Windows with Git Bash, JDK 17 and the Android SDK (`platform-tools`, `build-tools;35.0.0`, `platforms;android-35`; Android Studio and Gradle are not needed). `JAVA_HOME` and `ANDROID_HOME` point to them.

### Steps

1. **Prepare the phone:** back up data, factory reset, do not sign in to an account during setup and skip Wi-Fi. Set date and time; without internet the clock does not set itself.
2. **USB debugging:** Settings → About phone → tap "Build number" seven times, then turn on "USB debugging" in the developer options.
3. **Build:**

   ```bash
   git clone https://github.com/KungFuBrot/tierfon.git
   cd tierfon
   bash build.sh
   ```

4. **Connect:** plug in the phone via USB and confirm the prompt on the phone. `adb devices` must show it as `device`.
5. **Set up** with your own PIN:

   ```bash
   bash scripts/einrichten.sh 4711
   ```

   Installs the app, sets the PIN, **uninstalls all user-installed apps**, registers Tierfon as device owner and locks the phone.
6. **Configure:** choose play time, volume and permissions in the parents' area, then "Wieder sperren" (lock again).

Install a new version (PIN and settings are kept):

```bash
bash build.sh && adb install -t -r build/tierfon.apk
```

### Important

- **With an account on the phone**, Android refuses the device ownership that the lock needs.
- **Choose your own PIN.** Without one, `einrichten.sh` sets the PIN `2580`.
- **Leave USB debugging on:** it is the way back if the PIN is forgotten. `bash scripts/freigeben.sh` then removes the lock over USB.

## New music on the phone

One folder per album, containing MP3 files with a number in front ("01 - Title.mp3"). The folder name is shown on the tile; the German words "schlaf" (sleep), "ritter" (knight), "garten" (garden) or "tier" (animal) choose the picture. The player does not play WAV (for example straight from a CD).

**With Windows Explorer:**

1. Connect the phone via USB and open the parents' area on the phone.
2. Pull down the notification bar, tap the USB charging notice, choose **file transfer** (only works in the parents' area).
3. On the PC open the phone under "This PC" (Moto G: "MotoG3") → internal shared storage → **Music**, and drag the album folder in.
4. On the phone choose "charge this device" again and tap "Wieder sperren".

**With adb** (works with the lock active; in Git Bash put `MSYS_NO_PATHCONV=1` in front):

```bash
adb push "My Album" /sdcard/Music/
```

A new album is enabled immediately; it can be turned off in the parents' area under "Musik".

## Technology

Native Android app in Java, built without libraries and without Gradle. All images are drawn in code. The lock uses Android's device owner rights: Tierfon is the only home screen, all other apps are hidden, Wi-Fi and safe mode are blocked. A Godot attempt failed because of the Moto G's graphics driver. Development notes are in [CLAUDE.md](CLAUDE.md) (German).

<details>
<summary>Commands from the PC (for testing and maintenance)</summary>

Each as `adb shell am broadcast -a <action> -n de.kungfubrot.tierfon/.ReleaseReceiver`. Only the adb shell may send them.

| Action | Effect |
|---|---|
| `de.kungfubrot.tierfon.STATUS` | Play time, permissions, albums |
| `de.kungfubrot.tierfon.SET_USED --ei minutes 0` | Set the play time used today |
| `de.kungfubrot.tierfon.SET_LIMIT --ei minutes 15` | Daily play time |
| `de.kungfubrot.tierfon.SET_PIN --es pin 1234` | Parents' PIN |
| `de.kungfubrot.tierfon.SET_APPS --es ids call,music,weather,planet` | Enable tiles (also `camera`, `gallery`) |
| `de.kungfubrot.tierfon.SET_ANIMALS --es ids horse,sheep` | Enable animals (`rabbit`, `horse`, `cat`, `sheep`) |
| `de.kungfubrot.tierfon.SET_ALBUMS --es match word1,word2` | Enable albums whose folder name contains one of the words |
| `de.kungfubrot.tierfon.PARENT` / `LOCK` | Start / immediately end parent mode |
| `de.kungfubrot.tierfon.RELEASE` | Remove the lock completely |
| `de.kungfubrot.tierfon.FORGET_WIFI` | Delete saved Wi-Fi networks |

</details>

## Open points

- Bluetooth has not been tested yet.
- How sensitive the "child is speaking" detection should be has to show in everyday use.
- If the gallery is enabled, it still needs checking whether anything unwanted can be opened from it (for example "Share").

## Animal sound sources

All recordings come from [Freesound](https://freesound.org) and are released under [CC0](https://creativecommons.org/publicdomain/zero/1.0/). Thanks to everyone who recorded them.

<details>
<summary>List of the 21 recordings</summary>

| Animal | Recording | By |
|---|---|---|
| Horse | [Horse_Whinny.wav](https://freesound.org/people/foxen10/sounds/149024/) | foxen10 |
| Horse | [horse's whinny](https://freesound.org/people/Kubuzz/sounds/347036/) | Kubuzz |
| Horse | [horse neigh shortened.wav](https://freesound.org/people/shadoWisp/sounds/269571/) | shadoWisp |
| Horse | [G38-16-Four Horse Snorts.wav](https://freesound.org/people/craigsmith/sounds/437111/) | craigsmith |
| Horse | [Horse(snort)_3.wav](https://freesound.org/people/o_ciz/sounds/475483/) | o_ciz |
| Horse | [Horses - Soft Nicker](https://freesound.org/people/TheKingOfGeeks360/sounds/861234/) | TheKingOfGeeks360 |
| Cat | [cat meow](https://freesound.org/people/tuberatanka/sounds/110011/) | tuberatanka |
| Cat | [Cat Meowing](https://freesound.org/people/lextrack/sounds/333916/) | lextrack |
| Cat | [cat meow short](https://freesound.org/people/skymary/sounds/412017/) | skymary |
| Cat | [Kitten Meowing.wav](https://freesound.org/people/lolamadeus/sounds/196251/) | lolamadeus |
| Cat | [Cat purr.wav](https://freesound.org/people/Trautwein/sounds/260881/) | Trautwein |
| Cat | [cat purring and meow](https://freesound.org/people/skymary/sounds/412016/) | skymary |
| Cat | [catHisses1.wav](https://freesound.org/people/Zabuhailo/sounds/146963/) | Zabuhailo |
| Sheep | [Sheep bleating](https://freesound.org/people/zachrau/sounds/362283/) | zachrau |
| Sheep | [sheep 3.mp3](https://freesound.org/people/esperar/sounds/171149/) | esperar |
| Sheep | [sheep 2.mp3](https://freesound.org/people/esperar/sounds/171151/) | esperar |
| Sheep | [sheep 1](https://freesound.org/people/esperar/sounds/171152/) | esperar |
| Sheep | [Lamb and Mother](https://freesound.org/people/swiftoid/sounds/182509/) | swiftoid |
| Rabbit | [Rabbit Thump on Soil](https://freesound.org/people/kessir/sounds/386007/) | kessir |
| Rabbit | [bunny sneeze](https://freesound.org/people/lucyve/sounds/205576/) | lucyve |
| Rabbit | [rabbit eating.wav](https://freesound.org/people/BeeProductive/sounds/380890/) | BeeProductive |

</details>
