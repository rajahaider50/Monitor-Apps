# WTMP V2 — Complete Screens & Navigation Sequence Master Guide
**Document:** 03 — Screen Inventory, User Flows & Navigation Specification  
**Version:** 2.0  
**Platform:** Native Android (Kotlin + Jetpack Compose)  
**Minimum OS:** Android 12 / API 31  
**Data model:** Local-first, no cloud backend  
**Related documents:** 01 — Features & Ideas; 02 — Premium UI/UX Design

---

## 1. Purpose

This document defines every planned screen, its purpose, visible elements, actions, navigation destinations, back behavior, loading/empty/error states, and acceptance criteria.

AI Studio must use this document as the navigation source of truth. Do not invent extra screens or leave buttons without behavior. If a feature is unavailable on a device or restricted by Android, show a clear explanation screen/state rather than pretending the action succeeded.

### Product safety rules
- All capture is user-initiated and transparent.
- Screen capture must use Android MediaProjection consent and the required visible foreground-service notification/system controls.
- Camera capture must happen while the app presents a clear camera interface and the user explicitly initiates capture.
- Do not auto-start recording on device unlock.
- Do not hide Android recording notifications or camera/microphone privacy indicators.
- Do not use Accessibility Service to observe or record other apps.
- Usage reports may show only OS-provided app-usage metadata, not private content viewed inside apps.
- No cloud upload or remote backend.

---

## 2. Global navigation model

### Primary destinations
Bottom navigation has five tabs:

| Tab | Route | Purpose |
|---|---|---|
| Home | `home` | Device overview and quick actions |
| Apps | `apps` | Installed/visible app catalogue |
| Activity | `activity` | OS-provided usage summaries and event journal |
| Media | `media` | User-created local photos and recordings |
| Settings | `settings` | Privacy, permissions, storage, app preferences |

### Global navigation rules
1. Bottom navigation is visible on the five primary destinations and their root-level content screens only.
2. Detail screens use a top app bar with a back arrow.
3. System permission pages and MediaProjection consent are opened through Android system intents/dialogs; they are not simulated inside WTMP.
4. Returning from Android Settings must refresh the relevant permission state.
5. Use a single-activity Compose navigation architecture.
6. Preserve tab state where practical.
7. Handle Android Back using the navigation back stack. If the user is at a primary destination, Back should follow a documented exit/confirmation behavior rather than unexpectedly clearing data.
8. Never navigate to a success screen until the underlying operation actually succeeds.

### Route naming convention
Use typed routes or a centralized route definition. Suggested route names:
- `splash`
- `onboarding_welcome`
- `onboarding_privacy`
- `onboarding_capabilities`
- `home`
- `apps`
- `app_details/{packageName}`
- `activity`
- `usage_details/{packageName}`
- `security_events`
- `event_details/{eventId}`
- `media`
- `media_details/{mediaId}`
- `screen_capture_intro`
- `screen_capture_session`
- `camera_capture`
- `camera_review/{captureId}`
- `privacy_center`
- `permission_details/{permissionKey}`
- `storage_manager`
- `app_lock`
- `settings`
- `appearance_settings`
- `usage_settings`
- `media_settings`
- `data_management`
- `about`
- `privacy_policy`

---

## 3. High-level app flow

```mermaid
flowchart TD
    A[Splash] --> B{First launch?}
    B -- Yes --> C[Welcome]
    C --> D[Privacy Promise]
    D --> E[Capability Overview]
    E --> F[Home Dashboard]
    B -- No --> G{App lock enabled?}
    G -- Yes --> H[App Lock]
    H --> F
    G -- No --> F
    F --> I[Apps]
    F --> J[Activity]
    F --> K[Media]
    F --> L[Settings]
    F --> M[Screen Capture Intro]
    M --> N[Android MediaProjection Consent]
    N --> O[Visible Capture Session]
    O --> K
    F --> P[Camera Capture]
    P --> Q[Camera Review]
    Q --> K
```

The diagram is a conceptual overview. Actual permission dialogs and system settings are owned by Android.

---

## 4. Screen inventory

### Group A — Startup and onboarding

#### A01. Splash Screen
**Route:** `splash`

**Purpose:** Load local app state and route the user to onboarding, app lock, or Home.

**UI elements:**
- WTMP V2 logo.
- App name.
- Subtitle: “Private Device Activity”.
- Brief progress indicator only if initialization takes noticeable time.

**Actions:**
- No user action required.
- Load DataStore settings and database state.
- Check whether first-run setup is complete.
- Check whether app lock is enabled.

**Navigation:**
- First launch → `onboarding_welcome`.
- Returning user with app lock → `app_lock`.
- Returning user without app lock → `home`.

**States:**
- Loading.
- Initialization error with Retry.
- Database migration in progress where applicable.

**Acceptance criteria:**
- No permissions requested on splash.
- No fake scanning animation.
- Startup does not block indefinitely.

#### A02. Welcome
**Route:** `onboarding_welcome`

**UI:**
- Logo.
- Heading: “Understand your device activity.”
- Short explanation of app usage, permissions, and user-created captures.
- Primary button: “Get started”.
- Secondary text link: “Privacy & data”.

**Actions:**
- Get started → `onboarding_privacy`.
- Privacy & data → `privacy_policy`.

#### A03. Privacy Promise
**Route:** `onboarding_privacy`

**UI cards:**
1. “Stored on this device”.
2. “You control capture”.
3. “Review and delete”.

**Actions:**
- Continue → `onboarding_capabilities`.
- Back → `onboarding_welcome`.

#### A04. Capability Overview
**Route:** `onboarding_capabilities`

**UI:**
- App usage reports — optional Usage Access.
- Screen capture — Android consent at session start.
- Camera capture — runtime permission when opened.
- Notifications — used for visible ongoing foreground work where required.
- “Set up later” and “Continue”.

**Actions:**
- Continue → `home`.
- Set up later → `home`.
- Selecting a capability may open its explanation, but do not request unrelated permissions in a batch.

**Acceptance criteria:**
- Onboarding can be skipped where safe.
- Permission denial never blocks access to the rest of the app.
- Completion state is saved locally.

---

### Group B — Home

#### B01. Home Dashboard
**Route:** `home`

**Purpose:** Provide an accurate summary and access to major modules.

**Layout order:**
1. Top bar: WTMP V2, optional help.
2. Heading: “Device overview”.
3. Local privacy card: “Your data is stored on this device”.
4. Permission status row: Usage Access, Camera, Notifications (as applicable).
5. Metric cards:
   - App usage today.
   - Visible apps in catalogue.
   - Saved media count.
6. Quick actions:
   - Scan apps.
   - View activity.
   - Screen capture.
   - Camera capture.
7. Recent activity.
8. Local storage summary.

**Actions and destinations:**
- Scan apps → refresh catalogue, then remain on Home and show result.
- View all apps → `apps`.
- App usage card → `activity`.
- Saved media card → `media`.
- Screen capture → `screen_capture_intro`.
- Camera capture → `camera_capture`.
- Permission status → `privacy_center`.
- Recent event → `event_details/{eventId}`.
- Storage card → `storage_manager`.

**Data rules:**
- Use real database values only.
- If Usage Access is off, show “Enable Usage Access to view usage”.
- If no media exists, show zero and link to Media.
- Capture status must reflect actual active session state.
- Do not show “monitoring everything” or other unsupported claims.

**States:**
- First-use empty dashboard.
- Normal populated dashboard.
- Permission-needed state.
- Database error with Retry.

---

### Group C — Apps

#### C01. App Catalogue
**Route:** `apps`

**UI:**
- Top bar title “Apps”.
- Search input.
- Filter/sort controls.
- App list.

**App row fields:**
- Actual launcher icon if available.
- App label.
- Package name in secondary text.
- Usage duration only if Usage Access is enabled and data is available.
- Overflow menu.

**Actions:**
- Search → filter visible catalogue.
- Filter → open filter sheet.
- Sort → name, package name, recently used (when available).
- Tap app → `app_details/{packageName}`.
- Refresh → query PackageManager and update local snapshot.
- Empty catalogue → show explanation that Android package visibility may restrict results.

#### C02. App Filter Bottom Sheet
**Presentation:** Modal bottom sheet from `apps`.

**Options:**
- All visible apps.
- User apps.
- System apps.
- Recently used (only with available usage data).

**Actions:**
- Apply → close sheet and update list.
- Reset → restore default filter.
- Dismiss → return to `apps` unchanged.

#### C03. App Details
**Route:** `app_details/{packageName}`

**UI:**
- App icon and label.
- Full package name with copy action.
- Version name/code if available.
- Install/update metadata if exposed.
- Usage summary if available.
- Data availability note.

**Actions:**
- Copy package name.
- View usage → `usage_details/{packageName}` if usage data exists.
- Open Android App Info → system Settings page if supported.
- Back → `apps`.

**Prohibited:** No reading messages, typed text, passwords, private app content, or hidden screen contents.

---

### Group D — Activity

#### D01. Activity Overview
**Route:** `activity`

**UI:**
- Title “Activity”.
- Date/range selector.
- Summary card.
- Usage chart with text alternative.
- App usage list.
- Link to Security Events.

**Actions:**
- Change date range → reload query.
- Tap app row → `usage_details/{packageName}`.
- Security events → `security_events`.
- Refresh → reload OS usage statistics.
- Enable Usage Access → open the correct Android Settings page.

**No permission state:**
- Explain Usage Access.
- Button: “Open Usage Access settings”.
- Link: “Why is this needed?”

#### D02. Usage Access Explanation
**Route:** `permission_details/usage_access`

**UI:**
- What Usage Access does.
- What it does not do (does not reveal private in-app content).
- Why WTMP requests it.
- Current state.
- Button: “Open Android Settings”.
- Button: “Not now”.

**Actions:**
- Open settings → launch Android Usage Access settings.
- On return → refresh permission state.
- Granted → return to `activity` and load available usage data.
- Not granted → return to `activity` with explanatory state.

#### D03. App Usage Details
**Route:** `usage_details/{packageName}`

**UI:**
- App icon and name.
- Selected date/range.
- Foreground duration as reported by Android.
- Available timeline segments.
- Data source note.

**Actions:**
- Change date.
- Back → `activity` or originating app details.
- Do not show content-level activity.

#### D04. Security Events
**Route:** `security_events`

**UI:**
- Chronological event list.
- Date filter.
- Event-type filter.
- Source/reliability label.

**Possible WTMP-generated events:**
- App catalogue refreshed.
- Permission status changed.
- User started/stopped screen capture.
- User completed camera capture.
- Media exported/deleted.
- Usage report refreshed.

**Actions:**
- Tap event → `event_details/{eventId}`.
- Clear history → confirmation dialog.
- Filter → filter sheet.
- Back → `activity`.

#### D05. Event Details
**Route:** `event_details/{eventId}`

**UI:**
- Event title.
- Date/time.
- Event description.
- Source.
- Reliability/availability note.

**Actions:**
- Back → `security_events`.
- Delete event → confirmation, then return to list.

**Important:** Do not invent complete lock/unlock logs. Ordinary apps cannot guarantee unrestricted observation of every device lock event.

---

### Group E — Media

#### E01. Media Library
**Route:** `media`

**UI:**
- Title “Media”.
- Tabs: Screen recordings / Photos.
- Search.
- Sort/filter.
- Grid/list toggle if implemented.
- Media cards with thumbnail, date, duration, and size.

**Actions:**
- Tap media → `media_details/{mediaId}`.
- Multi-select → selection mode.
- Export/share selected → Android Sharesheet/Storage Access Framework.
- Delete selected → confirmation dialog.
- Empty state → explain that items appear after user-initiated capture.

#### E02. Media Details
**Route:** `media_details/{mediaId}`

**UI:**
- Video/image preview.
- Filename/title.
- Capture date.
- Duration for video.
- Resolution and file size where available.
- Local storage location category (private app storage/shared export).

**Actions:**
- Play/pause for video.
- Export/share.
- Rename title (metadata only).
- Delete → confirmation dialog.
- Back → `media`.

**Error states:**
- File missing.
- Unsupported format.
- Corrupt media.
- Storage permission/access issue if applicable.

#### E03. Delete Confirmation Dialog
**Presentation:** Dialog from Media Library or Media Details.

**Text:**
- Title: “Delete this item?”
- Body: “This permanently removes the selected WTMP media from this device.”
- Buttons: “Cancel”, “Delete”.

**Rules:**
- Delete only after explicit confirmation.
- Update database and file storage consistently.
- If file deletion fails, show error and preserve an accurate record for retry.

---

### Group F — Screen capture

#### F01. Screen Capture Introduction
**Route:** `screen_capture_intro`

**Purpose:** Explain the Android screen-sharing/recording flow before launching the system consent prompt.

**UI:**
- Title: “Screen capture”.
- Explanation that Android will show a system consent prompt.
- Explain that a visible notification/system controls remain active.
- Explain that protected screens may be blank or excluded.
- Destination: private local storage by default.
- Primary button: “Continue to Android prompt”.
- Secondary button: “Cancel”.

**Actions:**
- Continue → invoke Android MediaProjection consent flow.
- Cancel → return to previous screen/Home.

#### F02. Android MediaProjection Consent
**Owner:** Android system UI, not a WTMP Compose screen.

**Behavior:**
- Request a new user consent for each new projection session as required.
- If denied, return to `screen_capture_intro` or Home with a clear message.
- If granted, start the properly declared foreground service and capture pipeline.
- Show the required persistent system notification and respect system controls.
- Do not attempt to conceal or replace the system UI.

#### F03. Active Capture Session
**Route:** `screen_capture_session`

**UI:**
- Clear label: “Screen capture active”.
- Elapsed duration.
- Current output status.
- File size if safely available.
- Stop button.
- Pause/resume only if fully supported by the implementation.
- Reminder that Android system notification/controls remain visible.

**Actions:**
- Stop → stop MediaProjection and foreground service, finalize file, save metadata, then navigate to `media`.
- System revokes projection → stop pipeline, finalize safely if possible, update status, navigate to a stopped state.
- Storage error → stop safely and show error.
- User navigates elsewhere → capture may continue only under the user-approved foreground-service session and with required system disclosure; the notification remains visible.

**Must not:**
- Start on device unlock.
- Hide the Android notification.
- Hide privacy indicators.
- Capture protected content by bypassing Android protections.

#### F04. Capture Result
**Presentation:** Result screen or success panel after recording stops.

**UI:**
- “Recording saved” only if file finalization succeeded.
- Duration and file size.
- Buttons: “View in Media”, “Record again”, “Done”.

**Failure behavior:**
- If file save failed, say “Recording could not be saved” and explain the reason.
- Never display a success message for a missing file.

---

### Group G — Camera capture

#### G01. Camera Capture
**Route:** `camera_capture`

**UI:**
- Visible live preview.
- Front/rear camera switch if supported.
- Shutter button.
- Optional video mode only if implemented and clearly labelled.
- Permission/help control.
- Exit/back control.

**Actions:**
- First open → request camera runtime permission in context.
- Permission granted → start visible preview.
- Shutter → take photo and save to local app storage.
- Lens switch → switch CameraX lens if available.
- Permission denied → show rationale and Android Settings shortcut where appropriate.
- Back → stop camera and return to originating screen.

**Restrictions:**
- No background camera launch.
- No capture triggered by screen lock/unlock.
- No hidden camera preview.
- Do not promise simultaneous front/rear camera capture on all devices.

#### G02. Camera Review
**Route:** `camera_review/{captureId}`

**UI:**
- Captured image preview.
- Date/time and file size.
- Buttons: “Save”, “Retake”, “Delete”.

**Actions:**
- Save → confirm local media record and navigate to `media`.
- Retake → return to `camera_capture`.
- Delete → confirmation and remove temporary capture.
- Back → return to camera only if the temporary file is safely retained; otherwise ask before discarding.

---

### Group H — Privacy and permissions

#### H01. Privacy Center
**Route:** `privacy_center`

**UI:**
- Local-only storage statement.
- Permission/capability cards.
- Each card shows state and purpose.
- Last checked time.

**Cards:**
- Usage Access.
- Camera.
- Microphone (only if an audio feature is included).
- Notifications.
- Screen capture (session-based consent state).

**Actions:**
- Tap card → `permission_details/{permissionKey}`.
- Open settings → Android system Settings page.
- Refresh → re-check actual states.

#### H02. Permission Details
**Route:** `permission_details/{permissionKey}`

**UI:**
- Permission name.
- Purpose.
- Data accessed.
- What WTMP does not access.
- Current status.
- “Open Android Settings” where applicable.
- “Not now”.

**Rules:**
- Request permission only when the user invokes the related feature.
- Never request all permissions at first launch.
- Explain that Android may revoke or restrict access.
- On return from Settings, refresh actual state.

---

### Group I — Settings and account-free data management

#### I01. Settings
**Route:** `settings`

**Sections:**
- Appearance.
- Privacy & permissions.
- App lock.
- Usage reports.
- Media settings.
- Storage manager.
- Data management.
- About.

**Actions:**
- Appearance → `appearance_settings`.
- Privacy → `privacy_center`.
- App lock → `app_lock`.
- Usage settings → `usage_settings`.
- Media settings → `media_settings`.
- Storage → `storage_manager`.
- Data management → `data_management`.
- About → `about`.

#### I02. Appearance Settings
**Route:** `appearance_settings`

**Options:**
- System default.
- Light.
- Dark.

**Actions:**
- Select option → save to DataStore and apply immediately.
- Back → `settings`.

#### I03. Usage Settings
**Route:** `usage_settings`

**Options:**
- Usage Access status.
- Open Android Usage Access settings.
- Default report range.
- Refresh usage data.

**Rules:**
- Do not include unsupported “always monitor” controls.
- Back → `settings`.

#### I04. Media Settings
**Route:** `media_settings`

**Options:**
- Default private storage explanation.
- Export behavior.
- Retention setting, off by default.
- Media sorting preference.

**Rules:**
- No automatic deletion unless the user explicitly enables and configures a retention policy.
- Back → `settings`.

#### I05. Storage Manager
**Route:** `storage_manager`

**UI:**
- Total WTMP storage.
- Photos size.
- Screen recordings size.
- File count.
- Largest items list.
- Manage/delete actions.

**Actions:**
- Tap item → `media_details/{mediaId}`.
- Select and delete → confirmation.
- Export → Android Sharesheet/Storage Access Framework.
- Back → `settings` or Home depending on origin.

#### I06. Data Management
**Route:** `data_management`

**Options:**
- Export activity summaries.
- Export app catalogue metadata.
- Clear activity history.
- Delete selected media.
- Delete all WTMP data.

**Delete all flow:**
1. Show what will be deleted.
2. Explain that deletion is permanent.
3. Require explicit confirmation.
4. Delete local media and database records safely.
5. Preserve app settings only if the user chose that option.
6. Show completion only after verification.

#### I07. App Lock
**Route:** `app_lock`

**UI:**
- Enable/disable app lock.
- Set/change PIN.
- Biometric/device credential option if available.
- Auto-lock preference.
- Recovery guidance.

**Rules:**
- Never store plaintext PIN.
- Use Android Keystore-backed protection and platform authentication.
- Avoid a recovery design that permanently traps the owner outside their own data.

#### I08. About
**Route:** `about`

**UI:**
- App name and logo.
- Version name/code.
- Build number.
- Android version.
- Local-first statement.
- Privacy policy.
- Open-source licenses.

#### I09. Privacy Policy
**Route:** `privacy_policy`

**UI:**
- Plain-language data collection statement.
- Local storage details.
- Permissions and their purposes.
- Capture disclosures.
- Export/deletion instructions.
- Third-party/network statement: no cloud upload in the local-only release.

---

## 5. Permission and system-return flows

### Usage Access flow
```mermaid
flowchart TD
    A[Activity screen] --> B[Usage Access explanation]
    B --> C[Open Android Settings]
    C --> D[User changes access]
    D --> E[Return to WTMP]
    E --> F[Re-check permission]
    F --> G{Granted?}
    G -- Yes --> H[Load available usage data]
    G -- No --> I[Show permission-needed state]
```

### Camera permission flow
```mermaid
flowchart TD
    A[User taps Camera] --> B{Permission granted?}
    B -- Yes --> C[Visible camera preview]
    B -- No --> D[Explain permission]
    D --> E[Android runtime permission]
    E --> F{Granted?}
    F -- Yes --> C
    F -- No --> G[Camera unavailable state]
```

### Screen capture flow
```mermaid
flowchart TD
    A[User taps Screen Capture] --> B[Capture explanation]
    B --> C[Android MediaProjection consent]
    C --> D{User approves?}
    D -- No --> E[Return with not-started state]
    D -- Yes --> F[Start compliant foreground service]
    F --> G[Visible system notification and capture UI]
    G --> H[User or system stops capture]
    H --> I[Finalize local media]
    I --> J{File saved?}
    J -- Yes --> K[Show saved result]
    J -- No --> L[Show save failure]
```

---

## 6. Back navigation matrix

| Current screen | Back destination |
|---|---|
| Welcome | Exit onboarding or remain at welcome |
| Privacy Promise | Welcome |
| Capability Overview | Privacy Promise |
| Home | Confirm exit only if appropriate; never delete data |
| Apps | Previous primary tab or Home |
| App Details | Apps |
| Activity | Previous primary tab or Home |
| Usage Details | Activity |
| Security Events | Activity |
| Event Details | Security Events |
| Media | Previous primary tab or Home |
| Media Details | Media |
| Capture Introduction | Origin screen |
| Active Capture | Keep capture session visible/active only under valid user-approved foreground service; back must not imply capture stopped |
| Camera Capture | Stop camera preview, return to origin |
| Camera Review | Camera Capture or confirm discard |
| Privacy Center | Settings or origin |
| Permission Details | Privacy Center |
| Storage Manager | Settings or Home |
| Settings subpage | Settings |
| About | Settings |
| Privacy Policy | Previous screen |

Android system dialogs and Settings screens follow Android's own Back behavior.

---

## 7. Global dialogs and bottom sheets

### DLG01 — Confirm delete
Used for permanent deletion of media or event history.
- Cancel.
- Delete.

### DLG02 — Exit app
Only if needed at Home.
- Stay.
- Exit.
Do not imply that exiting the app stops an already active, valid foreground capture; show the capture status and provide the stop control.

### DLG03 — Permission rationale
Explain one permission at a time.
- Continue.
- Not now.

### DLG04 — Filter sheet
Used in Apps, Activity, and Media.
- Apply.
- Reset.
- Close.

### DLG05 — Export confirmation
Explain the destination and that the user is sharing/exporting data outside WTMP.
- Continue to Android share/save UI.
- Cancel.

### DLG06 — Clear history confirmation
Explain which records will be removed and whether media files are included. Never conflate clearing history with deleting media.

---

## 8. Navigation state and data contracts

Each detail route must receive a stable identifier, not a display label:
- App details: package name.
- Usage details: package name plus selected date range in saved state.
- Event details: event ID.
- Media details: media ID.
- Permission details: permission key.

Use repositories as the single source of truth:
- `AppRepository`
- `UsageRepository`
- `SecurityEventRepository`
- `MediaRepository`
- `PermissionRepository`
- `SettingsRepository`

UI screens observe state from ViewModels. Avoid direct database or camera operations inside composables.

### Required screen state model
Each screen should expose:
- `Loading`
- `Content`
- `Empty`
- `PermissionRequired`
- `Restricted`
- `Error`

Use sealed UI state classes where appropriate.

---

## 9. AI Studio implementation checklist

AI Studio must implement the navigation in the following order:

1. Create route definitions and a single NavHost.
2. Build the five primary tabs and bottom navigation.
3. Build onboarding and first-run state.
4. Build Home using real local repositories.
5. Build Apps and App Details.
6. Build Activity, Usage Details, Security Events, Event Details.
7. Build Media Library, Media Details, deletion/export flows.
8. Build Privacy Center and permission details.
9. Build screen capture explanation and MediaProjection flow.
10. Build visible CameraX capture and review.
11. Build Settings, Storage Manager, App Lock, About, and Privacy Policy.
12. Add loading, empty, permission, restricted, and error states to every relevant screen.
13. Test all buttons, back actions, system-return flows, and process recreation.

### Do not use placeholder navigation
- No button may point to an empty screen.
- No tab may be decorative only.
- No fake “success” snackbar.
- No route may silently discard user input or selected media.
- If a module is not implemented yet, show a clearly labelled development placeholder only in debug builds; do not ship it as a working feature.

---

## 10. End-to-end acceptance tests

### First launch
- Fresh install opens Splash.
- Onboarding appears.
- User can continue without granting optional permissions.
- Home opens and shows honest empty states.

### App catalogue
- Apps tab opens.
- Search works.
- Filter and sort work.
- App details show correct package name and available metadata.
- Restricted packages are not falsely shown as fully scanned.

### Usage
- Without Usage Access, explanatory state appears.
- After enabling access in Android Settings and returning, the app refreshes.
- Usage values are OS-provided and correctly labelled.
- No private in-app content appears.

### Media
- Empty state appears before captures.
- Saved local media appears after successful user capture.
- Playback works for supported formats.
- Export uses Android system sharing.
- Delete confirmation works and the file is actually removed.

### Screen capture
- User must tap Start.
- Android consent is shown.
- Denial does not start capture.
- Approval starts a compliant foreground service and visible notification.
- Stop ends capture.
- Saved result appears only after file verification.
- System revocation stops the capture safely.

### Camera
- User opens Camera screen.
- Permission is requested in context.
- Preview is visible.
- User presses shutter.
- Image is saved locally and appears in Media.
- Leaving screen closes camera use.

### Settings and deletion
- Theme persists after restart.
- Permission status refreshes.
- Storage numbers match local files.
- Clear history and delete media are separate operations.
- Delete-all requires confirmation and verifies completion.

---

## 11. Final navigation definition

WTMP V2 navigation must be predictable, shallow, and consistent. Users should always know which section they are in, how to return, what a permission enables, whether capture is active, and where saved files are stored.

**Non-negotiable:** No secret recording route, no unlock-triggered camera/recording route, no hidden notification route, no Accessibility-based monitoring route, and no fake app-usage or security-event screens.
