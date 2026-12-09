<div align="center">

# Instant Mechanic

**Discover nearby garages, queue service requests offline, and connect with a mechanic over live video.**

An offline-first Android app built to explore production concerns: durable local data, background sync, real-time communication, modular architecture, and measurable performance.

<br>

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Hilt](https://img.shields.io/badge/Hilt-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-FF6F00?style=for-the-badge&logo=sqlite&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Agora](https://img.shields.io/badge/Agora%20RTC-099DFD?style=for-the-badge&logo=webrtc&logoColor=white)

![Min SDK](https://img.shields.io/badge/min%20SDK-26-3DDC84?style=flat-square)
![Architecture](https://img.shields.io/badge/architecture-MVVM%20%2B%20Clean-blue?style=flat-square)
![Modules](https://img.shields.io/badge/modules-app%20%7C%20data%20%7C%20domain-lightgrey?style=flat-square)
![Tests](https://img.shields.io/badge/tests-JUnit%20%2B%20MockK-success?style=flat-square)

</div>

---

<div align="center">

### At a glance

| 📦 APK size | ⚡ Time to full display | 🧱 Architecture | 📴 Offline support |
|:---:|:---:|:---:|:---:|
| **155 MB → 69 MB** | **3,701 ms → 3,423 ms** | **3 Gradle modules** | **Browse + submit** |
| 55.5% smaller | 7.5% faster | Android-free domain | Queued and auto-retried |

</div>

---

## Demo

<div align="center">

<!-- Replace DEMO_VIDEO_URL with the GitHub-hosted video URL -->

https://github.com/user-attachments/assets/03c49695-fc52-4c10-b7e9-887d6479d9ce

<sub>Search and filtering, offline service requests, and Agora video consultation.</sub>

</div>

---

## Screenshots

<div align="center">

| Home | Mechanic details | Service request |
|:---:|:---:|:---:|
| <img src="https://github.com/user-attachments/assets/bd95158a-a548-4aaa-a864-f977e805aa81" width="230" alt="Home screen" /> | <img src="https://github.com/user-attachments/assets/4ef2859c-6956-4e29-a9f8-b50272541209" width="230" alt="Mechanic details" /> | <img src="https://github.com/user-attachments/assets/8cb11ccc-d9ce-4c30-97cf-e22ad123193f" width="230" alt="Service request form" /> |
| Nearby garages and consultation | Ratings, hours, status, and services | Validated request form |

| Success | Offline state | Missing data |
|:---:|:---:|:---:|
| <img src="https://github.com/user-attachments/assets/62ea3c91-6552-447e-9242-0ba4a3ca835c" width="230" alt="Request success confirmation" /> | <img src="https://github.com/user-attachments/assets/95e39a4b-0ffd-4042-b530-a7ce074d178a" width="230" alt="Offline cached-data state" /> | <img src="https://github.com/user-attachments/assets/61d206e6-aac3-47e6-ade4-95f1d6d05ee2" width="230" alt="Graceful missing-data handling" /> |
| Submission confirmation | Cached data survives failed refresh | Graceful handling of partial records |

<!-- Replace the three URLs below after uploading the screenshots to GitHub -->

| Search and filters | Video preview | Live consultation |
|:---:|:---:|:---:|
| <img src="https://github.com/user-attachments/assets/fce993a3-dc69-4651-a7f5-f84aa2c0b541" width="230" alt="Mechanic search and filters" /> | <img src="https://github.com/user-attachments/assets/96d90fb3-9445-4075-9daa-15e02d6bd332" width="230" alt="Video consultation preview" /> | <img src="https://github.com/user-attachments/assets/2aedbc89-3565-4879-8dcc-bd5369b369bd" width="230" alt="Live Agora video consultation" /> |
| Search by garage or service | Preview your camera before joining | Video and audio call controls |

</div>

---

## Features

### 🔎 Garage discovery

- Search mechanics by garage name or offered service
- Switch between **Nearby** and **Open Now**
- Mechanics ordered using backend-provided distance
- Pull to refresh while retaining cached data
- Service chips with category-specific icons
- Dynamically calculated open and closed status

### 📴 Offline-first experience

- Room database acts as the local source of truth
- Cached mechanic listings remain available without connectivity
- Network refreshes update the local cache
- Existing content stays visible when a refresh fails

### 🔧 Service requests

- Submit service requests while online or offline
- Requests are saved locally before remote submission
- Pending requests retry automatically when connectivity returns
- Sync status is retained in Room
- Form validation and clear success or error states

### 📹 Video consultation

- One-to-one video consultation powered by Agora RTC
- Local camera preview and remote participant rendering
- Microphone and camera controls
- Front and rear camera switching
- Join, leave, error, and remote-user lifecycle handling

---

## Architecture

The app follows MVVM and Clean Architecture across three Gradle modules:

| Module | Responsibility |
|:---|:---|
| **`app`** | Compose UI, navigation, ViewModels, dependency injection, Agora integration, and WorkManager workers |
| **`data`** | Room, Firebase, Retrofit, DTOs, mappers, data sources, and repository implementations |
| **`domain`** | Platform-independent models and repository contracts |

> [!NOTE]
> The `domain` module has no dependency on Android, Room, Retrofit, Firebase, or Jetpack Compose.

```mermaid
flowchart TD
    UI["Compose UI"] --> VM["ViewModels and StateFlow"]
    VM --> Contracts["Domain repository contracts"]
    Contracts --> Repositories["Data repositories"]
    Repositories --> Room[("Room database")]
    Repositories --> Remote["Firebase remote data"]
    Worker["WorkManager sync"] --> Repositories

    classDef ui fill:#4285F4,stroke:#1a1a1a,color:#fff
    classDef domain fill:#7F52FF,stroke:#1a1a1a,color:#fff
    classDef data fill:#FF6F00,stroke:#1a1a1a,color:#fff

    class UI,VM ui
    class Contracts domain
    class Repositories,Room,Remote,Worker data
```

---

## Offline-first behavior

### Mechanic listings

Room is the local source of truth. The UI observes database changes as a `Flow`, while network refreshes fetch the latest mechanic data from Firebase through Retrofit and update the cache.

If a refresh fails, previously cached mechanics remain visible and the UI communicates that saved data is being displayed.

### Service requests

A service request is stored locally before remote submission is attempted. Failed requests remain queued with their current sync status.

A network-constrained WorkManager job retries pending requests when connectivity becomes available.

---

## Video consultation

Agora RTC powers the video consultation flow:

- Local camera preview
- Remote participant video rendering
- Microphone and camera toggles
- Front and rear camera switching
- Remote-user join and leave events
- Error-state handling
- RTC engine cleanup when the call ViewModel is cleared

> [!WARNING]
> The current implementation uses a fixed demonstration channel and temporary Agora token. A production version would generate tokens through a secure backend and include mechanic discovery, availability, and call signaling.

---

## Performance

### APK size reduction

| Configuration | Release APK size |
|:---|---:|
| Full Agora SDK without release optimization | 155 MB |
| **Agora Lite SDK with R8** | **69 MB** |

The release APK was reduced by approximately **55.5%** by migrating from the full Agora package to the Lite SDK and enabling R8 code and resource shrinking.

### Startup optimization

Startup was compared against a deliberately eager implementation that opened Room synchronously and initialized Firebase, Agora, WorkManager-related dependencies, and service-request dependencies during application launch.

| Implementation | Median time to full display |
|:---|---:|
| Eager initialization | 3,701 ms |
| **Deferred initialization** | **3,423 ms** |

Deferred feature initialization improved median time to full display by approximately **278 ms**, or **7.5%**.

<details>
<summary><b>Measurement methodology</b></summary>

<br>

- 10 process-cold launches per implementation
- Same physical Android device
- Same persisted application data
- Same debug build configuration
- Same branded splash-screen duration
- App launched through ADB using `am start -S`
- Meaningful UI completion reported using Compose `ReportDrawnWhen`

Absolute startup timings depend on the device and build configuration. The percentage represents the controlled comparison performed on the same test device.

</details>

---

## Tech stack

| Area | Technologies |
|:---|:---|
| **Language** | Kotlin, Coroutines |
| **UI** | Jetpack Compose, Material Design, Navigation Compose |
| **Architecture** | MVVM, Clean Architecture, StateFlow |
| **Dependency injection** | Hilt with KSP |
| **Persistence** | Room |
| **Background work** | WorkManager |
| **Networking** | Retrofit, Gson, Firebase Realtime Database |
| **Real-time communication** | Agora RTC |
| **Testing** | JUnit, MockK, kotlinx-coroutines-test |
| **Build optimization** | R8, Agora Lite SDK |

---

## Testing

Unit tests cover:

- Mechanic DTO-to-domain mapping
- Service-request entity and DTO mapping
- Repository submission outcomes
- Successful online submission
- Offline request queuing
- Pending-request synchronization and retry behavior

---

## Setup

<details open>
<summary><b>Requirements</b></summary>

<br>

- Android Studio with JDK 11 support
- Android SDK 26 or newer
- Firebase Android configuration
- Agora project credentials

</details>

<details>
<summary><b>Configuration steps</b></summary>

<br>

**1.** Clone the repository and open it in Android Studio.

```bash
git clone https://github.com/shubhh00/InstantMechanic.git
```

**2.** Add your Firebase `google-services.json` file under the `androidApp/` directory.

**3.** Add the following values to the root `local.properties` file:

```properties
AGORA_APP_ID=your_agora_app_id
AGORA_RTC_UID=1001
AGORA_TEMP_TOKEN=your_temporary_token
```

**4.** Sync Gradle and run the `app` configuration on an emulator or physical Android device.

> [!IMPORTANT]
> `local.properties` must not be committed. Agora temporary tokens expire and should be replaced with server-generated tokens in a production application.

</details>

---

## Current limitations

| Area | Current implementation |
|:---|:---|
| **Nearby sorting** | Uses distance values supplied by Firebase rather than live device GPS |
| **Video matching** | Uses a shared demonstration channel without mechanic assignment or production signaling |
| **Agora authentication** | Uses a temporary development token rather than tokens issued by a secure backend |
| **Backend** | Firebase is configured as a development data source rather than a production deployment |

---

## Migration Notes

The app is being migrated to Kotlin Multiplatform with Compose Multiplatform so it can run on Android and iOS. The last Android-only version is tagged `v2-android`.

**Status: phase 6 of 8 (iOS).** The screens, ViewModels, navigation and theme are shared code in `composeApp`, on top of the shared `domain` and `data`. `androidApp` is the Android app, and `iosApp` now runs the same shared app on iOS.

| Module | Role |
|:---|:---|
| **`domain`** | Shared models, repository contracts and opening-hours logic |
| **`data`** | Shared networking (Ktor), database (Room) and repositories, wired with Koin |
| **`composeApp`** | Shared screens, ViewModels and navigation, plus interfaces for platform services |
| **`androidApp`** | The Android app: start-up, video calls (Agora), background sync (WorkManager) and Firebase |
| **`iosApp`** | Xcode project with the generated Swift entry point only; the screens come from `composeApp` |
| **`build-logic`** | Gradle convention plugins shared by the modules |

Decisions so far:

- **The Android app is a separate module** because AGP 9 doesn't support the Android application plugin in a multiplatform module.
- **Kotlin is on 2.4.21** because it officially supports this project's AGP and Gradle versions, and the current Compose Multiplatform iOS libraries need Kotlin 2.4.
- **`androidApp` keeps the application ID `com.app.instantmechanic`**, so it installs as an update over the old app and keeps its saved data.
- **Opening hours use `kotlinx-datetime` instead of `java.time`**, which doesn't exist on iOS. AM and PM are now always written in English capitals instead of following the phone's language.
- **Service requests are sent over Firebase's REST API instead of the Firebase Database SDK**, which has no shared Kotlin version. Each upload is a `PUT` to the request's own ID, so retrying can't create duplicates.
- **The Room schema is unchanged**, so existing installs keep their data without a migration. Both platforms use the same bundled SQLite, which makes the Android app slightly larger.
- **The shared UI reaches Android-only features through small interfaces**: `SyncScheduler` (WorkManager), `AnalyticsTracker` (Firebase Analytics), `CrashReporter` (Crashlytics) and `FeatureFlags` (Remote Config). Remote Config is now fetched once per app start instead of every time the list opens.
- **Video calls stay in the Android app** because they use the Agora Android SDK. `App()` takes the call screen as an optional parameter and hides the video card without it.
- **Navigation uses type-safe routes** instead of text patterns, so IDs no longer need manual encoding.
- **Coil was removed** because the app doesn't load any images from the network.
- **Koin replaced Hilt everywhere**, because Hilt only works on Android. The sync worker is created by Koin's WorkManager factory.

Bugs fixed in phase 4, after the code was moved:

- **Opening hours:** missing or invalid hours crashed the list and now show "Hours unavailable". Overnight and 24-hour garages are no longer always closed.
- **Service requests:** leaving during an upload no longer strands the request, and failures now reach Crashlytics. Numbers with `+91` or a leading `0` are read correctly. Garages without listed services offer "General inspection".
- **Navigation:** a double tap on Back no longer leaves a blank screen, links that start the app always open the garage, and "Mechanic not found" has a Back button.
- **Screens:** the details screen scrolls, and the request form survives rotation and the app being closed in the background. Content and icons no longer clash with the status bar.
- **Messages:** server errors are no longer reported as being offline.

Bugs fixed in phase 5, after the Android code was moved:

- **Video calls:** "Try again" now sets up Agora again and leaves the failed call first, so it can actually reconnect. The screen stays on during a call. The Connect button and the call controls no longer sit under the navigation bar, and the Connect button stays on screen in landscape.
- **Service requests:** a new request no longer waits behind an old request's retry delay, which could last hours.
- **Privacy:** the database with customers' names and phone numbers is left out of Android backups and device transfers.
- **Links:** a link or notification that opened the app no longer opens its garage again after Android closes the app in the background.

What iOS doesn't have yet, and why:

- **Background sync:** saved requests are sent while the app is open, one sync at a time. Sending them in the background needs `BGTaskScheduler`.
- **Analytics and crash reporting:** the Firebase iOS SDK needs CocoaPods or Swift Package Manager, which this project doesn't use. Analytics does nothing on iOS, and errors are printed to the log.
- **Video calls:** they use the Agora Android SDK, so the video card is hidden on iOS.
- **Deep links and notifications** aren't connected on iOS.

How iOS is tested without a Mac: CI runs the shared tests and UI tests on the iOS simulator. The UI tests start the real app on fake data and go through the list, search, filters, the details screen and sending a request. CI then launches the app in light and dark mode and uploads screenshots, plus an unsigned `.ipa` that can be installed on an iPhone with Sideloadly.

Known and not fixed: **every video call joins the same demo channel** (`instant_mechanic_consultation`) with a temporary token from `local.properties`. A real version needs a server that gives each consultation its own channel and token.

The Realtime Database rules must allow public reads of `/mechanics` and writes to `/serviceRequests/$id`. Keep `/serviceRequests` unreadable, because it holds customer names and phone numbers.

---

<div align="center">

<sub>Built to explore production Android concerns end to end: modular architecture, offline resilience, real-time communication, and measurable performance.</sub>

</div>
