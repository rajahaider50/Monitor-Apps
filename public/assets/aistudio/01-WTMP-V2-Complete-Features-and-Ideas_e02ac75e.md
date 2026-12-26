# WTMP V2 — Feature & Product Requirements Specification
**Document:** 01 — Complete Features and Product Ideas  
**Version:** 2.0  
**Status:** Product specification for AI Studio implementation  
**Product type:** Native Android, local-first device security and activity manager  
**Primary language:** English UI-ready architecture; documentation may be used with Roman Urdu prompts  
**Storage model:** Fully local by default; no account, cloud backend, analytics SDK, or remote media upload  
**Compatibility target:** Android 12 (API 31) and newer, subject to feature-specific OS restrictions

---

## 1. Product vision

WTMP V2 is a privacy-first Android application that helps the device owner review device activity, installed applications, app-usage summaries, security events, and media that the owner deliberately captures through Android-approved flows.

The product must be reliable, understandable, transparent, and respectful of Android privacy controls. It must never disguise recording, bypass Android indicators, suppress required foreground-service notifications, or secretly activate cameras or microphones.

### Core product principles

1. **Owner-controlled:** The device owner initiates setup, grants permissions, and controls every capture session.
2. **Visible capture:** Screen recording and camera capture must use Android-supported permission and foreground-service flows, with the required visible system indicators and notifications.
3. **Local-first:** User data and media remain on the device unless the user explicitly exports them.
4. **No covert surveillance:** No hidden camera capture, stealth screen recording, notification hiding, accessibility abuse, or collection of another person's private content.
5. **Honest capability reporting:** If Android, the device manufacturer, or a permission prevents a feature, show a clear explanation instead of pretending it works.
6. **Data minimization:** Collect only the information needed for the feature the user enabled.
7. **Delete by design:** The owner can review and permanently delete app data and captured media from inside the app.

---

## 2. Target users and supported devices

### Intended user
The primary user is the owner of the Android phone who wants a private, on-device overview of their own device activity and voluntarily captured media.

### Android compatibility
- Minimum supported OS: Android 12 / API 31.
- Support Android 12, 12L, 13, 14, 15, 16 and later versions as they become available.
- Set `minSdk` to 31 unless a later technical decision is documented.
- Set `targetSdk` to the latest stable API supported by the build environment at release time.
- Use AndroidX and Jetpack libraries with stable versions compatible with the chosen minimum SDK.
- Do not claim support for Android versions below 12.
- Maintain a feature compatibility matrix because camera, foreground services, package visibility, screen capture, notifications, and background execution differ by OS version and manufacturer.
- Test on emulator and physical devices from more than one manufacturer.

### Compatibility rule
The app must not promise that every feature works identically on every Android device. The app itself should launch and provide its supported core features on Android 12+, while individual features display a compatibility state such as **Available**, **Permission required**, **Restricted by Android**, or **Not supported on this device**.

---

## 3. Product scope

### In scope
- First-run onboarding and privacy explanation.
- Permission education and permission status dashboard.
- Installed-app catalogue using Android package visibility rules.
- Real application names and launcher icons where Android makes them available.
- App-usage summaries using Android Usage Access after the user enables it in system settings.
- Security-event journal for events the app can reliably observe through supported APIs.
- User-initiated screen capture using Android MediaProjection.
- User-initiated camera capture using CameraX and Android camera permission.
- Local media gallery, playback, filtering, export, and deletion.
- Local database and encrypted sensitive metadata.
- App lock using a locally protected PIN or device authentication.
- Storage usage and retention controls.
- Accessibility support for the app's own UI; Accessibility Service is not required for core monitoring.

### Out of scope / prohibited
- Secret or hidden front-camera or rear-camera activation.
- Silent or hidden screen recording.
- Starting capture automatically on every unlock without a fresh, clear user-controlled capture session and required Android disclosures.
- Hiding, replacing, or bypassing Android's screen-recording notification or camera/microphone privacy indicator.
- Recording or extracting private content inside other apps, including messages, passwords, or private screens.
- Keylogging, notification scraping for private message contents, credential collection, or account monitoring.
- Using Accessibility Service to spy on other apps or bypass platform restrictions.
- Root exploits, UID/device restriction bypass, or manufacturer security bypass.
- Uploading media or activity data to a server.
- Claiming that an app was opened or used when the OS did not provide reliable evidence.

---

## 4. Main navigation and modules

Use a bottom navigation bar with five primary destinations:
1. **Home**
2. **Apps**
3. **Activity**
4. **Media**
5. **Settings**

A global privacy/status indicator should be available from the Home screen and Settings. Do not use an emoji as an application icon. Use vector assets or genuine launcher icons supplied by Android.

### 4.1 Home dashboard
Display:
- Device model and Android version (where available).
- Monitoring/usage-access status.
- Number of installed apps visible to the app.
- Today's app-usage total, if Usage Access is enabled.
- Recent security events.
- Recent user-created captures.
- Local storage used by WTMP.
- A clear capture status when a user-initiated recording session is active.
- Quick actions: Scan apps, View activity, Start screen capture, Open camera capture, Review permissions.

Do not imply that the app continuously monitors everything. Dashboard labels must say exactly what data is available and when it was last refreshed.

### 4.2 App scanner and app library
Purpose: create a local catalogue of apps that Android allows WTMP to query.

Features:
- Query launchable/visible applications using PackageManager and appropriate package visibility declarations.
- Show app display name, package name, version name/code when available, install/update information when available, and genuine launcher icon.
- Distinguish user-installed apps from system apps when Android exposes that information.
- Search and sort by name, recently used (only if usage access exists), package name, or category inferred from available metadata.
- Refresh/rescan on demand.
- Store a local snapshot of app metadata; refresh when the owner requests it or when a supported package-change event is received.
- Clearly mark apps whose details are restricted or unavailable.
- Do not request broad `QUERY_ALL_PACKAGES` access unless the distribution policy and core use case genuinely justify it. Prefer the narrowest package visibility approach possible.
- Never claim the catalogue is a complete list if Android package visibility restrictions prevent that.

### 4.3 Activity and app-usage reports
Purpose: show usage statistics supplied by Android after the owner enables Usage Access.

Features:
- Daily and weekly app-usage summaries.
- Per-app foreground duration where the OS provides it.
- Last-used information where available.
- Usage timeline with clear date/time labels.
- Filters for today, yesterday, 7 days, and custom date range where supported.
- App icon and name alongside package name in details.
- Export a summary as CSV or a simple report file only after user action.
- Explain that usage statistics do not reveal what the user read, typed, watched, or did inside an app.
- Show an empty state with instructions if Usage Access is not enabled.
- Handle device reboot, time-zone changes, missing history, and OEM-specific differences without fabricating data.

### 4.4 Security-event journal
Purpose: maintain a limited, truthful log of events that WTMP can observe using supported Android APIs.

Possible entries:
- WTMP app opened.
- Permission granted, denied, or revoked.
- User started or stopped a capture session.
- User completed a camera capture.
- App catalogue refreshed.
- Local media exported or deleted.
- Usage report refreshed.

Do not promise complete lock/unlock detection. Android does not provide ordinary apps unrestricted access to every device lock event or a guarantee of continuous background execution. If a supported and policy-compliant signal is used on a particular Android version, label it as best-effort and test it. Never use Accessibility Service as a workaround for unavailable lock-state access.

### 4.5 Screen capture
Purpose: let the device owner deliberately record their own screen through Android's official MediaProjection consent flow.

Requirements:
- The user must tap **Start screen capture**.
- Launch the Android system consent dialog for every new projection session as required by the OS.
- Run capture only in a correctly declared foreground service and show the required persistent system notification.
- Respect Android's screen-capture privacy indicators and system stop controls.
- Provide clear Start, Pause (only if supported reliably), Resume (only if supported), and Stop controls.
- Stop capture when the user stops it, the system revokes the projection, or the app receives the applicable stop callback.
- Do not auto-start recording on unlock.
- Do not hide the notification or green privacy indicator.
- Save recordings in WTMP's private app storage by default.
- Show capture date, duration, file size, and user-provided title.
- Allow playback, export, and deletion from the Media screen.
- Handle protected/secure screens that Android intentionally blanks or excludes.
- Handle orientation changes, app process death, storage-full conditions, and permission revocation safely.
- Show a persistent in-app recording state while a session is active.

### 4.6 Camera capture
Purpose: allow the owner to take a photo or short recording while the app is open and the camera preview and controls are visible.

Requirements:
- Use CameraX with runtime camera permission.
- Show a clear camera preview and explicit shutter/record controls.
- Let the user choose front or rear camera where supported.
- Do not activate the camera secretly or from an unrelated background event.
- Do not promise simultaneous front and rear camera capture; multi-camera support varies substantially by hardware and Android implementation.
- If simultaneous camera operation is explored in a later release, detect hardware capability and obtain clear user consent; provide a single-camera fallback.
- Save captures locally and show them in the Media library.
- Include capture time, camera lens selection, and file metadata where available.
- Do not record audio unless a separate microphone permission and clear user action are provided.

### 4.7 Media library
Features:
- Tabs or filters for Screen Recordings and Photos.
- Grid/list view with thumbnails.
- Playback using Android Media3.
- Details: creation date, duration, resolution, file size, and source module.
- Search and sort.
- Multi-select and delete with confirmation.
- Export/share through Android's system Sharesheet or Storage Access Framework.
- Optional retention setting, disabled by default; never delete user media unexpectedly.
- Explain whether a file is stored in private app storage or exported to shared storage.
- Handle missing, corrupted, or unsupported media gracefully.

### 4.8 Privacy and permissions center
Show each permission with:
- What it enables.
- Why WTMP requests it.
- Current state.
- Whether it is required or optional.
- A button to open the relevant Android settings page where appropriate.
- A clear explanation when permission is denied.

Potential permissions/capabilities, requested only when needed:
- Camera.
- Microphone, only if user explicitly chooses audio capture.
- Notifications, where required or appropriate for foreground-service notices.
- Usage Access via Android Settings special access.
- MediaProjection consent via Android system dialog.
- Foreground-service declarations appropriate to the target Android version.
- No Accessibility Service by default.
- No Device Administrator permission by default.
- No contacts, SMS, call logs, location, or unrelated sensitive permissions.

### 4.9 App lock and local protection
Features:
- Optional app PIN.
- Prefer Android BiometricPrompt/device credential where available.
- Store cryptographic keys in Android Keystore.
- Never store a plaintext PIN.
- Apply rate limiting and safe recovery guidance.
- Do not lock the user out of their own data without a documented recovery path.
- Hide sensitive previews in the app switcher if technically supported and user-enabled.

### 4.10 Settings and storage manager
Settings:
- Theme: system, light, dark.
- App lock.
- Privacy preferences.
- Usage report refresh.
- Media storage location and export.
- Retention controls.
- Local data export.
- Clear activity history.
- Delete all WTMP data.
- About, version, licenses, and privacy policy.

Storage manager:
- Total WTMP media size.
- Breakdown by recordings and photos.
- Sort largest files first.
- Delete selected items.
- Confirm permanent deletion.
- Warn before deleting data that cannot be recovered.

---

## 5. Local-first data architecture

### No-backend rule
The release must not require Firebase, Supabase, a custom server, cloud database, remote analytics, or remote media storage. Network access should not be requested unless a later, explicitly approved feature requires it.

### Suggested local components
- Room database for structured metadata.
- App-private files directory for captured media.
- DataStore for preferences.
- Android Keystore for cryptographic key management.
- AndroidX Security Crypto only if its current maintenance/support status is verified for the chosen release; otherwise use platform Keystore primitives with a reviewed implementation.
- Media3 for playback.
- WorkManager only for deferrable maintenance tasks, not for bypassing background execution limits or starting capture secretly.

### Suggested entities
- `InstalledAppEntity`: package name, label, version, icon cache reference, first/last scan timestamps, visibility state.
- `UsageSummaryEntity`: package name, date, foreground duration, source/availability state.
- `SecurityEventEntity`: event type, timestamp, description, source, reliability label.
- `MediaItemEntity`: media ID, type, private file reference, creation timestamp, duration, size, resolution, user title.
- `PermissionStateEntity`: permission/capability name, current state, last checked timestamp.
- `UserSettingsEntity`: theme, app-lock enabled, retention preference, and other non-sensitive preferences.

Do not store private contents from other applications.

---

## 6. Reliability and error handling

Every feature must have:
- Loading state.
- Empty state.
- Permission-denied state.
- Unsupported-device state.
- Recoverable error state.
- Success confirmation.
- Clear user-facing explanation.

Examples:
- Usage Access disabled → show setup guidance; do not show fabricated usage.
- Camera unavailable → show hardware/permission explanation.
- MediaProjection denied → return to the app and explain that recording did not start.
- Storage full → stop safely and preserve existing files.
- Permission revoked mid-session → stop the affected feature and update status.
- App process killed → recover metadata safely; never claim a recording continued if it did not.
- Package hidden by Android → label it unavailable rather than inventing details.

---

## 7. Accessibility and inclusive design

- Support Android font scaling.
- Use content descriptions for buttons and icons.
- Ensure adequate contrast.
- Support TalkBack navigation.
- Use touch targets of appropriate size.
- Do not rely on colour alone for recording/permission status.
- Provide text labels for all important status indicators.
- Respect system dark mode and display cutouts.

---

## 8. Security and privacy requirements

1. No secrets or API keys embedded in the APK.
2. No network requests in the offline release.
3. No hidden recording or surveillance.
4. Use private app storage by default.
5. Encrypt sensitive metadata where justified and protect keys with Android Keystore.
6. Avoid logging media paths, PINs, or sensitive user data to Logcat in release builds.
7. Use explicit confirmation for export and permanent deletion.
8. Validate file paths and avoid unsafe external file handling.
9. Keep dependencies updated and review licenses.
10. Provide a clear privacy policy describing local collection and storage.
11. Build a release variant with debugging disabled and appropriate signing.
12. Test backup behavior; do not unintentionally include private media in Android cloud/device backups.

---

## 9. UI and visual direction

Design language:
- Premium, modern, calm security dashboard.
- Dark theme as the initial visual direction, with light theme support.
- Use real vector icons from Material Symbols/Material Icons or another properly licensed icon set.
- Use actual installed-app launcher icons in the app catalogue.
- Do not use emoji as UI icons.
- Avoid imitation of Android system privacy indicators.
- Use clear labels such as “Screen capture active” and “Camera in use”.
- Keep the app's own status separate from Android's system-level indicators.

Suggested palette:
- Background: deep charcoal.
- Surface: elevated charcoal/neutral.
- Primary: restrained blue or teal.
- Warning: amber.
- Destructive: red.
- Text: high-contrast neutral.
The exact colour tokens should be defined in the separate UI/UX specification.

---

## 10. Acceptance criteria

The feature is complete only when all applicable criteria pass:

### Installation and compatibility
- APK installs and launches on Android 12+ test devices.
- App reports OS version and feature compatibility correctly.
- No crash on first launch or after permission denial.

### App catalogue
- Shows available app names and genuine launcher icons.
- Displays package names accurately.
- Handles hidden/restricted packages honestly.
- Refresh does not duplicate entries.

### Usage reports
- Correctly requests Usage Access through system settings.
- Shows only OS-provided usage data.
- Displays a clear unavailable state if access is missing.

### Screen capture
- Requires explicit system consent.
- Shows required Android foreground-service notification and system indicators.
- Stops on user/system stop.
- Saves locally and can play, export, and delete recordings.
- Does not start secretly or automatically on unlock.

### Camera
- Requires runtime permission.
- Shows preview and explicit capture controls.
- Supports front/rear selection where available.
- Does not activate in the background.

### Local storage
- Core features work without internet.
- User can inspect and delete stored media.
- No media is uploaded.

### Security
- No plaintext PIN.
- No unnecessary Accessibility or Device Admin permission.
- Sensitive information is not written to release logs.

---

## 11. Testing plan

Test at minimum:
- Android 12 / API 31.
- Android 12L / API 32 where a suitable device is available.
- Android 13 / API 33.
- Android 14 / API 34.
- Android 15 / API 35.
- Android 16 / API 36 where supported by the stable build toolchain.

Test device variations:
- Pixel/AOSP-like device.
- Samsung device.
- At least one other OEM device, such as Xiaomi, Oppo, Vivo, or Infinix, if available.

Test cases:
- Permission granted, denied, and revoked.
- App force-stop and process recreation.
- Device reboot.
- Low storage.
- Battery saver.
- Rotation and multi-window.
- Screen locked during an active user-started capture.
- MediaProjection revoked by Android.
- Camera already in use by another app.
- No internet connection.
- Large media library.
- App upgrade from previous version.

---

## 12. Build and APK delivery requirements for AI Studio

The implementation assistant must first inspect the actual capabilities of the current Google AI Studio workspace and clearly state whether it can compile a native Android APK directly.

Do not falsely claim that an APK was built if only source code was generated.

If the environment provides a working Android build toolchain:
1. Generate a complete native Android project.
2. Run Gradle build and tests.
3. Fix all compilation errors.
4. Generate a signed or installable debug APK as appropriate.
5. Copy the final APK to the project root using the exact filename `WTMP-V2.apk`.
6. Verify that the file exists and is a valid APK before reporting completion.
7. Provide the exact downloadable artifact link exposed by the environment.

If AI Studio cannot compile APKs directly:
1. Generate the complete Android source project and Gradle files.
2. State this limitation clearly.
3. Do not create a fake `.apk` file or rename source code to `.apk`.
4. Provide the project in a form that can be opened and built with a compatible Android Gradle toolchain.
5. Give exact build instructions and the expected APK output path.

Expected Gradle output for a debug build is typically:
`app/build/outputs/apk/debug/app-debug.apk`

The project root may contain a copy named:
`WTMP-V2.apk`

The build assistant must verify both the Gradle build result and the copied file before claiming success.

---

## 13. Implementation order

Build in small, verifiable milestones:

**Milestone 1:** Project skeleton, theme, navigation, Room database, DataStore.  
**Milestone 2:** App catalogue, real launcher icons, package metadata.  
**Milestone 3:** Usage Access setup and usage reports.  
**Milestone 4:** Security-event journal and permission center.  
**Milestone 5:** User-initiated MediaProjection screen capture.  
**Milestone 6:** User-initiated CameraX capture.  
**Milestone 7:** Local media gallery, playback, export, deletion.  
**Milestone 8:** App lock, Keystore protection, storage manager.  
**Milestone 9:** Compatibility tests, accessibility checks, release build and APK verification.

Do not proceed to the next milestone while the current milestone has unresolved build errors or failing acceptance tests.

---

## 14. Final product definition

WTMP V2 is a local-first Android device activity and media management application for its owner. It provides installed-app information, OS-provided usage summaries, a limited security-event journal, and transparent user-initiated screen and camera capture. It stores data locally, explains Android restrictions honestly, and gives the owner direct control over viewing, exporting, and deleting their data.

**Non-negotiable:** No stealth recording, no hidden camera activation, no notification/indicator bypass, no accessibility-based spying, and no cloud upload.
