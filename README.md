# Mudhakir Spatial (مُذاكِر سبيسيال)

An Arabic revision app for the PICO Spatial SDK. Lessons open as a deck of cards inside a
spatial window: read the question, flip the card, mark it known or mark it for another pass,
and the app keeps the score per lesson between sessions.

It is a spatial version of Mudhakir, the Arabic study tool ZERO already ships as a web app,
rebuilt as a native PICO OS 6 app in Kotlin with SpatialUI. No account, no network, no LLM:
the decks ship inside the APK, so it works offline and starts instantly.

## What it does

- **Lesson list.** Three bundled decks: cell biology, English tenses, motion and forces.
- **Study session.** One card at a time, tap the card to reveal the answer, then *أعرفها*
  (known) or *راجعها* (review again). A progress bar tracks the session.
- **Summary.** Known count out of the deck size, with restart and back to lessons.
- **Saved progress.** Known cards per lesson are stored in `SharedPreferences`, so a second
  session only shows what is still missing.
- **Arabic RTL** throughout, laid out for a 1080x640 dp planar window.

## Status

- Compiles against the PICO Spatial SDK BOM `6.3.4` (`compileSdk 35`, `minSdk 35`).
- 8 JVM unit tests cover the session logic and pass with `./gradlew test`.
- Built and signed release APK: see the Releases tab.
- Not yet run on a PICO headset or the PICO Emulator. PICO ships the emulator only for Windows and
  macOS, so the run has to happen on one of those machines: `RUN_ON_WINDOWS.md` is a ten-minute
  checklist for it. The run steps below are the acceptance test.

## Requirements

- PICO Spatial SDK 6.3.x, which needs Android Studio 2025.1 or newer, or the PICO CLI.
- JDK 17 and Android SDK Platform 35.
- To run it: the PICO Emulator (Windows 10/11 or macOS 14 on Apple silicon) or a PICO OS 6
  headset such as PICO Space Pro.

## Build

With the PICO CLI:

```bash
npm install -g @picoxr/pico-cli
pico-cli project detect --project .
pico-cli project configure --platform spatial --project . --agent-tool current
./gradlew assembleDebug
```

With Android Studio: open the project, let Gradle sync, install the PICO Spatial plugin,
then Run on the PICO Emulator.

Command line only:

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew test                 # JVM unit tests
./gradlew assembleRelease      # unsigned release APK
```

Signing a release build (the keystore is not in the repo):

```bash
$ANDROID_HOME/build-tools/35.0.0/zipalign -f -p 4 \
  app/build/outputs/apk/release/app-release-unsigned.apk app-release-aligned.apk
$ANDROID_HOME/build-tools/35.0.0/apksigner sign --ks my-release.jks \
  --out mudhakir-spatial-1.0.0.apk app-release-aligned.apk
```

## Install and run

Emulator:

```bash
pico-cli emulator install
pico-cli emulator create
pico-cli emulator start --watch
pico-cli app install ./mudhakir-spatial-1.0.0.apk
pico-cli app launch com.zerowabot.mudhakirspatial
pico-cli capture screenshot -o ./shot.png
```

Headset (developer mode and USB debugging on):

```bash
adb install -r mudhakir-spatial-1.0.0.apk
adb shell am start -n com.zerowabot.mudhakirspatial/.platform.LaunchActivity
```

The app opens as a planar window container. Package name: `com.zerowabot.mudhakirspatial`.

## Testing

`TESTING.md` has the full checklist: automated tests, the manual acceptance script with the
expected result of each step, and how to reset saved progress.

## Project layout

```
app/src/main/java/com/zerowabot/mudhakirspatial/
  Main.kt                      entry point, DefaultWindowContainer + PicoTheme
  content/MudhakirApp.kt       the three screens and all SpatialUI code
  model/Study.kt               cards, decks, immutable StudySession logic
  platform/                    LaunchActivity and Application wiring from the PICO template
app/src/test/java/...          JVM unit tests for the session logic
```

## Licence

MIT, see `LICENSE`. The window container manifest metadata and launcher assets come from the
PICO Spatial SDK project template.
