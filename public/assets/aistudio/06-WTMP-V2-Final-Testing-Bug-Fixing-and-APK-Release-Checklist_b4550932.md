# WTMP V2 — Final Testing, Bug Fixing & APK Release Checklist
**File:** 06  
**Document type:** QA, release-readiness and delivery checklist  
**Platform:** Native Android 12+  
**Project:** WTMP V2  
**Related specifications:** Files 01–05

---

# 1. Purpose

This document defines how to verify WTMP V2 before sharing an APK or treating the project as complete.

The goal is not merely to make the app compile. The app must:
- Launch reliably on supported Android versions.
- Behave correctly when permissions are granted, denied, revoked, or unavailable.
- Show real data rather than fabricated dashboard values.
- Respect Android privacy and security controls.
- Handle media, lifecycle changes, and storage failures safely.
- Provide an accessible and consistent user interface.
- Produce a verified APK only when a real build has succeeded.

Use this checklist after implementing Files 01–05 and before distributing any build.

---

# 2. Release rules — never skip these

1. **Never claim a test passed unless it was actually run.**
2. **Never claim an APK was generated unless the file exists and has been verified.**
3. **Never rename a ZIP, source archive, or other file to `.apk`.**
4. **Never bypass Android permission prompts or system privacy indicators to make a test pass.**
5. **Never use real private user data as test fixtures.**
6. **Never leave hard-coded demo statistics in a production dashboard.**
7. **Never ignore a crash, data-loss issue, or permission-state bug because the screen looks correct.**
8. **Do not ship with debug secrets, test credentials, or private signing keys.**
9. **Do not describe unsupported Android behavior as guaranteed.**
10. **Record the device, Android version, build variant, and test result for every release test.**

---

# PART A — RELEASE CONFIGURATION

## 3. Project configuration checks

Before testing, inspect the Android project configuration.

| Item | Expected check |
|---|---|
| Project type | Native Android Gradle project |
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Minimum SDK | API 31 (Android 12), per project scope |
| Compile SDK | Current stable version supported by the environment |
| Target SDK | Current supported target, reviewed against Android behavior and distribution requirements |
| Application ID | Consistent across Gradle, manifest and build output |
| Version name | User-facing release version is set |
| Version code | Increased appropriately for a new release |
| Build variant | Debug or release is explicitly identified |
| Dependencies | Stable and mutually compatible |
| Manifest | Only necessary permissions and components declared |
| Resources | No missing or invalid resources |
| Signing | Debug/release signing state clearly identified |

Do not confuse:
- `minSdk`: oldest Android API the app supports.
- `targetSdk`: Android behavior level the app opts into.
- `compileSdk`: Android API level used to compile the project.

## 4. Dependency and source checks

- [ ] No unnecessary libraries are included.
- [ ] No abandoned or obviously incompatible dependency is used.
- [ ] Kotlin and Compose versions are compatible.
- [ ] Gradle wrapper and Android Gradle Plugin are compatible.
- [ ] No unresolved imports remain.
- [ ] No duplicate classes or dependency conflicts remain.
- [ ] No hard-coded API keys or secrets exist.
- [ ] No unnecessary Internet permission exists.
- [ ] No analytics or advertising SDK has been added without an explicit product requirement.
- [ ] No hidden background service or unexplained receiver exists.
- [ ] No Accessibility Service is added for monitoring other apps.

---

# PART B — BUILD AND STATIC QUALITY CHECKS

## 5. Clean build

Run a clean build using the project's Gradle wrapper.

Typical commands:

```bash
./gradlew clean
./gradlew assembleDebug
```

For a release build, after release configuration and signing are ready:

```bash
./gradlew assembleRelease
```

On Windows Command Prompt or PowerShell, use:

```powershell
.\gradlew.bat clean
.\gradlew.bat assembleDebug
```

Use only tasks supported by the actual project. If Gradle or Android SDK tools are unavailable, record that limitation; do not invent build output.

### Build result record

| Field | Record |
|---|---|
| Date/time | [Enter actual date and time] |
| Commit or source revision | [Enter revision or “not used”] |
| Gradle task | [Exact task run] |
| Build variant | [Debug / Release] |
| Result | [Passed / Failed / Not run] |
| Error summary | [Actual error or “None”] |
| APK output path | [Actual path or “Not generated”] |

## 6. Static checks

Run available checks such as:

```bash
./gradlew lint
./gradlew test
```

Run instrumentation tests when a compatible device or emulator is available:

```bash
./gradlew connectedAndroidTest
```

Checklist:
- [ ] Kotlin compilation succeeds.
- [ ] Android resources compile.
- [ ] Manifest merger succeeds.
- [ ] Lint has been run.
- [ ] Unit tests have been run.
- [ ] Instrumentation tests have been run where possible.
- [ ] Warnings have been reviewed.
- [ ] No unresolved TODO is blocking release.
- [ ] No test-only sample data leaks into production UI.
- [ ] No crash is hidden by a broad catch block.

A skipped test must be marked **Not run**, not **Passed**.

---

# PART C — INSTALLATION AND FIRST-LAUNCH TESTS

## 7. Installation

Test the actual generated APK on a test device.

- [ ] APK installs successfully.
- [ ] Package name is correct.
- [ ] App label is `WTMP V2` or the approved product label.
- [ ] Launcher icon is displayed correctly.
- [ ] App opens without an immediate crash.
- [ ] App can be closed and reopened.
- [ ] App version is visible in About or Settings.
- [ ] App does not unexpectedly request every permission on first launch.

If updating an earlier test build:
- [ ] Update installs over the earlier build when signing and package identity match.
- [ ] Existing local data is preserved when the update is expected to preserve it.
- [ ] Database migrations complete safely.
- [ ] No accidental reset or duplicate records occur.

## 8. Onboarding and first-run behavior

- [ ] Onboarding explains the app's purpose in plain language.
- [ ] Permission explanations are shown before the relevant system prompt.
- [ ] User can skip optional features.
- [ ] No permission is falsely represented as already granted.
- [ ] User can reach the home screen without enabling optional permissions.
- [ ] Onboarding completion persists correctly.
- [ ] Reopening the app does not repeat onboarding unnecessarily.
- [ ] Privacy information is accessible later from Settings.

---

# PART D — PERMISSION TEST MATRIX

## 9. General permission behavior

For every permission used by the app, test all relevant states:
- Not requested.
- Granted.
- Denied.
- Denied more than once or permanently denied, where the OS exposes that state.
- Revoked from Android Settings while the app is closed.
- Revoked while the app is in the background.
- Returned to the app after changing the permission.

Expected behavior:
- Re-check permission state when the app resumes.
- Update the UI from the actual state.
- Do not assume a previous grant remains valid.
- Do not crash if a permission disappears.
- Provide a clear route to Android Settings when appropriate.

## 10. Usage Access tests

| Test | Expected result |
|---|---|
| Usage Access not enabled | Show explanation and unavailable state |
| Open Usage Access settings | Correct Android settings page opens where supported |
| User returns without enabling | UI remains not granted |
| User enables access and returns | App re-checks and updates state |
| No usage records available | Show honest empty state |
| Records are delayed or partial | Show available data without claiming completeness |
| Date range changes | Summary updates to the selected range |
| Permission is later revoked | Usage view returns to unavailable state |
| Device/API does not provide expected data | Explain limitation; do not fabricate values |

Do not test or advertise a complete device unlock history unless a supported, permitted source genuinely provides it. Do not use Accessibility Service as a workaround.

## 11. Camera permission tests

- [ ] Camera permission is requested only when camera feature is opened.
- [ ] Denial is handled with an explanation.
- [ ] Permanent denial offers an Android Settings route where appropriate.
- [ ] Camera preview starts only after permission and successful initialization.
- [ ] Capture occurs only after the user presses the capture button.
- [ ] Saved image can be opened from the media library.
- [ ] Capture failure shows a useful message.
- [ ] Camera unavailable state is handled.
- [ ] Leaving the screen releases camera resources correctly.
- [ ] Returning to the camera screen reinitializes safely.
- [ ] No background or automatic capture occurs.

## 12. Microphone permission tests

Only run these tests if an audio feature is actually included.

- [ ] Microphone permission is not requested when audio is not a feature.
- [ ] User receives a clear explanation before requesting audio access.
- [ ] Denial is handled.
- [ ] Revocation during use stops or safely ends the affected operation.
- [ ] Audio state is not represented as active when it is not.

## 13. Notification permission and foreground service tests

Where notification permission is required by the target Android version:
- [ ] User receives a clear explanation.
- [ ] Permission denial is handled.
- [ ] Notification state is re-checked.
- [ ] Foreground service behavior follows the current Android version's requirements.
- [ ] Required screen-recording notification remains visible.
- [ ] App does not suppress, hide, or imitate system notifications.

---

# PART E — FEATURE TESTS

## 14. Installed applications

- [ ] Visible app list loads without blocking the main thread.
- [ ] Labels come from Android package metadata.
- [ ] Icons come from Android PackageManager where available.
- [ ] Missing icons use the neutral fallback.
- [ ] Search works with different letter cases.
- [ ] Sorting is correct.
- [ ] Long lists scroll smoothly.
- [ ] Stable keys prevent incorrect row reuse.
- [ ] Unlaunchable packages are handled.
- [ ] Package visibility limitations are explained accurately.
- [ ] App list refreshes safely after package changes where supported.

Do not claim that all installed packages are visible if Android package visibility restrictions prevent it.

## 15. Usage summary and activity screen

- [ ] Date range is visible.
- [ ] Last refresh time is visible where relevant.
- [ ] Duration formatting is correct.
- [ ] Empty state is clear.
- [ ] Partial or unavailable data is not presented as complete.
- [ ] Charts use real repository values.
- [ ] No sample or fabricated values appear in production.
- [ ] Refresh does not freeze the UI.
- [ ] Errors do not erase previously saved app-owned data.
- [ ] Usage information is only accessed through the approved Usage Access flow.

## 16. Camera feature

- [ ] Camera screen has a visible preview.
- [ ] Capture control is clearly labelled.
- [ ] Capture requires a direct user action.
- [ ] Front/rear switching works only when supported.
- [ ] Unsupported camera configurations show a useful message.
- [ ] Image output is readable.
- [ ] Image is saved to the intended local destination.
- [ ] Media library refreshes after capture.
- [ ] Camera closes or releases resources when leaving the screen.
- [ ] No hidden capture path exists.

Do not require or promise simultaneous front and rear camera operation. Device support varies.

## 17. Screen recording feature

Test only on a device and Android version that support the implemented MediaProjection flow.

- [ ] Screen-recording information explains what will be captured.
- [ ] Start action requires a deliberate user tap.
- [ ] Android's official MediaProjection consent prompt appears.
- [ ] Cancelling consent does not start recording.
- [ ] Granting consent starts the correctly configured foreground service.
- [ ] Required notification remains visible.
- [ ] System privacy indicators remain visible.
- [ ] UI shows active only after recording actually starts.
- [ ] Stop action ends the session.
- [ ] Projection revocation is handled.
- [ ] Service startup failure is handled.
- [ ] Interrupted recording is finalized or reported safely.
- [ ] Saved video can be played.
- [ ] No automatic recording begins after app restart.
- [ ] No hidden or silent recording mode exists.

If a test cannot be performed on a real device, mark it **Not run on device**. A mocked unit test does not prove real MediaProjection behavior.

## 18. Media library

- [ ] Empty library state displays correctly.
- [ ] Images show valid thumbnails.
- [ ] Videos show valid thumbnails where supported.
- [ ] Image viewer opens the correct item.
- [ ] Video playback works with Media3.
- [ ] Play/pause/seek controls work where supported.
- [ ] Sorting is correct.
- [ ] File details match the actual file.
- [ ] Share/export uses Android-supported mechanisms.
- [ ] Delete requires confirmation.
- [ ] Cancel on delete preserves the item.
- [ ] Confirmed delete removes the correct item.
- [ ] Missing or moved file shows an error state.
- [ ] Large media does not cause out-of-memory crashes.
- [ ] App does not scan unrelated private app folders.

## 19. App lock

Only test if the feature is included.

- [ ] App lock can be enabled and disabled through an authenticated flow.
- [ ] BiometricPrompt or device credential is used appropriately.
- [ ] App does not collect the device PIN or biometric information.
- [ ] Lock screen appears at the intended times.
- [ ] Successful authentication returns to the protected app.
- [ ] Failed authentication does not crash the app.
- [ ] Cancel behavior is clear.
- [ ] Device without supported biometrics has a suitable fallback if available.
- [ ] Recovery does not bypass Android device security.
- [ ] App lock is described as protection for WTMP V2, not the entire device.

## 20. Settings and privacy centre

- [ ] Theme selection persists.
- [ ] Permission states are accurate.
- [ ] Settings links open the correct Android destination.
- [ ] About screen shows correct version.
- [ ] Local data controls explain what will be removed.
- [ ] Destructive actions require confirmation.
- [ ] Privacy explanation is readable.
- [ ] Settings screen works in light and dark theme.

---

# PART F — UI, ACCESSIBILITY AND DEVICE TESTING

## 21. Visual QA

Inspect every screen in light and dark mode.

- [ ] No clipped text.
- [ ] No overlapping controls.
- [ ] No missing icons.
- [ ] No broken image placeholders.
- [ ] No unexpected horizontal scrolling.
- [ ] Consistent spacing and typography.
- [ ] Selected navigation state is clear.
- [ ] Dialogs fit smaller screens.
- [ ] Loading indicators appear only during real work.
- [ ] Empty states provide a next step where relevant.
- [ ] Error messages are understandable.
- [ ] No fake data is shown.
- [ ] No fake Android system dialog or status indicator is drawn.

## 22. Accessibility QA

- [ ] Icon-only controls have meaningful content descriptions.
- [ ] Decorative icons are not announced redundantly.
- [ ] Interactive targets are at least 48 dp where applicable.
- [ ] Text scales with system font settings.
- [ ] Contrast is adequate in both themes.
- [ ] State is not communicated by colour alone.
- [ ] TalkBack reading order is logical.
- [ ] Buttons have understandable labels.
- [ ] Focus and keyboard navigation work where applicable.
- [ ] Motion is not required to understand the interface.

## 23. Screen size and orientation

Test:
- [ ] Small phone display.
- [ ] Typical phone display.
- [ ] Large phone display.
- [ ] Different display densities.
- [ ] Portrait layout.
- [ ] Landscape layout where the screen supports it.
- [ ] System font scaling.
- [ ] Display cutouts and status/navigation bars.
- [ ] Edge-to-edge behavior where enabled.

Do not assume that one emulator screenshot proves layout compatibility.

---

# PART G — LIFECYCLE, STORAGE AND STABILITY

## 24. Lifecycle tests

- [ ] App moves to background and returns safely.
- [ ] Screen rotates without losing critical state.
- [ ] Activity is recreated without duplicate operations.
- [ ] Process death does not cause false recording state.
- [ ] Returning from Android Settings refreshes permissions.
- [ ] Camera resources are released appropriately.
- [ ] Screen-recording service state is reconciled with actual service/projection state.
- [ ] Navigation does not create duplicate destinations unexpectedly.

## 25. Storage tests

- [ ] App handles low storage.
- [ ] File creation failure is reported.
- [ ] Interrupted media writes do not appear as valid complete files.
- [ ] Media paths/URIs are handled safely.
- [ ] Missing files do not crash the app.
- [ ] Delete affects only the intended item.
- [ ] Export destination is selected by the user.
- [ ] App-private data is not accidentally exposed.

## 26. Database tests

- [ ] Fresh install creates the database correctly.
- [ ] App restart preserves expected records.
- [ ] Database migrations are tested.
- [ ] Invalid or missing data is handled.
- [ ] Duplicate records are not created by repeated actions.
- [ ] Destructive reset has confirmation.
- [ ] Database errors are reported without exposing private content.
- [ ] Production database is not seeded with demo values.

---

# PART H — SECURITY AND PRIVACY REVIEW

## 27. Privacy review

Confirm:
- [ ] Core features do not require an account.
- [ ] No cloud upload is implemented.
- [ ] No analytics or ad tracking is included.
- [ ] No unexplained Internet access is declared.
- [ ] No secret collection is implemented.
- [ ] No private content is extracted from other apps.
- [ ] No Accessibility Service monitoring exists.
- [ ] No hidden camera capture exists.
- [ ] No silent screen recording exists.
- [ ] MediaProjection consent is required.
- [ ] Required foreground notification is visible.
- [ ] Android privacy indicators are not hidden.
- [ ] Data collection is minimized and explained.
- [ ] Export is user-initiated.

## 28. Manifest review

Inspect every permission and component in `AndroidManifest.xml`.

For each permission, document:
- Why it is needed.
- Which feature uses it.
- When it is requested.
- Whether it is runtime, special access, or manifest-only.
- What the app does if it is denied.

Remove unused permissions. Check foreground service declarations and service types against current Android documentation and the app's actual behavior.

Do not add broad storage, package visibility, microphone, or notification permissions “just in case”.

## 29. Logging review

- [ ] No passwords, PINs, tokens, or keys in logs.
- [ ] No private screen contents in logs.
- [ ] No unnecessary media contents or sensitive paths in logs.
- [ ] Release build does not expose verbose debug logs.
- [ ] Crash reports, if any, do not send data remotely unless separately designed, disclosed, and approved.

---

# PART I — BUG TRIAGE AND FIXING WORKFLOW

## 30. Bug severity

Use the following severity levels:

| Severity | Meaning | Release decision |
|---|---|---|
| Blocker | App cannot install/launch, data loss, serious privacy/security failure | Do not release |
| Critical | Main feature crashes or violates permission/recording rules | Do not release |
| High | Important feature is unusable or data is incorrect | Fix before release |
| Medium | Feature works with a clear workaround; visible defect | Prefer fixing before release |
| Low | Cosmetic or minor issue with no material impact | May be deferred with documentation |

## 31. Bug report template

Use one report per reproducible issue.

```text
Bug ID:
Title:
Severity:
Build version:
Device:
Android version/API:
Feature/screen:
Preconditions:
Steps to reproduce:
Expected result:
Actual result:
Frequency:
Screenshot/log reference (remove private data):
Suspected cause:
Fix made:
Regression test:
Status: Open / In progress / Fixed / Verified
```

## 32. Bug-fixing rules

1. Reproduce the issue before editing code.
2. Identify the responsible layer: UI, ViewModel, repository, database, permission, service, or platform API.
3. Fix the root cause rather than hiding the symptom.
4. Add a regression test where practical.
5. Re-run the affected feature tests.
6. Re-run the build.
7. Confirm that unrelated features still work.
8. Record any remaining limitation.

Do not “fix” a permission problem by bypassing the permission. Do not “fix” a MediaProjection issue by hiding system UI. Do not “fix” a missing usage record by inventing a value.

---

# PART J — RELEASE CANDIDATE AND APK VERIFICATION

## 33. Release candidate checklist

Before building the release candidate:
- [ ] Version name and version code are correct.
- [ ] App ID is final.
- [ ] App label and launcher icon are final.
- [ ] Debug-only UI and sample data are removed from production paths.
- [ ] No secrets are in source.
- [ ] Manifest permissions are reviewed.
- [ ] Privacy and About screens are accurate.
- [ ] All blocker and critical bugs are closed.
- [ ] High-severity bugs are closed or explicitly approved with documented impact.
- [ ] Release build configuration is reviewed.
- [ ] Signing is controlled by the project owner.

## 34. APK file verification

Only after a successful Gradle build:

1. Locate the APK produced by the build system.
2. Confirm that the file exists.
3. Confirm that it is not empty.
4. Confirm that the file is an Android APK, not a renamed archive.
5. Inspect package/application ID.
6. Inspect version name and version code.
7. Inspect minimum SDK and target SDK.
8. Confirm the expected build variant.
9. Install it on a test device.
10. Launch it and run smoke tests.
11. Copy the verified APK to the project root with the exact name:

`WTMP-V2.apk`

Do not provide a download link to an unverified or nonexistent file.

## 35. APK verification record

| Field | Actual value |
|---|---|
| File name | `WTMP-V2.apk` |
| File path | [Exact verified path] |
| File size | [Actual size] |
| SHA-256 | [Actual hash, if calculated] |
| Application ID | [Actual ID] |
| Version name | [Actual value] |
| Version code | [Actual value] |
| Min SDK | [Actual value] |
| Target SDK | [Actual value] |
| Build variant | [Debug / Release] |
| Signing status | [Actual verified status] |
| Installed on test device | [Yes / No] |
| Smoke test | [Passed / Failed / Not run] |

A debug APK may be suitable for testing but is not automatically a Play Store-ready release.

---

# PART K — FINAL SMOKE TEST

## 36. Ten-minute release smoke test

After installing the final candidate APK, perform this short test:

1. Launch WTMP V2.
2. Confirm the home screen renders.
3. Navigate to Apps and search for an installed app.
4. Open Activity and confirm the Usage Access state is accurately displayed.
5. Open Media and verify empty or existing media state.
6. Open Camera and verify permission explanation before preview.
7. If testing screen recording, verify the consent explanation and Android system prompt; cancel if not intending to record.
8. Open Privacy/Permissions and verify statuses.
9. Change theme and confirm it persists.
10. Close and reopen the app.

This smoke test supplements the full test plan. It does not replace device/API testing.

---

# PART L — RELEASE REPORT

## 37. Required release report format

The AI developer must provide a factual report using this structure:

```text
WTMP V2 — RELEASE TEST REPORT

Project version:
Build date:
Source revision:
Application ID:
Version name:
Version code:
Minimum Android version:
Target SDK:
Build variant:

BUILD
- Clean build:
- Debug build:
- Release build:
- Lint:
- Unit tests:
- Instrumentation tests:

DEVICE TESTING
- Device model:
- Android version/API:
- Installation:
- First launch:
- Permission flows:
- Installed apps:
- Usage summary:
- Camera:
- Screen recording:
- Media library:
- App lock:
- Light/dark theme:
- Accessibility review:

BUGS
- Blockers:
- Critical:
- High:
- Medium:
- Low:
- Known limitations:

APK
- Generated:
- Verified:
- Exact file path:
- File size:
- SHA-256:
- Signing status:

FINAL STATUS
- Ready for internal testing / Not ready / Release candidate
- Remaining actions:
```

Use `Not run`, `Not available`, or `Not applicable` where appropriate. Never fill a field with an assumed result.

---

# PART M — GOOGLE AI STUDIO FINAL QA PROMPT

## 38. Copy-ready prompt

Paste this prompt into Google AI Studio after Files 01–06 are available:

> Perform the complete WTMP V2 final QA process using File 06 and the earlier project specifications.
>
> First inspect the actual project and available build environment. Do not assume Android Gradle tools or an emulator are available.
>
> Run the clean build, compilation, lint, unit tests, and instrumentation tests that the environment genuinely supports. Record exact commands and actual outcomes. Clearly mark every test that could not be run as “Not run”.
>
> Review AndroidManifest.xml and remove permissions that are not required by implemented features. Verify that Usage Access is user-enabled, CameraX capture is visible and user-initiated, and MediaProjection recording uses Android's consent flow and required foreground service notification.
>
> Test permission denied, granted, revoked, and unavailable states. Test empty states, storage errors, lifecycle recreation, media failures, and package visibility restrictions. Do not invent usage statistics or test data in production screens.
>
> Review the UI in light and dark themes, check accessibility descriptions and touch targets, and verify the app on Android 12+ devices or emulators where available.
>
> Fix bugs by identifying their root cause. Add regression tests where practical. Do not bypass Android permissions, hide system recording indicators, or add covert monitoring behavior.
>
> Build a release candidate only if the required tools are available. Verify the actual APK file, package ID, version, SDK metadata, build variant, and installation behavior. If successful, copy the verified APK to the project root as `WTMP-V2.apk`.
>
> If APK building is not available, do not fabricate an APK. Provide the complete source project and exact commands needed to build it in a compatible Android environment.
>
> Finish with the factual Release Test Report format in File 06. Do not claim any test passed unless it was actually executed.

---

# PART N — DEFINITION OF RELEASE READY

## 39. Release decision

WTMP V2 is ready for an internal test release only when:
- The app installs and launches on a supported Android 12+ test device.
- No blocker or critical bug remains.
- Permission flows are accurate and safe.
- Camera and screen recording behavior is transparent and user-controlled.
- The required Android screen-recording notification and privacy indicators remain visible.
- Main navigation and local media flows work.
- The app does not show fabricated statistics.
- Data is not silently uploaded.
- The actual APK, if delivered, has been built and verified.
- The release report documents tests and limitations honestly.

If any critical item is not met, mark the app **Not ready** and list the remaining work.

**Final principle:** A reliable, honest, privacy-respecting app is more important than a rushed APK. Never trade Android security, user consent, or truthful reporting for a faster release.
