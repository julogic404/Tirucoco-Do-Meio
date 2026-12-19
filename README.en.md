# Poop Outta Middle · Tirucocô do Meio

> The classic street game of lining up three pieces: once scratched on the ground, now in the palm of your hand.
<img width="1254" height="1254" alt="1001323367" src="https://github.com/user-attachments/assets/a0871472-01a7-4179-90db-82b190c1d2ab" />
🇧🇷🇵🇹 [Leia em português](README.md)

**Poop Outta Middle** (*Tirucocô do Meio* in Portuguese) is an Android board game written in Kotlin that brings back a childhood classic: each player has three pieces, and the first to line them up wins. Play against the computer, two players on the same phone, or two players on separate phones, no internet needed.

Made by [JuLogic 404](https://github.com/julogic404).

---

## How to play

The board has 9 squares (3 × 3). Each player starts with **3 pieces**, one on each side, and you take turns.

1. **Move one piece per turn** to a **free, neighbouring square** (sideways, up or down, or diagonally from the centre).
2. **The goal is to line up your three pieces** on a line that goes through the **centre** of the board. That's where the name comes from.
3. Four lines count:

| Line | Example |
|:--:|:--|
| `—` | all three pieces on the middle row |
| `\|` | all three pieces on the middle column |
| `\` | diagonal from top-left to bottom-right |
| `/` | diagonal from top-right to bottom-left |

4. The first player to line up wins the match.
5. In the next match, **the winner of the previous one plays first**. After a draw, the starting turn alternates.
6. If the same position repeats 3 times, or 60 moves pass with no winner, the match is a **draw**.

**Tip:** whoever controls the centre controls the game. Every winning line goes through it, and from there you can reach any other square.

---

## What's inside

### Game modes
- **Against the computer**, with 4 difficulty levels: Easy, Normal, Hard and Master.
- **2 players on the same device.**
- **2 players, each on their own phone**, over **Bluetooth** or **Wi-Fi Direct**. Works offline.

### Progression
- **Levels and XP**: every match earns experience and raises your level.
- **Achievements** that unlock as you play and win.
- **Daily and weekly missions** (3 of each), which change every day and every week.

### Customisation
- Different **piece skins** for you and for the computer.
- **10 board styles** and **10 screen backgrounds**. The **Auto** background follows the board you picked.
- **Adjustable camera**: board tilt and zoom, with "Top", "Tilted" and "Low" shortcuts.
- Sound effects and background music, which you can switch on and off in Settings.
- **Portuguese and English**, switchable in the app's Settings or, on Android 13 or newer, in system settings (Apps → language). The app name in the app list follows the chosen language.

### In-app updates
- The app checks for a new version by itself when the home screen opens.
- You can also check whenever you like in **About → Check for updates**.
- The APK is downloaded inside the app and only installed if its **SHA-256** and its **signature** match the version you already have.

---

## Install

1. Open the [**Releases**](../../releases) page and download the latest `Tirucoco-X.Y.Z.apk`.
2. Open the file on your phone. If Android asks, allow installs from **unknown sources** for your browser or file manager.
3. After the first install, updates can be done from inside the app.

**Requirements:** Android 5.0 (API 21) or newer. To play on two different devices, both phones need Bluetooth or Wi-Fi Direct.

---

## Building from source

- Language: Kotlin, with native views (no Compose).
- `minSdk 21` · `targetSdk 34` · `compileSdk 36` · Java 17.
- Debug build: `./gradlew assembleDebug`
- Signed release: see [`RELEASE.md`](RELEASE.md), which explains how to create the keystore, set up the GitHub secrets and publish a version with a tag (`git tag v1.0.1 && git push origin v1.0.1`).

### Structure (overview)

| File | What it does |
|---|---|
| `MotorJogo.kt`, `JogadorCPU.kt`, `ResolvedorTirucoco.kt` | game rules and computer opponent |
| `AtividadeJogo.kt`, `VistaTabuleiro.kt` | game screen and board drawing |
| `Rede.kt`, `AtividadeOnline.kt` | multiplayer over Bluetooth and Wi-Fi Direct |
| `Progressao.kt`, `Missoes.kt`, `GestorConquistas.kt` | levels, missions and achievements |
| `GestorAtualizacoes.kt`, `DialogAtualizacao.kt` | update check, download and install |

---

## License

Code under the [Apache 2.0](http://www.apache.org/licenses/LICENSE-2.0) license (from the workflow headers). © 2026 JuLogic 404.
