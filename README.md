# Asteroid Radar

A tiny two-screen Android app for tracking near-Earth objects, built with **Kotlin**, **Jetpack Compose** and **Kotlin coroutines**. All artwork (starfield, asteroid silhouettes, radar scope, launcher icon) is drawn with Compose `Canvas` / vector drawables, so the project ships no image assets.

| List | Detail |
| --- | --- |
| Close approaches for the next 7 days, with distance, speed, size and a hazard flag. | Earth-centric radar plot plus approach, physical and orbital data from NASA. |

## Requirements

- Android Studio (Koala or newer) or a local Android SDK
- JDK 17+ (the project was built with JDK 21)
- Android 8.0 (API 26) or newer on the device

## Run it

```bash
cd astroid-radar
./gradlew :app:installDebug
```

Or open the folder in Android Studio and press **Run**. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The app works out of the box with NASA's public `DEMO_KEY`, so no account is required.

### Using your own NASA key (optional)

`DEMO_KEY` is rate-limited to **30 requests/hour and 50/day**, which is plenty for a quick test but easy to hit while developing. A personal key is free, instant, and raises the limit to 1,000 requests/hour.

1. Visit <https://api.nasa.gov> and request a key (no cost, no ownership restrictions).
2. Add it to `gradle.properties` (or pass `-PNASA_API_KEY=...`):

```properties
NASA_API_KEY=your_key_here
```

3. Rebuild. The key is injected through `BuildConfig.NASA_API_KEY`.

## API

The app uses two endpoints from NASA's **Near Earth Object Web Service (NeoWs)**:

- `GET /neo/rest/v1/feed?start_date&end_date` — close approaches for a date range (max 7 days), used by the list screen.
- `GET /neo/rest/v1/neo/{id}` — full object record including orbital elements, used by the detail screen.

Both are free for any use, including commercial, and need only the API key. When the API answers `429`, the app shows a readable hint pointing at the `DEMO_KEY` limit.

## Architecture

```
com.astroidradar
├── MainActivity.kt
├── data
│   ├── Graph.kt                 // tiny manual DI container
│   ├── NeoRepository.kt         // feed + details, coroutine-friendly, in-memory cache
│   ├── model/Asteroid.kt        // UI domain model
│   └── remote                  
│       ├── NasaNeoApi.kt        // Retrofit interface
│       ├── NeoDtos.kt           // Gson wire models (all nullable by design)
│       └── NeoMappers.kt        // DTO -> domain mapping
└── ui
    ├── AsteroidRadarNavHost.kt  // navigation-compose: list -> detail/{id}
    ├── theme/                   // dark space theme, mono-first type scale
    ├── format/Formatters.kt     // LD, km, AU, dates (UTC)
    ├── components/              // Starfield, AsteroidGlyph, RadarScope, cards, panels
    ├── list/                    // AsteroidListScreen + ViewModel
    └── detail/                  // AsteroidDetailScreen + ViewModel
```

- **State**: each screen has a `ViewModel` exposing a `StateFlow<UiState>`; the UI collects with `collectAsStateWithLifecycle()`.
- **Concurrency**: network work runs on `Dispatchers.IO` inside `suspend` functions; view models launch from `viewModelScope`.
- **Detail screen**: renders instantly from the list's cached object, then refreshes with the full orbital record. If that second call fails, the basic data stays on screen with a retry banner.
- **Navigation**: `navigation-compose` with a typed route, `asteroid/{asteroidId}`.

## Tests

Unit tests drive the list ViewModel with synthetic fixtures (`FakeNeoDataSource`), so
failure, retry and recovery are verified without a network, an emulator or an API key:

```bash
./gradlew :app:testDebugUnitTest
```

Covered:

- successful load → content, no error
- failed load → readable error instead of a false "no asteroids" result
- retry after failure → error cleared, data shown
- failed refresh → existing data kept, error surfaced
- duplicate refresh while a request is in flight → ignored
- `Throwable.toUserMessage()` mapping for timeout, 429, 5xx, IO and unknown failures

## Notes

- The radar marker's distance from the centre is a **log scale** of lunar distance, so objects from 0.1 LD to 100+ LD are all visible on one dial.
- "Potentially hazardous" is NASA's size/orbit classification, not an impact prediction; the detail screen says so explicitly.
- All timestamps are displayed in UTC, matching NASA's data.
- `local.properties` contains this machine's SDK path; regenerate it on another machine with Android Studio or `sdk.dir=/path/to/Android/sdk`.

## License

Released under the [MIT License](LICENSE).
