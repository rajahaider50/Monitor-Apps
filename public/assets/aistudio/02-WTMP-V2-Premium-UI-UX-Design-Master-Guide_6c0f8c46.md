# WTMP V2 — Premium UI/UX Design Master Guide
**Document:** 02 — Premium UI/UX Design System  
**Version:** 2.0  
**Product:** Native Android, local-first device activity and media manager  
**Target:** Android 12 / API 31 and newer  
**Design direction:** Premium, calm, privacy-first, modern Android  
**Primary layout:** Phone-first, responsive, accessible

---

## 1. Design vision

Create a polished Android application that feels like a premium security and device-management product. The interface should be modern and visually confident without looking like a surveillance tool.

The UI must communicate three things immediately:

1. What information is available.
2. Which permissions or capture sessions are active.
3. Where the user's data is stored and how to control or delete it.

Never use visual tricks to imply invisible recording. Recording and camera states must be clear, honest, and consistent with Android system indicators and notifications.

### Design personality
- Premium, minimal, calm, trustworthy.
- Clear hierarchy and generous spacing.
- Dark theme as the default visual direction.
- Full light-theme support.
- Subtle motion, not excessive animation.
- Real icons, not emoji.
- Familiar Android interaction patterns.
- No fake system warnings, fake privacy indicators, or misleading status badges.

---

## 2. Brand identity

### Working product name
**WTMP V2**

### Suggested descriptor
**Private Device Activity**

### Brand voice
Use concise, neutral language:
- “Your device activity”
- “Usage summary”
- “Screen capture”
- “Camera capture”
- “Saved on this device”
- “Permission required”
- “Capture stopped”

Avoid alarming or accusatory language such as:
- “Intruder detected” without reliable evidence.
- “Someone is spying on you” without evidence.
- “Secret recording.”
- “Invisible camera.”
- “Guaranteed protection.”

### Logo direction
Create a simple geometric shield/phone mark:
- A rounded rectangular phone silhouette.
- A small shield or check motif.
- Flat vector geometry.
- No camera-eye imagery that suggests covert surveillance.
- Must remain legible at 24 dp and as a launcher icon.
- Provide adaptive icon foreground/background assets.

The logo is a product mark only. It must not imitate Android's green camera/microphone privacy dot or system recording icon.

---

## 3. Colour system

Use semantic colour tokens. Do not hard-code colours throughout screens.

### Dark theme — default

| Token | Suggested value | Purpose |
|---|---:|---|
| `background` | `#0B0F14` | Main app background |
| `surface` | `#121923` | Cards and panels |
| `surfaceElevated` | `#1A2430` | Dialogs and elevated surfaces |
| `surfaceVariant` | `#202B38` | Secondary containers |
| `primary` | `#70A7FF` | Main actions and selected states |
| `primaryContainer` | `#203B61` | Selected/tonal containers |
| `secondary` | `#8DD9C5` | Secondary emphasis |
| `textPrimary` | `#F3F6FA` | Main text |
| `textSecondary` | `#AAB6C5` | Supporting text |
| `outline` | `#344252` | Borders and dividers |
| `success` | `#55B889` | Confirmed success |
| `warning` | `#E9B45B` | Caution and permission attention |
| `error` | `#F07878` | Destructive/error state |

### Light theme

| Token | Suggested value | Purpose |
|---|---:|---|
| `background` | `#F5F7FA` | Main app background |
| `surface` | `#FFFFFF` | Cards and panels |
| `surfaceElevated` | `#FFFFFF` | Dialogs |
| `surfaceVariant` | `#EAF0F6` | Secondary containers |
| `primary` | `#245FA8` | Main actions |
| `primaryContainer` | `#DCEBFF` | Selected/tonal containers |
| `secondary` | `#267B68` | Secondary emphasis |
| `textPrimary` | `#17212D` | Main text |
| `textSecondary` | `#536273` | Supporting text |
| `outline` | `#D2DBE5` | Borders and dividers |
| `success` | `#217A50` | Confirmed success |
| `warning` | `#94600C` | Caution |
| `error` | `#B3261E` | Destructive/error state |

### Colour rules
- Use semantic tokens rather than raw values in components.
- Verify WCAG contrast for text and controls.
- Do not use colour alone to indicate state; pair it with text and an icon.
- Red is reserved for destructive actions or actual errors.
- Amber means attention is needed, not that a threat has been detected.
- Never draw a fake green Android privacy indicator. The OS owns that indicator.

---

## 4. Typography

Use Android's system font (Roboto) or a compatible sans-serif family.

Suggested type scale:

| Style | Size | Weight | Use |
|---|---:|---|---|
| Display | 30 sp | Bold | Key dashboard figure |
| Headline | 24 sp | SemiBold | Screen title |
| Title large | 20 sp | SemiBold | Main section title |
| Title medium | 16 sp | SemiBold | Card title |
| Body large | 16 sp | Normal | Main content |
| Body | 14 sp | Normal | Supporting content |
| Label | 12 sp | Medium | Metadata |
| Caption | 11 sp | Normal | Secondary metadata only |

Rules:
- Respect Android font scaling.
- Avoid tiny text for important information.
- Use tabular numerals for durations and storage sizes where available.
- Use sentence case, not all-caps headings.
- Do not truncate package names without a way to view the full value.

---

## 5. Spacing, shape, and elevation

Use a consistent 4 dp spacing base.

Suggested spacing tokens:
- `space4 = 4 dp`
- `space8 = 8 dp`
- `space12 = 12 dp`
- `space16 = 16 dp`
- `space20 = 20 dp`
- `space24 = 24 dp`
- `space32 = 32 dp`

Suggested corner radii:
- Small controls: 10 dp.
- Standard cards: 16 dp.
- Large feature cards: 20 dp.
- Bottom sheets/dialogs: 24 dp top corners.
- Pills/chips: fully rounded.

Elevation:
- Prefer tonal surface changes over heavy shadows.
- Use subtle elevation only for menus, dialogs, and floating controls.
- Avoid glowing neon borders and excessive gradients.

---

## 6. Iconography and assets

### Required icon style
Use Material Symbols or Material Icons with a consistent outlined/rounded style. Use vector drawables or Compose-compatible vector assets.

Suggested mappings:
- Home: `home`
- App catalogue: `apps`
- Activity: `timeline`
- Media: `video_library` or `perm_media`
- Settings: `settings`
- Privacy: `shield`
- Permission: `verified_user` or `security`
- Camera: `photo_camera`
- Screen capture: `screen_record` where available, otherwise an appropriate screen icon
- Play: `play_arrow`
- Pause: `pause`
- Stop: `stop`
- Delete: `delete`
- Export/share: `ios_share` or `share`
- Search: `search`
- Filter: `filter_list`
- Storage: `storage`
- App details: `info`
- Warning: `warning`
- Success: `check_circle`
- Error: `error`

Do not rely on emoji for navigation or feature icons.

### Installed-app icons
- Use the actual launcher icon returned by Android PackageManager where visible and available.
- Do not substitute a generic icon when a real icon can be loaded.
- Use a neutral placeholder only if the OS does not expose an icon.
- Cache icons carefully and refresh when app metadata changes.
- Never download app icons from an external service.

### Asset quality
- Provide adaptive launcher icon foreground/background.
- Provide monochrome icon if the Android launcher supports themed icons.
- Keep SVG/vector source assets in the project.
- Ensure icons remain clear at 20, 24, and 32 dp.
- Do not use screenshots of another app as UI assets.

---

## 7. App navigation

Use a bottom navigation bar with five destinations:

1. Home
2. Apps
3. Activity
4. Media
5. Settings

### Navigation behavior
- Preserve each tab's navigation state where practical.
- Use clear selected and unselected icon states.
- Show text labels at all times for clarity.
- Respect Android back navigation.
- Do not put destructive actions in the bottom navigation.
- Use a top app bar with the current screen title and relevant actions.
- On compact widths, avoid crowded action icons; move secondary actions into an overflow menu.

### Top app bar
- Leading: screen title or back arrow.
- Trailing: only context-relevant actions such as search, filter, or help.
- Avoid placing permission requests directly in the app bar.
- Show a small local-storage label or privacy shortcut only where it does not clutter the screen.

---

## 8. Screen-by-screen UI specifications

### 8.1 Splash screen
Purpose: establish brand and load app state.

Elements:
- WTMP V2 logo.
- Product name.
- Descriptor: “Private Device Activity”.
- Subtle progress indicator only if initialization takes noticeable time.

Rules:
- Keep brief.
- Do not show fake scanning or fake security checks.
- Do not request permissions on the splash screen.

### 8.2 Onboarding — welcome
Elements:
- Product mark.
- Headline: “Understand your device activity.”
- Short description: “Review app usage, manage your permissions, and save captures you choose to create.”
- Primary button: “Get started”.
- Secondary link: “Privacy & data”.

### 8.3 Onboarding — privacy promise
Use three concise cards:
- “Stored on this device” — app data remains local by default.
- “You control capture” — recording starts only through clear user action and Android consent.
- “Review and delete” — view, export, and delete your saved items.

Include a link to the full privacy explanation.

### 8.4 Permission introduction
Do not request every permission at once.

Show a list of optional capabilities:
- App usage reports — requires Usage Access in Android settings.
- Screen capture — Android system consent is requested when starting a session.
- Camera capture — camera permission is requested when the user opens the camera feature.
- Notifications — explain why Android may require them for ongoing foreground work.

Each item includes:
- Feature description.
- Why it is needed.
- Current state.
- “Set up” or “Not now”.

### 8.5 Home dashboard
Layout from top to bottom:
1. Top app bar with WTMP V2.
2. Greeting or neutral title: “Device overview”.
3. Privacy/status card:
   - “Local-only storage”
   - “Usage access: On/Off”
   - “Capture: Not active / Active”
4. Main metric cards:
   - App usage today.
   - Apps in catalogue.
   - Saved media.
5. Quick action row:
   - Scan apps.
   - View activity.
   - Screen capture.
   - Camera.
6. Recent activity list.
7. Local storage summary.

Design notes:
- Do not display invented totals.
- If data is unavailable, show “Enable Usage Access to view app usage”.
- If a capture session is active, display a clear in-app state and the system notification remains visible.
- Make the capture stop action easy to find.

### 8.6 Apps screen
Top:
- Title “Apps”.
- Search field.
- Filter button.

Filter chips:
- All visible apps.
- User apps.
- System apps.
- Recently used (only if usage data is available).

App row:
- Actual launcher icon.
- App display name.
- Package name in smaller secondary text.
- Optional usage duration if available.
- Overflow action: App details.

App details page:
- App icon and display name.
- Full package name with copy action.
- Version details where available.
- Usage summary if permitted.
- Metadata availability note.
- Do not display or extract private in-app content.

### 8.7 Activity screen
Header:
- “Activity”.
- Date selector.
- Range filter: Today, 7 days, 30 days (where supported).

Summary card:
- Total observed foreground usage.
- Number of apps with available usage data.
- Last refresh time.

Timeline:
- App icon.
- App name.
- Observed usage duration.
- Time range where the OS provides it.

Details:
- Daily/weekly chart with accessible labels.
- List alternative to charts.
- Clear note: “Usage data is provided by Android. It does not show what you viewed or typed inside an app.”

Empty state:
- Title: “Usage access is not enabled”.
- Explanation.
- Button: “Open usage access settings”.
- Secondary: “Learn more”.

### 8.8 Security events screen
Header: “Security events”.

Event row:
- Event icon.
- Event title.
- Timestamp.
- Short explanation.
- Source/reliability label when relevant.

Examples:
- “Screen capture started by you”.
- “Camera permission granted”.
- “App catalogue refreshed”.
- “Media exported”.
- “Media deleted”.

Do not show unsupported lock/unlock events as if they were guaranteed. If a device-specific signal is used, clearly mark it as best-effort.

### 8.9 Screen capture setup
Before the system dialog, show an explanation page or bottom sheet:
- “You are about to share/record your screen.”
- “Android will show its system capture prompt.”
- “A visible system notification and privacy controls may remain active.”
- “Some protected screens may appear blank.”
- Button: “Continue to Android prompt”.
- Cancel action.

After permission is granted:
- Show a capture session screen.
- Clear “Screen capture active” label.
- Elapsed time.
- File size if safely available.
- Stop button.
- Pause only if the implementation and Android version support it reliably.
- Explain that Android's notification and system controls remain available.

Do not offer a “hide notification” option.

### 8.10 Camera capture
Layout:
- Visible camera preview.
- Front/rear lens switch where supported.
- Shutter button.
- Optional video mode only if explicitly implemented and clearly disclosed.
- Permission status and help.
- Preview/review screen after capture.

Never open the camera silently or automatically from a lock event.

### 8.11 Media library
Top:
- Title “Media”.
- Search.
- Sort/filter.

Tabs:
- Screen recordings.
- Photos.

Media card:
- Thumbnail.
- File title or generated neutral filename.
- Date.
- Duration for video.
- File size.
- Selection control.

Media detail:
- Video/image preview.
- Metadata.
- Export/share.
- Delete.
- Confirm before permanent deletion.

Empty state:
- “No saved media yet”.
- Explain that media appears after the user creates a capture.

### 8.12 Privacy center
Use grouped permission cards:
- Usage Access.
- Camera.
- Microphone (only if audio feature exists).
- Notifications.
- Screen capture (session-based system consent).

Each card:
- Permission/capability name.
- Status.
- What it enables.
- Why it is requested.
- Settings shortcut if applicable.

Use plain wording. Do not imply that enabling a permission means all features run continuously.

### 8.13 Storage manager
Show:
- Total local media size.
- Screen recordings size.
- Photos size.
- Number of files.
- Largest files list.
- Export options.
- Delete selected.
- Clear history.

Permanent deletion requires a confirmation dialog that identifies what will be deleted.

### 8.14 App lock
Show:
- Enable/disable app lock.
- Set or change PIN.
- Use biometrics/device credential where available.
- Recovery guidance.
- Auto-lock timing options.

Do not store a plaintext PIN. Keep the recovery flow clear and avoid trapping the owner outside their own data.

### 8.15 Settings
Sections:
- Appearance: System, Light, Dark.
- Privacy and permissions.
- App lock.
- Usage reports.
- Media storage.
- Retention controls.
- Export local data.
- Clear activity history.
- Delete all app data.
- About WTMP V2.
- Open-source licenses.
- Privacy policy.

### 8.16 About screen
Show:
- App logo and name.
- Version name and version code.
- Android version.
- Build information.
- Local-only data statement.
- Open-source licenses.
- Privacy policy.
- Support/feedback route only if a real route exists.

---

## 9. Reusable component library

Create reusable Compose components rather than custom one-off layouts.

Required components:
- `WtmpTopAppBar`
- `WtmpBottomNavigation`
- `WtmpPrimaryButton`
- `WtmpSecondaryButton`
- `WtmpIconButton`
- `WtmpStatusCard`
- `WtmpMetricCard`
- `WtmpPermissionCard`
- `WtmpAppListItem`
- `WtmpActivityListItem`
- `WtmpMediaGridItem`
- `WtmpEmptyState`
- `WtmpErrorState`
- `WtmpLoadingState`
- `WtmpConfirmDialog`
- `WtmpFilterChip`
- `WtmpSectionHeader`
- `WtmpStorageBar`
- `WtmpCaptureSessionCard`

Every component must support dark and light themes, accessibility semantics, and appropriate content descriptions.

---

## 10. Interaction and motion design

Use short, purposeful transitions:
- Screen transition: subtle fade/slide, approximately 180–250 ms.
- Button press: small tonal/ripple feedback.
- Card expansion: smooth height/alpha transition.
- Loading: standard progress indicator.
- Delete: confirmation dialog, then short removal animation.
- Charts: animate on first appearance only; respect reduced-motion preferences where possible.

Avoid:
- Flashing effects.
- Continuous pulsing that suggests an emergency.
- Fake scanning animations.
- Fake live recording waveforms when no capture is active.
- Animations that delay essential controls.

---

## 11. Charts and data visualization

Charts must be truthful and accessible.

Usage chart:
- Daily foreground usage.
- Clearly labelled units (minutes/hours).
- Date labels.
- No extrapolated or invented values.
- Provide a text/list equivalent.

Storage chart:
- Photos.
- Screen recordings.
- Other WTMP data.

Security event timeline:
- Chronological event list.
- Show source and reliability.

Do not use charts to imply surveillance coverage beyond the data Android actually supplies.

---

## 12. Responsive layout

Primary target is portrait phones.

Requirements:
- Support narrow phones and larger phones.
- Respect display cutouts, status bars, navigation bars, and edge-to-edge layout requirements for the selected target SDK.
- Use adaptive navigation patterns on tablets if feasible.
- Avoid fixed pixel positioning.
- Use dp/sp units.
- Keep important controls reachable with one hand.
- Use scrollable content where needed.
- Support landscape for media playback and screen capture where practical.
- Do not allow text/buttons to overlap at large font scales.

---

## 13. Accessibility requirements

- TalkBack labels for every meaningful icon-only control.
- Minimum touch target around 48 dp.
- Sufficient text/background contrast.
- Support system font scaling.
- Avoid colour-only status indicators.
- Keyboard navigation where applicable.
- Meaningful focus order.
- Accessible chart summaries.
- Do not put essential instructions only inside images.
- Respect animation and motion accessibility settings.

---

## 14. UI states and copywriting

Every data-driven screen must implement:
- Loading.
- Content.
- Empty.
- Permission needed.
- Permission denied.
- Restricted by Android.
- Unsupported device.
- Error.
- Offline (only if a network-dependent feature is later added).

Recommended status copy:
- “Usage access is off.”
- “Android permission required.”
- “Screen capture is not active.”
- “Screen capture active — Android system controls are available.”
- “Camera permission is off.”
- “This feature is restricted on this device.”
- “No usage data is available for this period.”
- “Saved locally on this device.”
- “Export selected items?”
- “Delete permanently?”

Never say:
- “Recording secretly.”
- “Invisible recording active.”
- “All phone activity captured.”
- “Intruder confirmed” without reliable evidence.

---

## 15. Design QA checklist

Before approving a screen, verify:

### Visual quality
- [ ] Correct dark and light theme.
- [ ] Consistent spacing and corner radius.
- [ ] No emoji used as UI icons.
- [ ] Genuine app launcher icons shown where available.
- [ ] Typography hierarchy is consistent.
- [ ] No clipping or overlapping.
- [ ] Status is conveyed by text and icon, not colour alone.

### Interaction
- [ ] Buttons perform their stated actions.
- [ ] Back navigation works.
- [ ] Search and filters work.
- [ ] Dialogs can be dismissed appropriately.
- [ ] Destructive actions require confirmation.
- [ ] Empty/loading/error states exist.

### Privacy and honesty
- [ ] Capture state is visible.
- [ ] Android notification/system indicator is not hidden.
- [ ] Permission rationale is clear.
- [ ] No fake data or fake scanning.
- [ ] No secret camera/screen capture.
- [ ] Local storage status is accurate.

### Accessibility
- [ ] TalkBack labels.
- [ ] 48 dp touch targets.
- [ ] Large font scale.
- [ ] Contrast checked.
- [ ] Chart text alternatives.

---

## 16. AI Studio implementation instructions

Use this document as the authoritative visual design specification.

The implementation assistant must:

1. Inspect the existing project before changing files.
2. Use native Kotlin and Jetpack Compose; do not build a web page and wrap it as the Android app.
3. Implement a central Material 3 theme with semantic colour tokens.
4. Implement reusable Compose components listed in this document.
5. Implement all screens with real navigation and working state.
6. Use actual Android launcher icons for installed apps.
7. Use vector icons from a consistent licensed icon set; never substitute emoji.
8. Support Android 12 / API 31 and newer, with feature-level compatibility handling.
9. Implement dark, light, and system themes.
10. Support accessibility and font scaling.
11. Use real database values; do not leave fake dashboard metrics in the final build.
12. Every button must work or be explicitly marked as unavailable/not implemented during development.
13. Do not create hidden recording UI or controls to suppress Android system notifications/indicators.
14. Do not claim that a screen is complete until it has been tested on an emulator or device.
15. Keep UI code separate from repositories, data sources, and platform services.

### Visual acceptance test
The app should look like a cohesive, release-quality Android product. The dashboard, app list, activity report, media gallery, permission center, and settings must share the same design system. A screenshot of any screen should visibly belong to the same application.

---

## 17. Final design definition

WTMP V2 should present a premium, calm, privacy-first Android experience. It must make device activity understandable without claiming access to private in-app content. It must make user-initiated capture obvious, preserve Android's required recording disclosures, and keep local media and controls easy to review and manage.

**Design non-negotiables:** real icons, no emoji icons, responsive Compose UI, dark and light themes, accessible controls, honest data states, visible capture status, and no deceptive or hidden recording interface.
