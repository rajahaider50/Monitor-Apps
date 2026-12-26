# WTMP V2 — PROJECT.md

**Product:** WTMP V2 — Private Device Activity  
**Platform:** Native Android 12+ (`minSdk = 31`, `compileSdk = 37`, `targetSdk = 37`)  
**Namespace:** `com.example` (kept stable for generated R class & existing directories)  
**Application ID:** `com.aistudio.wtmpv2.qkrxmv`  
**Version:** `1.0.0` (`versionCode = 1`)  
**Mode:** Strictly local-first, offline-only, owner-controlled, zero covert surveillance.

---

## Approved Defaults
- `minSdk = 31` (Android 12+)
- App Lock: Android `BiometricPrompt` + Device Credential only (no plaintext or custom stored PIN)
- Screen Recording: Video-only MVP (no `RECORD_AUDIO` permission)
- Camera Capture: Photo-only MVP with visible preview + review screen
- Unused cloud/AI/network dependencies commented out in `app/build.gradle.kts`
- Package visibility: narrow `<queries>` (`ACTION_MAIN` + `CATEGORY_LAUNCHER`), no `QUERY_ALL_PACKAGES`
- Backup: `android:allowBackup="false"` with explicit exclusions in `backup_rules.xml` and `data_extraction_rules.xml`

---

## 10-Phase Master Plan
1. **Phase 1 — Foundation, Cleanup & Adaptive Icon** (Done)
2. **Phase 2 — Design System & Reusable UI Components** (Done)
3. **Phase 3 — Local Data Layer (Room + DataStore + Keystore/FileProvider)** (Done)
4. **Phase 4 — Navigation, Onboarding & 5-Tab App Shell** (Done)
5. **Phase 5 — Installed Apps Catalogue (`Apps` & `App Details`)** (Done)
6. **Phase 6 — Usage Reports, Security Events & Home Dashboard** (Done)
7. **Phase 7 — CameraX Capture (`Camera` & `Camera Review`)** (Done)
8. **Phase 8 — Screen Capture (`MediaProjection` + Foreground Service)** (Done)
9. **Phase 9 — Media Library, Playback (`Media3`) & Storage Manager** (Next)
10. **Phase 10 — Privacy Center, App Lock, Settings, Final QA & `WTMP-V2.apk`**

---

## Design Tokens (Doc 02)

### Dark Theme (Default)
- `background`: `#0B0F14`
- `surface`: `#121923`
- `surfaceElevated`: `#1A2430`
- `surfaceVariant`: `#202B38`
- `primary`: `#70A7FF`
- `primaryContainer`: `#203B61`
- `secondary`: `#8DD9C5`
- `textPrimary`: `#F3F6FA`
- `textSecondary`: `#AAB6C5`
- `outline`: `#344252`
- `success`: `#55B889`
- `warning`: `#E9B45B`
- `error`: `#F07878`

### Light Theme
- `background`: `#F5F7FA`
- `surface`: `#FFFFFF`
- `surfaceElevated`: `#FFFFFF`
- `surfaceVariant`: `#EAF0F6`
- `primary`: `#245FA8`
- `primaryContainer`: `#DCEBFF`
- `secondary`: `#267B68`
- `textPrimary`: `#17212D`
- `textSecondary`: `#536273`
- `outline`: `#D2DBE5`
- `success`: `#217A50`
- `warning`: `#94600C`
- `error`: `#B3261E`

---

## Done
- Deeply reviewed all 6 WTMP V2 `.md` specification files and inspected build environment.
- **Phase 1:** App metadata, `minSdk = 31`, backup exclusions, adaptive + monochrome launcher icon, unused deps commented out.
- **Phase 2:** Doc 02 semantic theme (`Color`, `Type`, `Shape`, `WtmpTheme`), `WtmpIcons`, and all 19 reusable Compose components.
- **Phase 3:**
  - Enabled `datastore-preferences` and `navigation-compose`.
  - Created `WtmpFormatters`, `PermissionStatus` / `PermissionKey` / `AndroidPermissionChecker` / `WtmpSettingsIntents`, `KeystoreCrypto` (AES-256-GCM), `LocalStoragePaths` (traversal-safe) + `file_paths.xml` + non-exported `FileProvider` in `AndroidManifest.xml`.
  - Created Room entities (`InstalledAppEntity`, `UsageSummaryEntity`, `SecurityEventEntity`, `MediaItemEntity`, `PermissionStateEntity`), reactive DAOs, `WtmpDatabase` (no silent destructive migration), `WtmpPreferencesDataStore`, all 6 repositories, and manual `AppContainer` wired in `WtmpApplication`.
- **Phase 4:**
  - Created `WtmpRoutes` covering all 28 Doc 03 routes with safe URI encoding.
  - Created `MainViewModel` (`StateFlow<WtmpAppUiState>` from real Room/DataStore repositories + `ON_RESUME` permission refresh).
  - Built `Splash`, `OnboardingWelcome`, `OnboardingPrivacy`, `OnboardingCapabilities`, `Home`, `Apps`, `Activity`, `Media`, `Settings`, `AppearanceSettings`, `PrivacyCenter`, `PermissionDetails`, `SecurityEvents`, `EventDetails`, `StorageManager`, `DataManagement`, `About`, `PrivacyPolicy`, plus honest Phase 5–10 destination shells in `WtmpApp`.
  - Added real JVM & Robolectric tests (`WtmpFormattersTest`, `WtmpDataLayerTest`, `WtmpNavigationAndUiTest`).
  - Verified build (`compile_applet` succeeded) and tests (`./gradlew :app:testDebugUnitTest`: 16/16 passed).
- **Phase 5 — Installed Apps Catalogue:**
  - Added narrow `<queries>` (`ACTION_MAIN` + `CATEGORY_LAUNCHER`) and optional `PACKAGE_USAGE_STATS` permission (`tools:ignore="ProtectedPermissions"`) in `AndroidManifest.xml` without `QUERY_ALL_PACKAGES`.
  - Created `AndroidInstalledAppsSource` (API 33+ `ResolveInfoFlags` / `PackageInfoFlags`, off-main-thread scanning, metadata & safe launch intent lookup) and `AppIconImage` with bounded off-main-thread `LruCache`.
  - Updated `AppRepository.replaceSnapshot` to preserve earlier `firstSeenAt` timestamps across rescans.
  - Built real `AppsTabScreen` (search bar, `All`/`User apps`/`System`/`Recently used` filter chips, `Filter & Sort` modal sheet, manual refresh, honest empty/error/loading states) and `AppDetailsScreen` (metadata, usage summary, copy package name, open Android App Info, open app when launchable).
- **Phase 6 — Usage Reports & Home Dashboard:**
  - Created `UsageAggregator` (pure JVM day-windowing, duplicate merging, zero/out-of-range filtering, daily buckets) and `AndroidUsageStatsSource` strictly gated by `PermissionChecker`.
  - Built real `ActivityTabScreen` (range selector `Today`/`7 days`/`30 days`, OS-reported summary card, accessible `Canvas` bar chart with `Chart`/`List` toggle, per-app ranked breakdown with relative bars, honest denied/empty/error states), `UsageDetailsScreen`, and `UsageSettingsScreen`.
  - Connected real live `Top apps` preview on `HomeScreen` (shown only when Usage Access is granted and OS data exists) and non-blocking usage refresh in `MainViewModel.init`.
  - Added `WtmpUsageAggregatorTest`, `WtmpAppsAndUsageIntegrationTest`, and `WtmpActivityUiTest`, plus updated `WtmpNavigationAndUiTest` for live Phase 5/6 flows.
  - Verified build (`compile_applet` succeeded) and full test suite (`./gradlew :app:testDebugUnitTest`: 24/24 passed).
- **Phase 7 — CameraX Capture (`Camera` & `Camera Review`):**
  - Enabled CameraX 1.5.0 deps (`camera-camera2`, `camera-core`, `camera-lifecycle`, `camera-view`) and declared `CAMERA` + optional `android.hardware.camera.any` (`required="false"`).
  - Created `CameraDraftStore` (opaque capture IDs, real JPEG bounds reading, bounded EXIF-aware bitmap decoding, safe commit/discard in private app storage).
  - Built `CameraCaptureScreen` (runtime permission flow, visible `PreviewView` bound strictly to Compose lifecycle, shutter button, lens switch when both lenses exist, honest no-camera/denied/error states) and `CameraReviewScreen` (Save to Media + Security Event, Retake, confirmed Delete).
- **Phase 8 — Screen Capture (`MediaProjection` + Foreground Service):**
  - Declared `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`, `POST_NOTIFICATIONS`, and non-exported `ScreenRecordingService` (`foregroundServiceType="mediaProjection"`). Zero `RECORD_AUDIO` permission (video-only MVP).
  - Created `ScreenCaptureState` machine, `ScreenCaptureSpecs` (even H.264 dimensions capped at 1280px, 25 MB storage safety check, max file size cap), and `ScreenCaptureSessionManager`.
  - Built Android 14+ compliant `ScreenRecordingService` (`startForeground` before `getMediaProjection`, `MediaProjection.Callback.onStop()`, ongoing notification with `Stop` action, `MediaRecorder` H.264 MP4, Room + Security Event persistence, corrupt-file cleanup).
  - Built `ScreenCaptureIntroScreen` (disclosures, `POST_NOTIFICATIONS` request, `StatFs` check, real `createScreenCaptureIntent()` launcher) and `ScreenCaptureSessionScreen` (live elapsed clock, Stop button, Completed summary, Error/Retry state). Wired live capture status into `HomeScreen`.
  - Added `WtmpCaptureSpecsTest`, `WtmpCaptureIntegrationTest`, and `WtmpCaptureUiTest`. Verified build (`compile_applet` succeeded) and full suite (`./gradlew :app:testDebugUnitTest`: **36/36 passed, 0 failed, 0 skipped, 0 errors**).

## Pending
- Phases 9 and 10 (`Media3` playback/library/export, `BiometricPrompt` App Lock, final QA, and `WTMP-V2.apk`).

## Bugs & Known Limitations
- **Resolved from Phase 1:** Temporary inline hex colors in `MainActivity.kt` replaced with centralized `WtmpTheme` tokens.
- **Resolved in Phase 3 & 4:** Fixed `PermissionStatus.kt` `MODE_DEFAULT` fallback check for `OPSTR_GET_USAGE_STATS` and updated `WtmpNavigationAndUiTest.kt` to deny usage access via `RuleChain` prior to `MainActivity` launch.
- **Resolved in Phase 5 & 6:** Moved `refreshUsageInternal()` after `initializedFlow.value = true` so Splash never blocks on `UsageStatsManager`; added `@VisibleForTesting WtmpDatabase.resetForTesting()` and DataStore cleanup between Robolectric UI test classes to guarantee full test isolation.
- **Non-fatal warnings:** `AppOpsManager.unsafeCheckOpNoThrow` deprecation warning in `PermissionStatus.kt` and `createAndroidComposeRule`/`createComposeRule` v2 deprecation warnings in Compose UI tests (tracked for Phase 10 cleanup).
- **Environment limit:** No emulator or `adb` is available in this workspace; real-device hardware/OS tests (CameraX live viewfinder/shutter, MediaProjection system prompt + ongoing notification + DRM/FLAG_SECURE behavior, Usage Access return, TalkBack) must be run on a physical Android 12+ phone.
- **Spec asset check note:** `01-WTMP-V2-Complete-Features-and-Ideas_e02ac75e.md` was listed on disk by `list_dir` and reviewed from the prompt text after `view_file` returned a path-not-found error on disk.
