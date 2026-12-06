# StreamBox Android TV App (Cineverse)

An advanced, polished Android TV application built for browsing movies and television shows, managing local profiles, and playing media content natively using Jetpack Compose, Retrofit, and Media3 ExoPlayer.

---

## Key Features

- **Android TV Experience**: Optimized for D-pad navigation, remote control support, and landscape layouts with mandatory Dark Mode.
- **TMDB Integration**: Seamlessly fetches trending movies, popular movies, popular TV shows, airing today shows, details, ratings, cast, and search results via Retrofit and Gson.
- **Native Video Playback**: Powered by AndroidX Media3 ExoPlayer to stream videos natively (default sample: `https://samplelib.com/mp4/sample-30s.mp4`) with full playback controls, seeking, and fullscreen support (No WebViews used).
- **Profile Management**: Local profile creation and management without requiring external account sign-ins.
- **Robust Error & State Handling**: Graceful loading indicators, error banners, and empty state management.

---

## Technology Stack & Dependencies

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose & Material 3
- **Network**: Retrofit 2.11.0 & Gson Converter
- **Image Loading**: Coil Compose (`io.coil-kt:coil-compose`)
- **Media Playback**: AndroidX Media3 ExoPlayer (`1.4.1`)
- **Testing**: JUnit 4

---

## Prerequisites & Setup Instructions

1. **Android Studio**: Ensure you have Android Studio installed with Android SDK 37 (or compatible).
2. **Clone the Repository**:
   ```bash
   git clone https://github.com/Msenthil45/StreamBox_AndroidTV_App.git
   cd StreamBox_AndroidTV_App
   ```

---

## TMDB API Key Configuration

To ensure the app works out of the box without requiring end users to enter an API key, the project reads your TMDB API key securely from `local.properties`:

1. Open (or create) `local.properties` in the project root directory.
2. Add your TMDB API key:
   ```properties
   TMDB_API_KEY=your_tmdb_api_key_here
   ```
3. The app automatically injects this key into `BuildConfig.TMDB_API_KEY` at build time.

---

## Build and Installation

1. Open the project in Android Studio.
2. Sync project with Gradle files (`File > Sync Project with Gradle Files`).
3. Build and run on an Android TV emulator or physical Android TV device:
   ```bash
   ./gradlew assembleDebug
   ```

---

## Known Limitations & Unverified Features

- **Device Emulation**: Requires an Android TV emulator (Leanback AVD) or physical Android TV hardware for full D-pad remote testing.
- **Offline Mode**: Requires an active internet connection to fetch TMDB metadata and stream remote sample media.
