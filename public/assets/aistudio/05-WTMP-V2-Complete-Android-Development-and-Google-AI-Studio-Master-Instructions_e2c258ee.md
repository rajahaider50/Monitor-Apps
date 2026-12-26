# WTMP V2 — Complete Android Development & Google AI Studio Master Instructions
**File:** 05  
**Document type:** Master development brief / implementation playbook  
**Platform:** Native Android 12+  
**Preferred stack:** Kotlin, Jetpack Compose, Material 3, Room, DataStore  
**Project mode:** Local-first, offline-capable, transparent and permission-based  
**Primary build workspace:** Google AI Studio, subject to its actual Android project/build capabilities

---

# PART A — MASTER PROJECT BRIEF

## 1. Project identity

**Product name:** WTMP V2  
**Application type:** Native Android utility for viewing permitted device-activity information and managing user-created media.  
**Minimum supported Android version:** Android 12 (API 31), unless the project owner explicitly changes this after a compatibility review.  
**Architecture:** Native Android application.  
**Data policy:** Local-first. No account, remote backend, cloud upload, analytics SDK, advertising SDK, or remote data collection is required for the core app.

WTMP V2 must be a genuine Android application. Do not create a website, PWA, HTML mockup, or WebView wrapper as a substitute for the native app.

## 2. Product goal

Build a polished Android app that helps the device owner:
- View a catalogue of applications Android makes visible to the app.
- Review usage-duration information where the user has granted Usage Access.
- View a limited, accurately described activity summary.
- Capture photos through a visible, user-operated camera screen.
- Start screen recording only after the Android system consent flow.
- Browse, play, export, and delete media created or imported by the user.
- Review permissions and privacy settings.
- Protect the app's own screens with an optional local app lock.

The app must clearly distinguish information it can verify from information Android does not expose to ordinary apps.

## 3. Non-negotiable safety and privacy boundaries

Implement only transparent, user-controlled features.

### Allowed implementation
- Read installed application labels and launcher icons through Android PackageManager, subject to package visibility restrictions.
- Read usage statistics through `UsageStatsManager` only after the user manually enables Usage Access in Android Settings.
- Show usage duration and supported usage summaries with clear data-source and freshness labels.
- Open a visible CameraX screen after camera permission is granted.
- Capture an image only after the user presses the capture control.
- Start screen capture only after the user explicitly taps Start and accepts Android's MediaProjection consent prompt.
- Keep the required foreground service and system notification visible for an active screen-recording session.
- Store media locally and let the user manage it.
- Encrypt sensitive app-private data using Android Keystore-backed keys where appropriate.
- Provide clear permission explanations and revocation guidance.

### Prohibited implementation
Do not implement:
- Hidden, silent, or covert camera capture.
- Automatic photo capture on unlock, app launch, or another person's activity.
- Silent or background screen recording.
- Recording without the Android MediaProjection consent prompt.
- Hiding, suppressing, or imitating Android's required recording notification or privacy indicators.
- Accessibility Service monitoring, keylogging, password capture, or reading private content from other apps.
- Bypassing Android permission prompts, package visibility restrictions, lock screens, or system security.
- Secret uploads, remote access, stealth mode, or hidden persistence.
- Capturing messages, passwords, private screens, or data from other applications.
- Claims that the app can reliably observe every device unlock, lock, app launch, or user action.

If a requested feature conflicts with these boundaries or Android platform rules, do not implement it. Explain the limitation and provide the nearest transparent, user-controlled alternative.

---

# PART B — USE FILES 01–04 AS THE SOURCE OF TRUTH

## 4. Required project documents

Provide these documents to Google AI Studio as project context:

1. `01-WTMP-V2-Complete-Features-and-Ideas.md`
2. `02-WTMP-V2-Premium-UI-UX-Design-Master-Guide.md`
3. `03-WTMP-V2-Complete-Screens-and-Navigation-Sequence.md`
4. `04-WTMP-V2-Real-Icons-and-Assets-Master-Guide.md`

Treat these documents as one coordinated specification.

### Conflict-resolution order
If instructions conflict:
1. Android platform requirements, privacy, security, and safety boundaries in this File 05 take priority.
2. File 01 controls product scope and feature requirements.
3. File 03 controls screen routes and navigation behavior.
4. File 02 controls visual design and UI behavior.
5. File 04 controls icon and asset implementation.

Do not silently remove a requirement. Report contradictions and propose a safe resolution before changing product behavior.

## 5. Before writing code

First inspect the environment and report:
- Whether Google AI Studio can create and edit a real Android Gradle project in the current workspace.
- Whether it can run Gradle and Android SDK build tools.
- Which Android SDK platforms and build tools are installed.
- Whether a connected emulator/device is available.
- Whether APK output can be produced and verified.
- The current project tree, if a project already exists.

Do not assume Google AI Studio has Android Studio's local build capabilities. Do not invent a build result. If APK compilation is not available in the environment, generate the complete source project and clearly state that an external Android build environment is required.

Do not claim that an APK exists until the build succeeds and the actual file is verified.

---

# PART C — TECHNICAL ARCHITECTURE

## 6. Recommended technology stack

Use stable versions that are mutually compatible at implementation time. Do not choose arbitrary versions without checking compatibility.

| Layer | Preferred technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Design system | Material 3 |
| Navigation | Navigation Compose |
| Architecture | MVVM with repositories and use cases where useful |
| Local relational data | Room |
| Small preferences | DataStore |
| Camera | CameraX |
| Video playback | AndroidX Media3 |
| Background work | WorkManager, only for deferrable work |
| Screen capture | MediaProjection with required foreground service |
| App usage | UsageStatsManager |
| Encryption | Android Keystore-backed cryptographic keys |
| Dependency injection | Manual DI initially; add Hilt only if complexity justifies it |
| Testing | JUnit, AndroidX Test, Compose UI tests |

Avoid adding dependencies that are unnecessary for the product.

## 7. Suggested package structure

Use the actual application namespace selected for the project. Keep package names consistent across Gradle, manifest, Kotlin files, and tests.

```text
app/
  src/
    main/
      AndroidManifest.xml
      java/<namespace>/
        WtmpApplication.kt
        MainActivity.kt
        core/
          common/
          permissions/
          security/
          database/
          navigation/
          designsystem/
        data/
          local/
          repository/
          mapper/
        domain/
          model/
          repository/
          usecase/
        feature/
          onboarding/
          home/
          apps/
          activity/
          media/
          camera/
          screenrecording/
          privacy/
          settings/
        service/
          ScreenRecordingService.kt
        receiver/
          MediaPackageChangeReceiver.kt
      res/
        drawable/
        mipmap-anydpi-v26/
        values/
    test/
    androidTest/
```

Keep UI code out of database and platform service classes. Keep Android framework access behind small, testable interfaces where practical.

## 8. Architecture rules

- Compose screens render state and send user actions to ViewModels.
- ViewModels expose immutable UI state, preferably with `StateFlow`.
- Repositories own data access and coordinate local sources.
- Use cases represent meaningful operations, not trivial wrappers.
- Room stores structured app-owned data.
- DataStore stores small preferences such as theme and onboarding completion.
- Never block the main thread with disk, package enumeration, media decoding, or expensive calculations.
- Handle cancellation and lifecycle correctly.
- Use stable keys in lazy lists.
- Keep permission checks close to the feature that requires them.
- Re-check permission state when returning from Android Settings.
- Avoid broad exception swallowing. Log useful diagnostic information without recording private content.

---

# PART D — ANDROID VERSION AND PERMISSION STRATEGY

## 9. Android 12+ compatibility

Set `minSdk` to API 31 for the initial release unless the project owner approves a different target after testing.

Choose a current stable `compileSdk` and `targetSdk` supported by the build environment and applicable Google Play requirements. Do not confuse `minSdk`, `compileSdk`, and `targetSdk`.

For every platform feature:
- Check the runtime Android version.
- Check whether the API exists.
- Check permission and user-consent requirements.
- Handle unavailable or restricted behavior gracefully.
- Do not report a feature as supported until it has been tested on the relevant OS version.

## 10. Permission design

Request permissions just in time, when the user opens the feature that needs them. Do not request every permission during first launch.

Create a central permission explanation component, but let each feature initiate its own relevant permission flow.

### Usage Access
- Explain what usage-duration information is used for.
- Provide a button that opens the appropriate Android Usage Access settings page.
- The user must enable access manually.
- Re-check access when the app resumes.
- If access is not granted, show an explanatory empty state.
- Do not use Accessibility Service as a substitute.

### Camera
- Request camera permission only when the user enters the camera feature.
- Show a visible camera preview and capture button.
- Handle denial and permanent denial with a clear explanation.
- Do not capture without an explicit user action.

### Microphone
- Request microphone permission only if the user chooses an audio-recording mode.
- If audio is not part of the current feature, do not request microphone permission.
- Explain audio capture separately from screen capture.
- Respect Android's microphone privacy controls.

### Notifications
- Request notification permission when needed by the app's foreground service or user-facing notification behavior, according to Android version requirements.
- Explain why the notification is required.
- Do not hide or suppress required recording notifications.

### Media and storage
- Use Android's Storage Access Framework and MediaStore where appropriate.
- Prefer app-specific storage for private app data.
- Avoid broad storage permissions.
- Use the system Photo Picker for user-selected media where suitable.
- Follow scoped storage rules.

## 11. Permission status model

Represent permission state with explicit values such as:
- `GRANTED`
- `NOT_GRANTED`
- `LIMITED`
- `NOT_REQUIRED`
- `UNAVAILABLE`
- `UNKNOWN`

Do not map an exception, missing API, or unsupported feature to `GRANTED`.

The UI must state when a permission or data source is unavailable and offer a relevant Settings action when possible.

---

# PART E — FEATURE IMPLEMENTATION CONTRACTS

## 12. Installed applications

Implement:
- Query apps visible under Android package visibility rules.
- Display the label and real launcher icon when available.
- Display package name only in a secondary details view.
- Support search and sorting.
- Handle apps without launch intents or icons.
- Distinguish app categories only when reliable metadata is available.

Do not claim to list every installed package if Android visibility restrictions prevent that.

## 13. Usage and activity summary

Use `UsageStatsManager` for supported usage statistics after the user grants Usage Access.

Requirements:
- Explain that Android controls the availability and granularity of these records.
- Show the date range and last refresh time.
- Handle empty, delayed, partial, and unavailable data.
- Avoid presenting estimates as exact events.
- Do not claim a complete unlock/lock log or complete history of every action.
- Do not attempt to reconstruct private in-app activity.

Use accurate labels such as “App usage duration” or “Available activity summary” rather than “Complete phone surveillance history”.

## 14. Camera

Use CameraX for a visible in-app camera experience.

Requirements:
- Show camera preview.
- Let the user switch front/rear camera only when supported.
- Provide a clear capture button.
- Show capture feedback.
- Save only after user-initiated capture.
- Handle permission denial, camera unavailable, storage failure, and lifecycle changes.
- Do not promise simultaneous front and rear camera capture; device support varies.
- Do not run the camera secretly in the background.

## 15. Screen recording

Use Android MediaProjection.

Required flow:
1. User opens the screen-recording screen.
2. App explains what will be captured and where the recording will be stored.
3. User presses Start.
4. App launches Android's official MediaProjection consent flow.
5. User grants consent.
6. App starts the properly configured foreground service.
7. Required system notification remains visible.
8. UI shows the actual active state.
9. User can stop the session.
10. App finalizes and stores the recording safely.

Technical rules:
- Follow current Android MediaProjection rules for the target OS.
- Handle consent cancellation.
- Handle service startup failure and revoked projection.
- Do not reuse a projection grant outside platform rules.
- Do not hide system notification or privacy indicators.
- Do not automatically begin a new session after process restart.
- Do not claim the screen can be recorded while the user has not granted consent.

## 16. Media library

Implement a local media library for media created by the app and media the user explicitly selects or imports.

Support, as appropriate:
- Image thumbnails.
- Video thumbnails.
- Playback through Media3.
- Sorting by date and media type.
- Details such as file name, size, and duration when available.
- Export/share using Android share mechanisms.
- Delete with a confirmation step.
- Graceful handling of missing or moved files.

Do not scan unrelated private app directories or bypass scoped storage.

## 17. App lock

An optional app lock may protect WTMP V2's own screens.

Requirements:
- Use Android-supported device credential or BiometricPrompt flows where available.
- Do not collect or store the user's device PIN, password, or biometric data.
- Store only the minimum local configuration needed.
- Provide a safe recovery path that does not bypass device security.
- Explain that app lock protects this app's UI; it does not secure the entire device.

## 18. Settings and privacy centre

Include:
- Permission status overview.
- Usage Access settings shortcut.
- Camera permission status.
- Notification status where relevant.
- Storage/media explanation.
- App lock controls.
- Theme selection.
- Local data management.
- Privacy explanation.
- App version and About screen.

Provide a clear “Delete app data” or equivalent local-data reset flow only if it is implemented safely, with confirmation and an explanation of what will be removed.

---

# PART F — DATA, STORAGE, AND SECURITY

## 19. Local data policy

Core app functionality must not require an account or internet connection.

- Store structured app-owned data in Room.
- Store preferences in DataStore.
- Store private files in app-specific storage.
- Use MediaStore or the Storage Access Framework for user-visible media.
- Do not upload data to a remote server.
- Do not add analytics or advertising libraries.
- Do not include API keys or secrets in source code.
- Do not log sensitive content, media paths unnecessarily, or user activity details.

If internet permission is not required by any implemented feature, do not declare it.

## 20. Data minimization

Store only data required for a clearly described feature.

Examples:
- User preferences.
- App-created media references and metadata.
- User-created notes or labels, if included.
- Cached package labels/icons only as needed.
- Limited usage summaries where the user has enabled Usage Access.

Do not build a database intended to collect passwords, messages, keystrokes, private app content, or another person's private activity.

## 21. Encryption

Where sensitive app-private records need encryption:
- Use Android Keystore-backed keys.
- Use vetted Android cryptography APIs.
- Avoid custom encryption algorithms.
- Do not hard-code keys.
- Handle key invalidation and device credential changes.
- Explain what is encrypted and what is not.
- Do not claim all app data is encrypted if only selected fields/files are protected.

## 22. Backup and export

Default to local-only behavior. If Android Auto Backup could include sensitive app data, configure backup rules deliberately and document the choice.

For export:
- Require an explicit user action.
- Use Android share sheet or Storage Access Framework.
- Show what will be exported.
- Do not silently copy data to another app or remote destination.

---

# PART G — UI, NAVIGATION, AND ASSETS

## 23. UI implementation source

Follow:
- File 02 for visual design and reusable components.
- File 03 for routes, screen order, dialogs, and navigation.
- File 04 for real icon and asset rules.

Use Material 3 components and native Compose layouts. Do not recreate Android system permission dialogs as fake in-app screens.

### UI quality rules
- Support light and dark themes.
- Use consistent typography and spacing.
- Use meaningful empty, loading, error, and permission-denied states.
- Keep touch targets accessible.
- Support system back navigation.
- Avoid excessive animation.
- Preserve state across configuration changes where appropriate.
- Do not use emoji as interface icons.
- Do not put all content inside oversized cards.
- Do not display fake values in dashboard charts.

## 24. Data honesty in the dashboard

Every statistic must come from a real data source.

If data is unavailable:
- Show “Not available” or a clear empty state.
- Explain what permission or condition is required.
- Do not populate the UI with invented demo values in production.
- Keep sample data limited to previews, screenshots, and tests, and clearly separate it from real user data.

---

# PART H — ERROR HANDLING AND RELIABILITY

## 25. Required error states

Handle at least:
- Usage Access not granted.
- Camera permission denied.
- Camera hardware unavailable.
- MediaProjection consent cancelled.
- Screen-recording service start failure.
- Recording interrupted or projection revoked.
- Storage full or write failure.
- Media file missing or unreadable.
- Package icon unavailable.
- Package visibility restriction.
- Room migration failure.
- App process recreated during a feature.
- Unsupported Android API or device capability.

For each error:
1. Preserve app stability.
2. Show a plain-language explanation.
3. Offer a relevant next step.
4. Avoid exposing stack traces to ordinary users.
5. Record only privacy-safe diagnostic details.

---

# PART I — TESTING PLAN

## 26. Unit tests

Test:
- ViewModel state transitions.
- Repository mapping and error handling.
- Permission-state mapping.
- Usage summary formatting.
- Date-range calculations.
- Media metadata formatting.
- Settings persistence.
- Data validation.

## 27. Instrumentation and UI tests

Test:
- App launch and onboarding.
- Navigation through all main screens.
- Permission denied and granted states.
- Returning from Android Settings.
- Empty media library.
- Media playback and delete confirmation.
- Camera preview and user-triggered capture on a test device.
- MediaProjection consent cancellation and approval.
- Foreground notification visibility during a recording test.
- App lock success and failure paths.
- Light and dark theme.
- Rotation and process recreation where applicable.

Do not automate consent in a way that bypasses the Android system dialog.

## 28. Device/API test matrix

At minimum, test:
- Android 12 / API 31.
- Android 13 / API 33.
- Android 14 / API 34.
- A current Android release supported by the build environment.

Also test:
- A device with no camera or unavailable camera.
- A device with restricted package visibility.
- A device with Usage Access denied.
- Low storage conditions.
- Different screen sizes and densities.

A feature is not “supported” merely because the project compiles. Record actual test results and device/API combinations.

---

# PART J — BUILD AND APK DELIVERY

## 29. Build configuration

Before building:
- Verify Gradle wrapper and Android Gradle Plugin compatibility.
- Verify Kotlin and Compose compiler compatibility.
- Verify `minSdk`, `compileSdk`, and `targetSdk`.
- Verify manifest permissions and foreground service declarations.
- Verify all resource references.
- Verify release build configuration.
- Remove debug-only sample data from production paths.
- Do not include development secrets.

## 30. APK output requirement

The requested output filename is:

`WTMP-V2.apk`

If the environment genuinely supports an Android Gradle build:
1. Run the appropriate Gradle assemble task.
2. Confirm that the task succeeds.
3. Locate the generated APK.
4. Verify that the APK exists and is non-empty.
5. Check package/application ID and version metadata.
6. Copy the verified APK to the project root as `WTMP-V2.apk`.
7. Provide the actual file path and build result.

If the environment cannot run Android Gradle builds:
- Do not create a dummy APK.
- Do not rename a ZIP or source file to `.apk`.
- Do not claim build success.
- Deliver the complete Android source project.
- State which build tools are missing and provide the exact build command for a compatible Android development environment.

## 31. Release signing

- Do not invent or expose signing credentials.
- Do not commit keystore files or passwords to source control.
- Use a user-controlled release signing process.
- A debug APK is not a Play Store release artifact.
- Clearly label debug and release builds.
- Never claim a build is release-signed unless that is verified.

---

# PART K — GOOGLE AI STUDIO WORKFLOW

## 32. How to use the project documents

Upload or provide Files 01–05 to the Google AI Studio project context.

Ask the model to read all documents before modifying code. Then use the staged prompts below. Do not ask it to generate the entire application in one giant unreviewed code dump.

## 33. Master prompt — project initialization

Copy the following prompt into Google AI Studio:

> You are the senior Android engineer responsible for implementing WTMP V2.
>
> Read and follow these documents:
> - 01-WTMP-V2-Complete-Features-and-Ideas.md
> - 02-WTMP-V2-Premium-UI-UX-Design-Master-Guide.md
> - 03-WTMP-V2-Complete-Screens-and-Navigation-Sequence.md
> - 04-WTMP-V2-Real-Icons-and-Assets-Master-Guide.md
> - 05-WTMP-V2-Complete-Android-Development-and-Google-AI-Studio-Master-Instructions.md
>
> Build a genuine native Android application using Kotlin and Jetpack Compose. Do not build a website, PWA, HTML app, or WebView wrapper.
>
> Target Android 12 and newer. Use a compatible stable Android Gradle Plugin, Kotlin, Compose, and AndroidX dependency set. Keep the project local-first and offline-capable. Do not add a cloud backend, account system, analytics, advertising, or remote upload.
>
> Before coding, inspect the available workspace and build tools. Tell me whether you can create a Gradle Android project, run Gradle, access Android SDK tools, and produce a real APK. Never claim a build succeeded unless you ran it and verified the APK file.
>
> Implement only transparent, permission-based features. Do not implement hidden camera capture, silent recording, automatic recording on unlock, Accessibility Service spying, keylogging, private-content extraction, permission bypass, or concealment of Android system recording notifications and privacy indicators.
>
> Use the documents as the product and UI specification. Preserve the specified screens, navigation, icon rules, and acceptance criteria. If a requirement is unsupported by Android or unavailable in this environment, explain it and implement the closest safe alternative.
>
> Work in small, verifiable stages. After each stage, summarize files changed, build/test results, known limitations, and the next stage. Do not overwrite working files without inspecting them first.

## 34. Staged implementation prompts

Run these stages in order. Review each stage before continuing.

### Stage 1 — Project foundation

> Create or inspect the native Android Gradle project. Configure namespace, application ID, minimum SDK API 31, compile/target SDK supported by the environment, Kotlin, Compose, Material 3, and navigation. Add a clean package structure, theme, MainActivity, and application class. Ensure the project builds before adding features. Do not create fake data or placeholder APK files.

**Exit criteria:** The native app launches to a basic Compose screen and the Gradle build succeeds, if build tools are available.

### Stage 2 — Design system and assets

> Implement the visual system from File 02 and the icon/asset system from File 04. Create original WTMP V2 branding, adaptive launcher resources, theme-aware Material icons, reusable buttons, cards, app bars, navigation, dialogs, and empty/loading/error states. Do not use emoji icons. Check accessibility descriptions and 48 dp touch targets.

**Exit criteria:** The app has consistent light/dark themes, valid resources, and no unresolved icon imports.

### Stage 3 — Navigation and screen shells

> Implement all routes and screen transitions from File 03. Build each screen shell with correct titles, actions, back behavior, dialogs, and permission-entry points. Keep data clearly marked as unavailable until connected to real repositories. Do not use fabricated dashboard statistics.

**Exit criteria:** All screens are navigable and UI tests or a manual navigation checklist pass.

### Stage 4 — Local data layer

> Implement Room entities, DAOs, database migrations, repositories, DataStore preferences, and dependency wiring based on File 01. Keep data local. Add unit tests. Do not store private content from other apps.

**Exit criteria:** Local settings and app-owned records persist across app restarts; tests pass.

### Stage 5 — Installed apps

> Implement the installed-app catalogue using Android PackageManager and appropriate package visibility declarations. Load real labels and icons, support search/sort, and provide neutral fallbacks. Clearly document package visibility limitations. Do not use an external logo service.

**Exit criteria:** App list works on Android 12+ test devices and handles unavailable icons/packages safely.

### Stage 6 — Usage summary

> Implement UsageStatsManager-based usage summaries. Add an explanation screen and a button to open Android Usage Access settings. Re-check access on resume. Display only information Android provides. Clearly label date range and last update. Do not claim a complete unlock/lock or device activity log. Add tests for denied, unavailable, empty, and granted states.

**Exit criteria:** Usage information is shown only when permission is granted and is described accurately.

### Stage 7 — Camera

> Implement a visible CameraX screen with preview and explicit user-operated capture. Request camera permission just in time. Save captures using appropriate Android storage APIs. Handle denied permission, unavailable hardware, lifecycle, and storage errors. Do not implement background or automatic capture.

**Exit criteria:** A user can open the camera screen, see the preview, press capture, and find the saved image.

### Stage 8 — Screen recording

> Implement user-initiated MediaProjection screen recording. Explain the feature, request Android's official consent, start a correctly configured foreground service only after approval, keep the required system notification visible, display actual recording state, and provide a stop flow. Handle cancellation, revocation, service failure, and file finalization. Do not hide notifications or privacy indicators and do not auto-start recording.

**Exit criteria:** Consent and recording behavior are tested on a real supported device; required system UI remains visible.

### Stage 9 — Media library

> Implement local media browsing, thumbnails, image viewing, Media3 video playback, sorting, details, share/export, and confirmed deletion. Use app-owned media and media explicitly selected by the user. Follow scoped storage and handle missing files gracefully.

**Exit criteria:** Media actions work without broad storage permissions or access to unrelated private app data.

### Stage 10 — Privacy, app lock, and settings

> Implement the permission centre, privacy explanations, theme preferences, local data controls, About screen, and optional app lock using supported device credential/BiometricPrompt APIs. Never collect PINs or biometric data. Ensure permission state is verified rather than assumed.

**Exit criteria:** Settings persist and permission states remain accurate after returning from Android Settings.

### Stage 11 — Testing and hardening

> Run unit tests, instrumentation tests, lint, resource checks, and Gradle build tasks available in this environment. Fix crashes, invalid resources, lifecycle issues, permission errors, and accessibility issues. Test Android 12, 13, 14, and a current supported release where devices are available. Report exact tests run and their results. Do not invent test results.

**Exit criteria:** No known blocking build errors; critical user flows pass on available test devices.

### Stage 12 — APK build and delivery

> If and only if Android Gradle build tools are available, build the app, verify the generated APK, and copy the actual verified APK to the project root as `WTMP-V2.apk`. Report the application ID, version, min SDK, build variant, and exact build result. If APK creation is not supported here, do not fabricate an APK; deliver the source project and precise build instructions.

**Exit criteria:** Verified APK exists at the requested path, or the environment limitation is documented honestly.

---

# PART L — FINAL ACCEPTANCE CRITERIA

## 35. Product acceptance checklist

### Native Android
- [ ] Genuine Kotlin Android project.
- [ ] Jetpack Compose UI; no WebView wrapper.
- [ ] Android 12+ minimum compatibility.
- [ ] Gradle project structure is valid.
- [ ] App ID, version, and SDK configuration are consistent.

### UI and navigation
- [ ] Files 02–04 are implemented.
- [ ] All routes in File 03 exist.
- [ ] Back navigation and dialogs behave correctly.
- [ ] Light and dark themes work.
- [ ] No emoji used as interface icons.
- [ ] Accessibility labels and touch targets are present.

### Features
- [ ] Installed app catalogue uses Android metadata.
- [ ] Usage summary requires Usage Access and is accurately labelled.
- [ ] Camera capture is visible and user-initiated.
- [ ] Screen recording uses Android consent and required foreground notification.
- [ ] Media library uses supported Android storage APIs.
- [ ] App lock protects only WTMP V2.

### Privacy and security
- [ ] No cloud upload or account requirement for core features.
- [ ] No hidden recording or stealth behavior.
- [ ] No Accessibility Service spying or keylogging.
- [ ] No private content extraction from other apps.
- [ ] No permission or system-indicator bypass.
- [ ] Sensitive data is minimized.
- [ ] No secrets committed to source.

### Reliability
- [ ] Empty, denied, unavailable, and error states exist.
- [ ] Main-thread blocking work is avoided.
- [ ] Database migrations are handled.
- [ ] Lifecycle and process recreation are considered.
- [ ] Tests and actual results are documented.

### Delivery
- [ ] Build success is based on an actual Gradle result.
- [ ] APK exists and is verified before linking.
- [ ] APK is named `WTMP-V2.apk` in the project root if the environment supports it.
- [ ] Otherwise source and build limitations are reported honestly.

---

# PART M — FINAL INSTRUCTION TO THE AI DEVELOPER

## 36. Build quality over speed

Do not produce a superficial mockup and call it a completed app.

Build the application in stages. Keep the project compiling after each stage whenever build tools are available. Prefer small, maintainable files and clear architecture over one giant source file. Inspect existing code before editing. Do not delete working functionality to make a build pass without explaining the trade-off.

Never invent permissions, Android APIs, test results, device capabilities, or build artifacts. If a feature is restricted by Android, say so and implement a compliant alternative.

The finished WTMP V2 must be:
- Native.
- Stable.
- Accessible.
- Local-first.
- Transparent about permissions.
- Accurate about the information Android provides.
- Respectful of Android security and privacy controls.
- Visually consistent with Files 01–04.

**Final deliverable:** A complete native Android source project and, only if genuinely built and verified, the APK named `WTMP-V2.apk` in the project root.
