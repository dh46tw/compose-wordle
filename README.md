# Compose Wordle

A Wordle-style word game for Android, built with Jetpack Compose as a learning project.

> **Disclaimer:** This is an unofficial clone made for learning purposes. It is not affiliated with, endorsed by, or sponsored by The New York Times Company. "Wordle" is a trademark of The New York Times Company. This app is not published on Google Play.

## Build and test

Requires JDK 17 or later and the Android SDK (API 35). The app runs on Android 7.0 (API 24) and above.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Known limitations

- An unfinished game survives the system reclaiming the app in the background, but not swiping the app away from the recents screen.

## Word list

`app/src/main/assets/words.txt` contains the five-letter words, in upper case, from `words_alpha.txt` in [dwyl/english-words](https://github.com/dwyl/english-words), which is released into the public domain under the [Unlicense](https://github.com/dwyl/english-words/blob/master/LICENSE.md).

## License

The source code is released under the [MIT License](LICENSE).
