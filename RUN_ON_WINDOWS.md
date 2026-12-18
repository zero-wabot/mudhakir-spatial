# Run Mudhakir Spatial on Windows (about 10 minutes)

PICO only ships the emulator for Windows and macOS, so this is the machine that can run the app.
You need Windows 10 or 11, 64-bit, 16 GB RAM and an NVIDIA graphics card (GTX 1060 or better).
About 8 GB of free disk space.

## Path A: PICO CLI (recommended, 3 commands)

1. Install Node.js LTS from https://nodejs.org/en/download (the `.msi`, click Next to the end).
2. Open **PowerShell** and install the PICO CLI:
   ```powershell
   npm install -g @picoxr/pico-cli
   ```
3. Download the emulator and start it (this pulls about 3 GB the first time):
   ```powershell
   pico-cli emulator install --yes
   pico-cli emulator create
   pico-cli emulator start --watch
   ```
4. Download the app: https://github.com/zero-wabot/mudhakir-spatial/releases/download/v1.0.0/mudhakir-spatial-1.0.0.apk
5. Install and open it in the emulator:
   ```powershell
   pico-cli app install .\mudhakir-spatial-1.0.0.apk
   pico-cli app launch com.zerowabot.mudhakirspatial
   ```
6. Save a screenshot for the submission:
   ```powershell
   pico-cli capture screenshot -o .\mudhakir-shot.png
   ```

## Path B: emulator zip and adb, no Node.js

1. Download the emulator directly (3.0 GB):
   https://lf-developer.picovr.com/obj/spatial-toolbox-mycis/oversea/emulator/pico_oversea_emulator_20261202_v6.3.0_win.zip
2. Unzip it and start the emulator from the unzipped folder.
3. Download the Android platform tools: https://dl.google.com/android/repository/platform-tools-latest-windows.zip
   Unzip it and open PowerShell in that folder.
4. Install and launch the app:
   ```powershell
   .\adb.exe devices
   .\adb.exe install -r C:\path\to\mudhakir-spatial-1.0.0.apk
   .\adb.exe shell am start -n com.zerowabot.mudhakirspatial/.platform.LaunchActivity
   ```

## What to check once it opens

The window shows the title "مُذاكِر" and three lesson rows. Open الخلية, tap the card to see the
answer, press أعرفها, and the progress bar moves. `TESTING.md` has the full checklist.

If the app does not install, check that the emulator finished booting (`pico-cli emulator status`
or `adb devices`) and try again.

## Record the demo video (must be under 3 minutes)

While the app is open in the emulator:

```powershell
pico-cli capture record -o .\mudhakir-demo.mp4
```

Then do these five shots in one take, about 60 to 90 seconds in total:

1. The lesson list, saying what the app is in one sentence.
2. Open الخلية and read the first question out loud.
3. Tap the card, read the answer, press أعرفها.
4. Do one more card with راجعها, then show the progress bar moving.
5. Press رجوع, point at the saved count on the lesson row, and say that progress is kept.

Upload it to YouTube unlisted or public and put the link in the repo description and on the portal.
