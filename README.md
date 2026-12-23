# Compose Wordle

[![CI](https://github.com/dh46tw/compose-wordle/actions/workflows/ci.yml/badge.svg)](https://github.com/dh46tw/compose-wordle/actions/workflows/ci.yml)

A Wordle-style word game for Android, built with Jetpack Compose as a learning project.

> **Disclaimer:** This is an unofficial clone made for learning purposes. It is not affiliated with, endorsed by, or sponsored by The New York Times Company. "Wordle" is a trademark of The New York Times Company. This app is not published on Google Play.

## Screenshots

| Light | Dark | Statistics |
|---|---|---|
| <img src="docs/screenshots/game-light.png" width="240" alt="A game in progress in light mode"> | <img src="docs/screenshots/game-dark.png" width="240" alt="A game in progress in dark mode"> | <img src="docs/screenshots/statistics.png" width="240" alt="Statistics dialog after a win"> |

## Features

- Colors the board and the keyboard after each guess, including words with repeated letters
- Keeps statistics between launches: games played, win rate, streaks and guess distribution
- Shares the result as an emoji grid
- Light and dark mode
- Traditional Chinese and English
- Restores an unfinished game after the system reclaims the app

## Tech stack

- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **State and async:** ViewModel, SavedStateHandle, Coroutines, Flow
- **Dependency injection:** Hilt
- **Storage:** Preferences DataStore
- **Tests:** JUnit, Turbine, kotlinx-coroutines-test

## Architecture

```
Compose UI
    |  events down, StateFlow<GameUiState> up
    v
WordleGameViewModel ----> WordleEngine (pure Kotlin game rules)
    |
    +--> WordRepository ----------> WordSource ---> assets/words.txt
    |
    +--> GameStatisticRepository -> Preferences DataStore
```

The `domain` package holds the game rules and models and does not depend on the `data` or `ui` packages.

## Build and test

Requires JDK 17 or later and the Android SDK (API 35). The app runs on Android 7.0 (API 24) and above.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Known limitations

- An unfinished game survives the system reclaiming the app in the background, but not swiping the app away from the recents screen.
- Dark mode is a manual switch. It is not saved and does not follow the system setting.
- Answers are picked from the full word list, so some of them are obscure.

## Word list

`app/src/main/assets/words.txt` contains the five-letter words, in upper case, from `words_alpha.txt` in [dwyl/english-words](https://github.com/dwyl/english-words), which is released into the public domain under the [Unlicense](https://github.com/dwyl/english-words/blob/master/LICENSE.md).

## License

The source code is released under the [MIT License](LICENSE).
