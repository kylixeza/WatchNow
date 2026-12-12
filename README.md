# Watch Now

A simple Android movie discovery app built with Jetpack Compose and the [TMDB API](https://www.themoviedb.org/).

## Features

- Browse movie genres
- Discover movies by genre with pagination
- View movie details and watch YouTube trailers

## Minimum Requirements

- **Min SDK:** API 24 (Android 7.0)
- **Compile / Target SDK:** API 37
- **Java:** 11+ (AGP 9.5.3 / Gradle 9.6.0)
- **TMDB API:** A TMDB Read Access Token

## Setup

1. Add your TMDB token to `local.properties` in the project root:
   ```properties
   TMDB_ACCESS_TOKEN=your_tmdb_access_token_here
   ```
2. Open the project in Android Studio and run the `:app` configuration (or run `./gradlew assembleDebug`).

## Tech Stack

- **UI:** Jetpack Compose, Material 3, Navigation 3, Coil
- **Networking & Data:** Ktor, Kotlinx Serialization, Paging 3
- **DI & FP:** Koin, Arrow
- **Media:** Android YouTube Player
