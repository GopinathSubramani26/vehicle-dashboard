# Vehicle Dashboard

An Android app with two screens: a list of vehicles, and the details of one vehicle with a refresh option.

## Screenshots

| Vehicle list | Vehicle details | Vehicle list, dark | Vehicle details, dark |
| --- | --- | --- | --- |
| ![Vehicle list](docs/images/vehicles_light.png) | ![Vehicle details](docs/images/details_light.png) | ![Vehicle list in dark mode](docs/images/vehicles_dark.png) | ![Vehicle details in dark mode](docs/images/details_dark.png) |

## Build and run

You need JDK 17 or newer, the Android SDK with API 37, and an Android Studio version that supports Android Gradle Plugin 9.3.

1. Clone the repository and open it in Android Studio.
2. Run the `app` configuration on an emulator or phone with Android 8.0 or newer.

No server or API key is needed, because the app answers its own API requests with mock data.

From the command line:

```
./gradlew :app:installDebug                         # build and install
./gradlew test                                     # unit tests
./gradlew :core:database:connectedDebugAndroidTest  # database tests, needs a device
```

## Architecture

The module structure follows [Now in Android](https://github.com/android/nowinandroid), scaled down to two screens.

| Module | What it does |
| --- | --- |
| `app` | Activity and navigation host |
| `feature:vehicles`, `feature:vehicledetails` | One feature per screen. `api` holds the navigation key, `impl` holds the screen and ViewModel |
| `core:domain` | Use case that sorts the vehicles |
| `core:data` | Repository that combines the network and the database |
| `core:network` | Retrofit API, error mapping and the mock API |
| `core:database` | Room database |
| `core:model`, `core:common` | Plain Kotlin models and result types |
| `core:ui`, `core:designsystem`, `core:navigation` | Shared UI, theme and navigation |
| `core:testing` | Test repository and rules |
| `build-logic` | Gradle convention plugins |

### Data flow

The database is the single source of truth. Screens observe it through a `Flow`, and a refresh writes the server's answer into it. This is why the list shows the new battery level after the details were refreshed, and why the app still shows data without internet.

### MVI

Each screen has a contract with three types:

- `UiState`: what the screen shows, held in a `StateFlow`
- `Intent`: what the user does, sent to the ViewModel through `onIntent`
- `Effect`: what happens once, such as an error message or opening the details

### Design

The theme in `core:designsystem` has its own light and dark colours and uses two fonts: Unbounded for titles and numbers, and Outfit for other text. Their licenses are in `core/designsystem/licenses`. The list uses two columns when there is room for them, such as in landscape.

## Edge cases

| Case | What happens |
| --- | --- |
| No internet, timeout, server error or unreadable answer | A message for that error, with a "Try again" button when there is no saved data |
| A refresh fails while data is shown | The data stays, with a note that it may be out of date |
| The app starts without internet | The saved vehicles are shown |
| A vehicle is offline | Its last known readings and their time are shown, with a note |
| Readings are missing or impossible, such as 140% battery | "No data" is shown instead of a wrong value |
| Vehicles without an id, or with the same id twice | They are skipped |
| Refresh is tapped twice | Only one request is sent |

To try a failure, change `MockScenario.Normal` in `core/network/.../di/NetworkModule.kt` to another scenario, such as `NoInternet`, `Timeout` or `EmptyList`. Airplane mode has no effect, because the mock API runs inside the app.

## Tests

Unit tests cover the ViewModels, repository, use case, mapping, API error handling and navigation. Instrumented tests cover the database queries.

## Assumptions and limitations

- The data comes from a mock API inside the app, so no server is needed. The API format and sample vehicles are my own.
- Data is refreshed when a screen opens or when the user refreshes it. There are no live background updates.
- Distances are in kilometres, and the text is in English.
- UI tests are not included.
