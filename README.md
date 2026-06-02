# Employee Directory

A polished offline-first Android employee directory built with Kotlin and Jetpack Compose. The project demonstrates modern Android architecture, resilient local-first data handling, and a production-minded Compose UI.

Users can browse employees, search the saved directory, favorite teammates, view detailed profiles, and continue using cached content when the network is unavailable.

## APK

Download the debug APK from the repository:

[EmployeeDirectory-debug.apk](artifacts/EmployeeDirectory-debug.apk)

## What This Project Demonstrates

- Offline-first architecture with Room as the single source of truth
- Clean separation between presentation, domain, and data layers
- Reactive UI state with Kotlin Flow and lifecycle-aware collection
- Manual and background sync with local favorite preservation
- Modern Material 3 Compose UI with light and dark themes
- Search, favorites, detail views, pull-to-refresh, and sync status feedback
- Unit-tested mapper, repository, ViewModel, search, and favorites behavior

## Product Highlights

- Directory screen with employee cards, sync status, cached-data messaging, and pull-to-refresh
- Detail screen with profile hero, contact actions, bio, manager, and skill chips
- Search screen with debounced local search by name, department, or role
- Favorites screen with locally persisted saved profiles
- Clear loading, empty, error, offline, syncing, and synced states
- Dark mode switch in the top app bar

## Architecture

```text
presentation -> domain -> data
```

The UI observes Room through `Flow`. Remote data is fetched through Retrofit, served by MockWebServer, and written into Room. The app never renders directly from the network response.

During sync, existing favorite IDs are read from Room and merged into incoming employee records. This keeps user preferences stable even when remote data is refreshed.

## Tech Stack

| Area | Tools |
| --- | --- |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Clean Architecture |
| Dependency injection | Hilt |
| Local data | Room |
| Networking | Retrofit, OkHttp |
| Mock backend | MockWebServer |
| Images | Coil |
| Background work | WorkManager |
| Async | Coroutines, Flow |
| Tests | JUnit, MockK, Turbine |

## Offline-First Behavior

1. The UI always reads employee data from Room.
2. Sync fetches remote data and upserts it into Room.
3. Favorites are preserved across syncs.
4. If sync fails and cached data exists, the app keeps showing the cached directory.
5. If sync fails before the first successful cache, the app shows a retryable error state.

## Project Structure

```text
app/src/main/java/com/company/directory
|-- EmployeeDirectoryApp.kt
|-- MainActivity.kt
|-- data
|   |-- local
|   |-- mapper
|   |-- remote
|   |-- repository
|   `-- sync
|-- di
|-- domain
|   |-- model
|   |-- repository
|   `-- usecase
`-- presentation
    |-- common
    |-- employeedetail
    |-- employeelist
    |-- favorites
    |-- navigation
    `-- search
```

## Running The App

1. Open the project in Android Studio.
2. Let Gradle sync complete.
3. Run the app on an emulator or device running API 26 or newer.

No API keys are required. Employee data is bundled locally and served through MockWebServer.

## Testing

Run unit tests:

```bash
./gradlew test
```

The test suite covers data mapping, repository sync behavior, offline failure handling, favorite preservation, ViewModel state emission, search debounce, and favorites state.

## Future Improvements

- Persist the dark-mode preference with DataStore
- Add Compose UI tests for the main flows
- Add screenshot documentation for light, dark, offline, search, and detail states
- Add department and office filters for larger directories
- Add tablet and foldable layouts
