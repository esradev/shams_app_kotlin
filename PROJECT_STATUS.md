# Project Status

**Snapshot date:** 2026-11-14  
**Project:** Shams Al-Maarif Android app  
**Application ID:** `ir.wpstorm.shams`  
**Current app version:** `1.0.1` (version code `7`)

## What this project contains

This is a single-module Android application written in Kotlin. Its UI is built with Jetpack Compose and Material 3. It presents courses and lessons from a WordPress site, plays lesson audio, and stores lesson, download, and learning-progress data locally.

The app currently includes:

- Course/category browsing, lesson lists, lesson details, and lesson search.
- Audio playback with a shared player and a mini-player outside lesson details.
- Audio download tracking and downloaded-audio management.
- Lesson completion and course progress screens.
- Dark theme and adjustable text size.
- Local Room storage and offline/cache fallbacks for lesson data.

## Main code map

All application source is under `app/src/main/java/ir/wpstorm/shams/`.

| Area | Contents |
|---|---|
| `MainActivity.kt`, `ShamsApplication.kt` | Compose app entry point and application-wide database, repositories, and audio player setup |
| `data/api/` | Retrofit WordPress API client and category/post data models |
| `data/db/` | Room database, entities, and DAOs for lessons, categories, downloaded audio, and progress |
| `data/repository/` | Data access and coordination between the API and local database |
| `viewmodel/` | Screen and audio-player state |
| `ui/navigation/` | Compose navigation routes |
| `ui/screens/` | Categories, lessons, search, progress, and settings screens |
| `ui/components/`, `ui/theme/` | Shared Compose components, theme, text-size, and theme preferences |
| `player/`, `util/` | Audio playback and download support |
| `app/src/main/res/` | Android manifest, app icons, strings, themes, and network configuration |

## Data and service integration

- The app uses the WordPress REST API at `https://shamsalmaarif.ir/` for categories and posts. Post metadata includes lesson audio URLs and lesson dates.
- Room database name: `shams_app_database`; schema version: `6`.
- Theme preference is stored using Preferences DataStore.
- Audio playback uses AndroidX Media3 / ExoPlayer.
- Network access is declared in the manifest, and the network security configuration allows the configured HTTPS host.

## Build and release configuration

- Android Gradle Plugin: `9.0.0`; Kotlin: `2.2.10`; Gradle wrapper configuration is in `gradle/wrapper/`.
- Compile SDK: `35`; minimum SDK: `24`; target SDK: `35`.
- Java/Kotlin bytecode target: Java `11`.
- Release minification is disabled.
- An app bundle exists at `app/release/app-release.aab`; this snapshot does not establish whether it was built from the current source.

## Tests and current verification

There are local unit-test and instrumented-test source sets, but their current tests are template smoke tests (a basic arithmetic assertion and a package-name assertion), not tests of app features.

The unit-test command `.\gradlew.bat :app:testDebugUnitTest --no-daemon` could not run in this environment because neither `JAVA_HOME` nor a `java` executable is configured. Build and test status therefore remain unverified here.

## Maintenance notes

- If lesson requests fail and there is no cached content, the lesson repository can return sample lesson data with `example.com` audio URLs. Treat this as a development fallback, not production lesson content.
- Room is configured with `fallbackToDestructiveMigration()`, so a database schema upgrade without a migration can erase locally stored data.
- `app/src/main/res/xml/data_extraction_rules.xml` still contains the Android template TODO about backup include/exclude rules.
