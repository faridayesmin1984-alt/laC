# PocketKit

PocketKit is a fast, native Android utility toolkit built with Kotlin, Jetpack Compose, and Material 3.

## Features

- **Calculator**: Tactile keypad with live expression preview, order-of-operations parser, parentheses, percentage support, clipboard copy, and session history.
- **Unit Converter**: Instant bidirectional conversion across Length, Weight, Temperature, Area, Volume, and Data.
- **Bill & Tip Splitter**: Live per-person breakdown, tip presets and slider, people stepper, round-up toggle, and native share summary.
- **Timer & Stopwatch**: Centisecond stopwatch with lap splits and animated circular countdown timer with presets.
- **Preferences**: Theme selection (System / Light / Dark), haptic feedback toggle, and decimal precision persisted via Jetpack DataStore.

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- MVVM (`AndroidViewModel` + `StateFlow`)
- Jetpack DataStore Preferences
- Robolectric + JUnit 4 for local JVM & Compose UI testing
- GitHub Actions CI/CD (`.github/workflows/android.yml`)
