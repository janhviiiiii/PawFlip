# 🐾 PawFlip

### Memory Match

**Flip • Match • Win!**

![Java](https://img.shields.io/badge/Java-Android-6841B5?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-API%2024%2B-9670DD?style=for-the-badge)
![XML](https://img.shields.io/badge/UI-XML-A585E8?style=for-the-badge)
![Mode](https://img.shields.io/badge/Mode-Offline%20%2B%20Online-6841B5?style=for-the-badge)
![Retrofit](https://img.shields.io/badge/Networking-Retrofit%202-9670DD?style=for-the-badge)
![Backend](https://img.shields.io/badge/Backend-Spring%20Boot%20%2B%20MySQL-A585E8?style=for-the-badge)

A playful animal-themed memory matching game built with native Android, Java and data structures and algorithms. It works fully offline, and an optional account connects it to the [PawFlip API](https://github.com/janhviiiiii/pawflip-api) for cloud score saving and a global leaderboard.

---

## Overview

PawFlip challenges players to discover matching animal cards while improving memory, concentration and pattern recognition. Its pastel lavender interface, animated cards and three difficulty levels create a friendly gaming experience that works without an internet connection or account. Players who log in also get their scores saved online and can compete on a global leaderboard.

## Features

- Three difficulty levels with shuffled animal cards
- Animated card flipping and matching
- Real-time timer, move counter, score and progress tracking
- Pause, resume and restart controls
- Results with accuracy and star ratings
- Offline personal leaderboard and game history
- Optional account: login, register and guest mode
- Online score upload with an offline queue, and a global leaderboard
- Local player profile and persistent statistics
- Background music, sound effects and optional vibration
- Responsive XML layouts and scalable vector drawables
- About screen with gameplay instructions

## Difficulty Levels

| Difficulty | Grid (columns × rows) | Cards | Pairs | Maximum score |
| :--- | :---: | :---: | :---: | :---: |
| 🟢 Easy | 3 × 4 | 12 | 6 | 600 |
| 🔵 Medium | 4 × 4 | 16 | 8 | 800 |
| 🔴 Hard | 4 × 5 | 20 | 10 | 1000 |

## How to Play

1. Select a difficulty level.
2. Flip two cards to reveal their animals.
3. Matching cards remain visible; unmatched cards turn back over.
4. Remember card positions and continue until all pairs are matched.
5. Review your results and try to beat your personal best.

### Scoring and Ratings

| Action | Score |
| --- | ---: |
| Correct match | +100 |
| Incorrect match | -10 |
| Minimum score | 0 |

Accuracy = (Matched pairs / Total moves) × 100

| Rating | Accuracy |
| --- | --- |
| ⭐⭐⭐ | 60% or higher |
| ⭐⭐ | 40% to below 60% |
| ⭐ | Below 40% |

## Data Structures and Algorithms

| Concept | Application | Complexity |
| --- | --- | --- |
| ArrayList | Store and access memory cards | O(1) indexed access |
| Fisher–Yates shuffle | Randomize card positions | O(n) time, O(1) auxiliary space |
| Pair comparison | Validate two selected cards | O(1) |
| Merge sort | Rank personal leaderboard records | O(n log n) time, O(n) auxiliary space |

Leaderboard records are ranked separately by difficulty using score, moves and elapsed time. **My Scores** shows personal attempts on this device; **Global** shows each online player's best game (see [Online Features](#online-features)).

## Technology Stack

| Component | Technology |
| --- | --- |
| Language | Java |
| Platform | Native Android |
| UI | XML, AndroidX, ConstraintLayout, RecyclerView |
| Local storage | SharedPreferences and Gson |
| Networking | Retrofit 2, OkHttp 4 and Gson |
| Backend | [PawFlip API](https://github.com/janhviiiiii/pawflip-api) (Java 17, Spring Boot, Spring JDBC, MySQL), separate repository |
| Build system | Gradle |
| IDE | Android Studio |
| Minimum Android version | Android 7.0 (API 24) |
| Version control | Git and GitHub |

## Project Architecture

```text
com.pawflip.memorymatch/
├── activities/       # Screens and navigation
├── adapters/         # RecyclerView adapters
├── algorithms/       # Leaderboard sorting
├── game/             # Game engine and card shuffle
├── models/           # Difficulty, cards and results
├── network/          # Retrofit API client, session, upload queue
│   └── model/        # API request/response classes
├── storage/          # Game history management
└── utils/            # SharedPref, Helper, constants and utilities
```

The game engine separates matching and scoring logic from the Android UI. SharedPref centralizes local persistence, while reusable helpers and resource styles reduce duplication across screens.

## Online Features

Accounts are optional. Guests can still play fully offline with everything stored on the device.

| Feature | How it works |
| --- | --- |
| Login / Register | Shown on first launch with a **Continue as Guest** option; also available from **Settings → Log In / Register** |
| Score upload | Every completed game is saved locally, then uploaded to the logged-in account |
| Offline queue | If the server cannot be reached, games are queued and uploaded automatically on the next app start, login or finished game. Each game's UUID prevents duplicates |
| Global leaderboard | **Leaderboard → Global** shows the best game of each player per difficulty |
| Username | When logged in, **Settings → Save Name** changes the online username |
| Reset statistics | When logged in, also deletes the player's games on the server |
| Logout | **Settings → Log Out**; the app continues in guest mode |

### Connecting to the API

1. Start the PawFlip API (default port **8081**) and check `http://localhost:8081/api/health`.
2. Choose the server address for the device you run the app on, and add it to `local.properties` (this file is not committed, so each machine keeps its own):

   ```properties
   # Android emulator (default, can be omitted)
   pawflip.apiBaseUrl=http://10.0.2.2:8081/api/

   # Real phone: use the PC's IPv4 address from `ipconfig`.
   # Works on the same Wi-Fi, or on the phone's own hotspot with the PC connected to it.
   # pawflip.apiBaseUrl=http://192.168.1.5:8081/api/
   ```

3. Sync Gradle, then rebuild and reinstall the app (the address is compiled in). For a real phone, allow port 8081 through Windows Firewall and check `http://<PC IP>:8081/api/health` in the phone's browser first.
4. The PC's IP can change between networks, so re-check `ipconfig` and update `local.properties` whenever you switch Wi-Fi or hotspot.

**Android 17+:** connecting to a server on the local network needs the *Nearby devices / local network* permission. The app asks for it the first time you log in or open the global leaderboard. If it was denied, enable it in **Settings → Apps → PawFlip → Permissions**.

The development server uses plain HTTP, which `res/xml/network_security_config.xml` allows. Use HTTPS and disable cleartext traffic before publishing.

## Local Storage and Privacy

Player preferences, game results, high scores and statistics are stored locally on the device, and the game works fully offline without an account. When logged in, completed games are also sent to the PawFlip API. The login token is stored in a private preferences file that is excluded from device backups. Logging out removes it from the device and ends the session on the server. Clearing application data removes all locally stored information.

## Getting Started

### Prerequisites

- Android Studio with the Android SDK required by the project
- Compatible JDK configured in Android Studio
- Android emulator or physical device running API 24 or later

The backend is in a separate repository: [janhviiiiii/pawflip-api](https://github.com/janhviiiiii/pawflip-api). Run it first if you want online features; the game itself works without it.

### Installation

```bash
git clone https://github.com/janhviiiiii/PawFlip.git
cd PawFlip
```

Open the cloned project in Android Studio, sync Gradle, select a device and click **Run**.

To build a debug APK on Windows:

```powershell
.\gradlew assembleDebug
```

The default debug APK output is `app/build/outputs/apk/debug/app-debug.apk`.

## Development Roadmap

### Phase 1 — Offline Android application

Core gameplay, local leaderboard, settings, audio and About screen are implemented. Splash screen verification, game state preservation and final compatibility testing remain release-readiness tasks.

### Phase 2 — Backend integration

Implemented with the PawFlip API (Spring Boot + MySQL):

- User registration, login and logout with token authentication
- Online saving of game results with an offline upload queue
- Global leaderboard per difficulty
- Online username changes and statistics reset

---

**🐾 PawFlip — Flip • Match • Win!**
