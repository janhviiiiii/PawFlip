~~# 🐾 PawFlip

### Memory Match

**Flip • Match • Win!**

![Java](https://img.shields.io/badge/Java-Android-6841B5?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-API%2024%2B-9670DD?style=for-the-badge)
![XML](https://img.shields.io/badge/UI-XML-A585E8?style=for-the-badge)
![Offline](https://img.shields.io/badge/Mode-Offline-6841B5?style=for-the-badge)

A playful animal-themed memory matching game built with native Android, Java and data structures and algorithms.

---

## Overview

PawFlip challenges players to discover matching animal cards while improving memory, concentration and pattern recognition. Its pastel lavender interface, animated cards and three difficulty levels create a friendly gaming experience without requiring an internet connection or account.

## Features

- Three difficulty levels with shuffled animal cards
- Animated card flipping and matching
- Real-time timer, move counter, score and progress tracking
- Pause, resume and restart controls
- Results with accuracy and star ratings
- Offline personal leaderboard and game history
- Local player profile and persistent statistics
- Background music, sound effects and optional vibration
- Responsive XML layouts and scalable vector drawables
- About screen with gameplay instructions

## Difficulty Levels

| Difficulty | Grid (columns × rows) | Cards | Pairs | Maximum score |
| :--- | :---: | :---: | :---: | :---: |
| 🟢 Easy | 3 × 4 | 12 | 6 | 600 |
| 🔵 Medium | 4 × 4 | 16 | 8 | 800 |
| 🩷 Hard | 4 × 5 | 20 | 10 | 1000 |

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
| Incorrect match | −10 |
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

Leaderboard records are ranked separately by difficulty using score, moves and elapsed time. The leaderboard represents personal attempts, not online players.

## Technology Stack

| Component | Technology |
| --- | --- |
| Language | Java |
| Platform | Native Android |
| UI | XML, AndroidX, ConstraintLayout, RecyclerView |
| Local storage | SharedPreferences and Gson |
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
├── storage/          # Game history management
└── utils/            # SharedPref, Helper, constants and utilities
```

The game engine separates matching and scoring logic from the Android UI. SharedPref centralizes local persistence, while reusable helpers and resource styles reduce duplication across screens.

## Local Storage and Privacy

Player preferences, game results, high scores and statistics are stored locally on the device. The offline version does not require login, signup or a remote database. Clearing application data removes locally stored information.

## Getting Started

### Prerequisites

- Android Studio with the Android SDK required by the project
- Compatible JDK configured in Android Studio
- Android emulator or physical device running API 24 or later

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

### Phase 2 — Future backend integration

- Spring Boot REST API
- Database integration
- User registration and authentication
- Global leaderboard
- Online synchronization of game results

---

**🐾 PawFlip — Flip • Match • Win!**~~
