# Poop Outta Middle · Tirucocô do Meio v1.0.1

An update with fixes for startup and in-app updates, plus a how-to-play guide.

## What's new

- **How to play.** The **About** screen now explains the goal of the game: move your pieces, one turn at a time, until you line up all three (`|`, `—`, `\` or `/`). Handy for anyone who doesn't know the classic.
- **Manual update check.** There's a new button in **About**, right after GitHub. It tells you if you already have the latest version, or opens the update when a new one is available.
- **Winner starts.** In the next match, the winner of the previous one plays first (against the computer, two players, or online). After a draw, the starting turn alternates.
- **Auto background.** In Settings, the screen background has the **Auto** option again, which uses the background that matches your chosen board. It is now the default.
- **English name.** With the language set to English, the app is called **Poop Outta Middle**, including in the Android app list. On Android 13 or newer the name follows the language chosen in the app, which can also be changed in system settings → Apps → language.

## Fixes

- **Splash screen.** The startup screen shows up every time again. Before, it could be skipped when system animations were turned off or battery saver was on.
- **Achievements.** Progress bars now start empty. Before, "Rising star", "Star", "Royalty", "Collector" and "Many faces" already showed progress because of level 1 and the free items.
- **Updates.** The update check no longer fails silently: when it can't complete, it tells you why (no internet, invalid update file, etc.) and tries again the next time you open the home screen.

## How to install

1. Download **`Tirucoco-1.0.1.apk`** below, under *Assets*.
2. Open the file and, if Android asks, allow installs from unknown sources.
3. If you already have the app, the update keeps your progress, achievements and settings.

You can also update from inside the app: **About → Check for updates**.

## Verification

| File | Purpose |
|---|---|
| `Tirucoco-1.0.1.apk` | direct install on Android 5.0 or newer |
| `Tirucoco-1.0.1.aab` | bundle for app stores |
| `Tirucoco-1.0.1.apk.sha256` | checksum for the APK |
| `tirucoco.json` | file read by the update checker |

**APK SHA-256:** `<paste the value from the .sha256 file here>`

---

🇧🇷🇵🇹 [Leia em português](RELEASE_NOTES.md)
