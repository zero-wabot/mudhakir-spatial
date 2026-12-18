# Testing Mudhakir Spatial

## 1. Automated

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew test
```

Expected: `BUILD SUCCESSFUL`, 9 tests, 0 failures. `StudySessionTest` covers reveal, mark known,
mark again, progress, finishing, restart, out-of-range saved indices, and that a session cannot
advance past the last card.

## 2. Manual acceptance on the emulator or a headset

Install the APK and launch `com.zerowabot.mudhakirspatial`. The window opens at 1080x640 dp.

| Step | Action | Expected |
| --- | --- | --- |
| 1 | Open the app | Title "مُذاكِر", subtitle, and three lesson rows: أحياء, إنجليزي, فيزياء |
| 2 | Look at a row | Subject, card count, and saved count, right-aligned start button "ابدأ" |
| 3 | Press "ابدأ" on الخلية | Card 1 of 6, prompt visible, hint "اضغط البطاقة لإظهار الإجابة" |
| 4 | Tap the card | Answer appears in green, hint disappears |
| 5 | Press "أعرفها" | Card 2 of 6, answer hidden, progress bar advances |
| 6 | Press "إظهار الإجابة" then "راجعها" | Card 3 of 6, progress advances, card not counted as known |
| 7 | Press "رجوع" | Back to the lesson list, saved count updated |
| 8 | Press "ابدأ" on the same lesson | Starts at card 1, saved count unchanged |
| 9 | Finish a deck | Summary screen: known count out of 6, buttons "أعد من الأول" and "رجوع للدروس" |
| 10 | Press "أعد من الأول" | Card 1 of 6, known marks kept |
| 11 | Close and reopen the app | Lesson list still shows the saved count for that lesson |
| 12 | Resize and move the window | Layout reflows, no clipped text, RTL stays right to left |

## 3. Reset saved progress

```bash
adb shell pm clear com.zerowabot.mudhakirspatial
```

## 4. Known limits

- Decks are bundled in `model/Study.kt`; there is no import screen yet.
- No text-to-speech and no scheduling of review dates.
- Verified on the JVM only so far: the app has not yet been run on a headset or the emulator.
