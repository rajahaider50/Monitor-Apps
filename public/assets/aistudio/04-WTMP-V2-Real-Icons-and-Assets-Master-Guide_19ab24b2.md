# WTMP V2 — Real Icons & Assets Master Guide
**File:** 04  
**Purpose:** Production-ready visual asset specification for WTMP V2  
**Platform:** Native Android 12+  
**Implementation direction:** Kotlin + Jetpack Compose + Android resource system  
**Product principle:** Use real, consistent, accessible assets. Do not use emoji as interface icons.

---

## 1. Asset goals

WTMP V2 should feel like a polished Android application rather than a web page or a collection of unrelated screens.

Every visual asset must follow these principles:

1. **Native-first:** Prefer Android vector resources and Material Symbols rendered through Compose.
2. **Consistent:** Use one icon family and a small, deliberate set of weights and sizes.
3. **Accessible:** Every meaningful icon-only control must have an accessibility description.
4. **Adaptive:** Support light theme, dark theme, different screen densities, and Android 12+ launcher behavior.
5. **Honest:** Icons must not imply that a permission, recording, or monitoring operation is active when it is not.
6. **Local and private:** Installed-app icons should be read from Android's package manager where available, not uploaded to a server.
7. **Copyright-aware:** Do not copy another app's logo, brand artwork, screenshots, or proprietary illustrations into WTMP V2.

Do not use emoji, text characters, or decorative Unicode symbols as substitutes for production interface icons.

---

## 2. Approved icon system

### 2.1 Primary choice

Use **Material Symbols** as the primary icon vocabulary, preferably the Outlined style for ordinary navigation and controls. Use Filled variants only for selected navigation states or clear emphasis.

Official reference:
- Material Symbols: https://fonts.google.com/icons
- Android vector drawable guidance: https://developer.android.com/develop/ui/views/graphics/vector-drawable-resources
- Jetpack Compose Material icons: https://developer.android.com/develop/ui/compose/graphics/images

Use the current stable AndroidX Compose Material 3 dependencies compatible with the project's selected Kotlin and Compose versions. Do not add a huge icon dependency merely to access a handful of icons. Prefer the project's existing Material icon dependency or add only the required icon artifacts.

### 2.2 Icon vocabulary

Use these Material Symbols names or the closest exact supported Material icon equivalents. Confirm that each symbol exists in the chosen library version before implementation.

| App area / action | Preferred symbol |
|---|---|
| Home | `home` |
| Installed applications | `apps` |
| Activity history | `history` |
| Media library | `perm_media` |
| Camera | `photo_camera` |
| Screen recording | `screen_record` |
| Settings | `settings` |
| Privacy and permissions | `privacy_tip` |
| Security / app lock | `lock` |
| Search | `search` |
| Filter | `filter_list` |
| Sort | `sort` |
| More actions | `more_vert` |
| Back | `arrow_back` |
| Close | `close` |
| Add | `add` |
| Edit | `edit` |
| Delete | `delete` |
| Share / export | `share` |
| Download / save | `download` |
| Play | `play_arrow` |
| Pause | `pause` |
| Stop | `stop` |
| Video | `videocam` |
| Image / photo | `image` |
| Folder | `folder` |
| File | `insert_drive_file` |
| Calendar | `calendar_month` |
| Clock / time | `schedule` |
| Battery | `battery_full` |
| Storage | `storage` |
| Information | `info` |
| Help | `help` |
| Warning | `warning` |
| Error | `error` |
| Success | `check_circle` |
| Permission granted | `verified_user` |
| Permission not granted | `shield` |
| Visibility | `visibility` |
| Hide password | `visibility_off` |
| Refresh | `refresh` |
| Empty state | `inventory_2` |
| App details | `info` |
| Open app | `open_in_new` |

**Important:** A symbol name in this table is a design reference, not a guarantee that a particular Compose artifact exposes a Kotlin property with that exact name. Verify imports and available symbols during implementation. If unavailable, use an equivalent Material Symbol or create a small VectorDrawable from a properly licensed source.

### 2.3 Style rules

- Default UI icon size: **24 dp**.
- Compact secondary icon: **20 dp**.
- Large feature or empty-state icon: **40–56 dp**, depending on layout.
- Minimum interactive touch target: **48 × 48 dp**.
- Keep optical alignment consistent; do not scale icons non-uniformly.
- Do not mix filled, outlined, hand-drawn, and 3D icon styles in the same interface.
- Use a consistent stroke/weight. Avoid very thin icons on dark backgrounds.
- Do not use an icon alone when the action could be misunderstood; add a label or tooltip.

---

## 3. Compose icon implementation

### 3.1 Reusable icon conventions

Create a small shared icon layer rather than importing arbitrary icon variants throughout the app.

Suggested structure:

```text
app/src/main/java/<package-name>/
  ui/
    components/
      WtmpIcon.kt
      WtmpIconButton.kt
      WtmpNavigationItem.kt
    theme/
      Color.kt
      Theme.kt
      Type.kt
```

Suggested implementation pattern:

```kotlin
@Composable
fun WtmpIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription
        )
    }
}
```

Adapt this example to the app's existing component architecture. Avoid duplicate wrappers if Material 3 already provides the needed behavior.

### 3.2 Accessibility requirements

- Icon-only buttons require a meaningful `contentDescription`.
- Decorative icons next to visible text should generally use `contentDescription = null` to avoid duplicate announcements.
- Use action-oriented descriptions, such as “Open settings” or “Delete selected item”.
- Do not announce an icon's visual shape when the user needs to know its function.
- Ensure focus order follows the visual reading order.
- Do not communicate state using colour alone. Combine colour with text, icon shape, or status labels.

---

## 4. App logo and brand assets

### 4.1 Logo direction

Create an original WTMP V2 identity. The logo should be simple enough to remain recognizable at small launcher sizes.

Suggested creative direction:
- A geometric shield or rounded-square outline representing privacy.
- A subtle central activity/radar or timeline motif.
- Clean, modern, minimal construction.
- No camera lens or recording indicator as the dominant mark; the app is a transparent activity and media utility, not a covert recorder.
- Avoid copying WTMP's existing Play Store logo or any other company's logo.

The logo must work:
- On a light background.
- On a dark background.
- As a single-colour monochrome mark.
- At small launcher icon sizes.
- Without the text “WTMP V2” when used as an Android launcher icon.

### 4.2 Logo variants to create

| Asset | Purpose |
|---|---|
| Primary logo | App About screen, documentation, optional onboarding |
| Light logo | Dark surfaces |
| Dark logo | Light surfaces |
| Monochrome logo | Android themed launcher icon |
| App icon foreground | Adaptive launcher icon |
| App icon background | Adaptive launcher icon |
| Small mark | Compact brand placement |

Keep the same core silhouette and proportions across all variants.

### 4.3 Wordmark

If a wordmark is used, write the product name exactly as:

**WTMP V2**

Use a clean sans-serif typeface consistent with the app typography. Do not bake the wordmark into the launcher icon; Android launcher icons should remain symbol-only.

---

## 5. Android launcher icon assets

Android 8.0 and later support adaptive icons. Android 12+ launchers may apply themed icon treatment when a monochrome layer is provided and the user enables themed icons.

### 5.1 Required resources

Create the following resources:

```text
app/src/main/res/
  mipmap-mdpi/
  mipmap-hdpi/
  mipmap-xhdpi/
  mipmap-xxhdpi/
  mipmap-xxxhdpi/
  drawable/
    ic_wtmp_foreground.xml
    ic_wtmp_monochrome.xml
  values/
    strings.xml
    colors.xml
  mipmap-anydpi-v26/
    ic_launcher.xml
    ic_launcher_round.xml
```

Use the Android Studio/Gradle resource conventions even if the project is being authored through Google AI Studio. The generated source project must contain valid Android resource files.

### 5.2 Adaptive icon layers

- **Foreground:** Original WTMP symbol, centered with safe padding.
- **Background:** A simple solid brand colour or restrained gradient if implemented as a valid drawable.
- **Monochrome:** Single-colour version of the same symbol, with transparent background.
- Keep important logo details within the adaptive icon safe zone; launchers may mask the icon into circles, squircles, or other shapes.
- Do not put small text, thin borders, or detailed illustrations in the launcher icon.

Example adaptive icon XML:

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/wtmp_icon_background" />
    <foreground android:drawable="@drawable/ic_wtmp_foreground" />
    <monochrome android:drawable="@drawable/ic_wtmp_monochrome" />
</adaptive-icon>
```

Confirm that the resource is compatible with the app's minimum SDK and Android resource tooling. If a resource attribute is unavailable to a lower API level, provide the appropriate versioned resource alternative.

### 5.3 Launcher icon quality checks

- Test circular, squircle, and rounded-square masks.
- Check both light and dark launcher backgrounds.
- Check Android themed icon rendering.
- Verify the symbol is centered and not clipped.
- Confirm that the icon remains identifiable at small sizes.
- Confirm that the app name is set separately in `strings.xml`.

---

## 6. Splash screen assets

Use the AndroidX SplashScreen API or the platform-supported splash screen behavior for the selected target SDK.

Requirements:
- Show the original WTMP symbol centered.
- Use a plain brand background with sufficient contrast.
- Do not create a long, artificial loading animation.
- Do not show fake progress if no measurable loading work is happening.
- Keep splash behavior brief and let the first screen render promptly.
- Respect system light/dark appearance where supported.
- Do not use a screenshot of the home screen as the splash screen.

The splash screen must not suggest that camera, microphone, or screen capture is running.

---

## 7. Installed application icons

WTMP V2 may show icons for applications installed on the user's device. These must be loaded from Android, not fabricated or fetched from an external logo service.

### 7.1 Correct source

Use Android `PackageManager` and package/application metadata to retrieve:
- Application label.
- Launcher/application icon where available.
- Package name.
- Launch intent where the app is launchable.

Use the current Android package visibility rules. Declare only the package visibility queries required by the app's actual feature set. Do not request broad package visibility without a valid, documented need and policy review.

### 7.2 Display behavior

- Show the real installed-app icon returned by Android.
- Show the app's user-facing label.
- Optionally show package name in a details view, not as the main title.
- If the icon cannot be loaded, show a neutral generic app icon.
- Do not replace a real app icon with a logo found through web search.
- Do not claim that every installed package is visible; Android package visibility restrictions may limit results.
- Clearly distinguish system apps, user-installed apps, and unavailable metadata only when the platform provides reliable information.

### 7.3 Performance and caching

- Load application icons off the main thread when the operation is expensive.
- Cache decoded icon data locally in memory or a bounded disk cache.
- Invalidate or refresh cache entries when package add, remove, replace, or change events are received.
- Avoid loading every high-resolution icon at once in a long list.
- Use lazy lists and stable item keys.
- Do not store unnecessary package metadata indefinitely.

---

## 8. Other image assets

### 8.1 Allowed asset categories

Use only assets that improve comprehension:
- Original WTMP logo artwork.
- Simple onboarding illustrations explaining visible permissions.
- Empty-state illustrations for an empty media library or activity list.
- Neutral placeholders for unavailable thumbnails.
- Optional user-selected media thumbnails.

### 8.2 Avoid

- Stock photos of people holding phones.
- Decorative 3D objects that make the interface feel inconsistent.
- Unlicensed artwork or copied app screenshots.
- Fake Android system permission dialogs.
- Fake recording indicators or privacy status indicators.
- Images that imply hidden recording or covert surveillance.
- Unnecessary backgrounds behind every card.

### 8.3 Empty-state illustrations

Empty-state illustrations should be optional and lightweight. Every empty state must also contain a clear text explanation and, where relevant, a next action.

Examples:
- “No activity data yet” with a simple history/timeline symbol.
- “No media saved” with a simple media-library symbol.
- “Permission needed” with a shield symbol and a button that opens the relevant system settings or permission request flow.

Do not imply that the app can access data before the user grants the relevant Android permission.

---

## 9. Image and drawable resource conventions

### 9.1 Naming

Use lowercase snake_case names for Android resources.

Examples:

```text
ic_home.xml
ic_apps.xml
ic_history.xml
ic_media.xml
ic_camera.xml
ic_screen_record.xml
ic_privacy.xml
ic_settings.xml
ic_empty_media.xml
ic_empty_activity.xml
ic_wtmp_foreground.xml
ic_wtmp_monochrome.xml
```

Rules:
- Prefix icons with `ic_`.
- Prefix illustrations with `ill_`.
- Prefix placeholders with `placeholder_`.
- Use descriptive names; avoid names such as `image1`, `new_icon`, or `final_logo_2`.
- Do not reuse one resource name for visually different assets.
- Keep source files and generated resources organized.

### 9.2 Density and sizing

Prefer vector assets for icons because Android can scale them cleanly across screen densities.

For raster assets, provide appropriate density variants:
- `mdpi`
- `hdpi`
- `xhdpi`
- `xxhdpi`
- `xxxhdpi`

Use dp for layout dimensions and sp for text. Do not set UI icon dimensions in raw pixels.

### 9.3 File formats

- **VectorDrawable XML:** UI icons and simple scalable marks.
- **PNG/WebP:** Complex transparent illustrations or raster artwork where needed.
- **JPEG:** Photographic content only when transparency is not required.
- **SVG:** Keep as a design/source format only unless the Android build pipeline explicitly converts it into supported Android resources. Android resource folders should contain valid supported formats.
- **Animated assets:** Avoid unnecessary animation. Use Compose animation for small interface transitions where it is more efficient and accessible.

Optimize raster assets and avoid shipping multiple redundant copies.

---

## 10. Colour and theme integration

Icons should normally inherit their tint from the Material 3 theme rather than having hard-coded colours.

Suggested semantic roles:
- Primary action: `primary`
- Secondary action: `onSurfaceVariant`
- Disabled: `onSurface` with appropriate disabled alpha
- Destructive action: `error`
- Success state: `tertiary` or a semantic success colour defined by the theme
- Warning state: semantic warning colour with adequate contrast

Rules:
- Use theme-aware tinting.
- Do not hard-code a dark-theme icon colour into a shared icon.
- Verify contrast in both themes.
- Do not use red as the default colour for every recording-related icon.
- A recording state must also have a readable text label and reflect the actual Android recording session state.

---

## 11. Camera, screen recording, and privacy-related visual language

The app's visual design must reinforce user awareness and consent.

### Camera
- Use a clearly labelled Camera screen.
- Show a visible preview and explicit capture control.
- Display camera permission state accurately.
- Never use a camera icon or illustration to imply background or hidden capture.

### Screen recording
- Use a clearly labelled “Screen recording” action.
- Explain that Android will show its own screen-capture consent flow.
- Show the active session state only after the user has granted consent and recording has actually started.
- Keep Android's required foreground-service notification and system privacy indicators visible.
- Provide an obvious stop control within the app where the platform design allows it.
- Do not draw a fake system notification or imitate Android's privacy indicator.

### Permissions
- Use distinct, understandable icons for camera, microphone, notifications, and usage access.
- Show “Allowed”, “Not allowed”, or “Limited” only when the app can verify the state.
- Link to the relevant Android settings page where appropriate.
- Never imply that a permission has been granted merely because the user tapped a button.

---

## 12. Asset directory proposal

Keep the project structure straightforward:

```text
app/src/main/
  AndroidManifest.xml
  java/<package-name>/
    ui/
      components/
      screens/
      theme/
  res/
    drawable/
      ic_home.xml
      ic_apps.xml
      ic_history.xml
      ic_media.xml
      ic_camera.xml
      ic_screen_record.xml
      ic_privacy.xml
      ic_settings.xml
      ic_wtmp_foreground.xml
      ic_wtmp_monochrome.xml
      ill_empty_media.xml
      ill_empty_activity.xml
    mipmap-anydpi-v26/
      ic_launcher.xml
      ic_launcher_round.xml
    mipmap-mdpi/
    mipmap-hdpi/
    mipmap-xhdpi/
    mipmap-xxhdpi/
    mipmap-xxxhdpi/
    values/
      colors.xml
      strings.xml
      themes.xml
```

This is a suggested organization. Follow Android Gradle Plugin conventions and the project's existing namespace and resource structure.

---

## 13. Required asset inventory

Before declaring the UI complete, verify the following:

| Asset | Required | Notes |
|---|---:|---|
| Original WTMP launcher icon | Yes | Adaptive icon |
| Monochrome launcher layer | Yes | Android themed icon support |
| Splash symbol | Yes | Reuse brand mark |
| Navigation icons | Yes | Consistent Material family |
| Home dashboard icons | Yes | Consistent with navigation |
| App-list fallback icon | Yes | Used only if package icon unavailable |
| Media placeholders | Yes | Neutral and accessible |
| Empty activity illustration/icon | Yes | Explain empty state |
| Empty media illustration/icon | Yes | Explain empty state |
| Permission icons | Yes | Clearly labelled |
| Camera icon | Yes | No covert-use implication |
| Screen recording icon | Yes | Explicit user-initiated use |
| About-screen logo | Recommended | Reuse primary mark |
| Onboarding illustrations | Optional | Keep simple and lightweight |

---

## 14. Google AI Studio implementation instructions

Paste the following implementation brief into Google AI Studio after providing Files 01–03:

> Implement File 04 — WTMP V2 Real Icons & Assets Master Guide as part of the existing native Android project.
>
> This must remain a real Android application using Kotlin and Jetpack Compose. Do not convert the project into a web app, HTML page, or WebView wrapper.
>
> First inspect the current project structure, Gradle configuration, Android manifest, Compose version, minimum SDK, and existing resources. Reuse existing dependencies where possible. Do not blindly replace working project files.
>
> Create an original WTMP V2 brand mark and Android adaptive launcher icon with foreground, background, and monochrome layers. Use a consistent Material Symbols/Material 3 icon family throughout the app. Do not use emoji as interface icons.
>
> Load installed application labels and icons from Android PackageManager where visible and available. Do not use external logo downloads. Provide a neutral fallback icon when Android does not return an app icon.
>
> Use vector resources for simple icons, valid Android resource naming, theme-aware tinting, accessible content descriptions, and minimum 48 dp touch targets for interactive controls.
>
> Support light and dark themes. Check icon contrast and selected/unselected states. Keep the same icon family and optical sizing throughout all screens.
>
> Do not copy the WTMP Play Store logo or other third-party proprietary artwork. Create original WTMP V2 branding.
>
> All camera and screen-recording visuals must communicate explicit user action and actual state. Do not create fake system indicators, hidden-recording imagery, or UI that suggests covert capture. Preserve Android permission prompts, foreground-service notifications, and privacy indicators.
>
> After implementation, run a resource/Gradle build check if the environment supports it. Fix missing resources, invalid XML, unresolved icon imports, and theme errors. Do not claim the APK is built unless the build actually succeeds and the APK file is verified.
>
> If APK building is supported, place the verified APK in the project root as `WTMP-V2.apk`. If not supported, keep the complete source project and report the exact build limitation without creating a fake APK.

---

## 15. Quality assurance checklist

### Brand and launcher
- [ ] WTMP V2 has an original, consistent brand mark.
- [ ] Adaptive icon has foreground and background layers.
- [ ] Monochrome layer is present and tested.
- [ ] Icon is not clipped by common launcher masks.
- [ ] App name is separate from the launcher symbol.
- [ ] Splash screen is brief and visually consistent.

### Interface icons
- [ ] No emoji are used as interface icons.
- [ ] One icon family is used throughout.
- [ ] Icon sizes and alignment are consistent.
- [ ] Every icon-only action has an accessibility description.
- [ ] Touch targets are at least 48 dp.
- [ ] Light and dark theme contrast is checked.
- [ ] Selected and unselected navigation states are clear.

### Installed applications
- [ ] App labels and icons come from PackageManager.
- [ ] Package visibility limitations are handled honestly.
- [ ] Missing icons use a neutral fallback.
- [ ] Lists load efficiently and use stable keys.
- [ ] No external logo service is used.

### Privacy and recording
- [ ] Camera actions are visible and user-initiated.
- [ ] Screen recording requires Android consent.
- [ ] Active recording state is accurate.
- [ ] Required system notification and privacy indicators are not hidden or imitated.
- [ ] Permission state is never falsely shown as granted.

### Build
- [ ] All XML resources are valid.
- [ ] All icon imports resolve.
- [ ] Resource names follow Android conventions.
- [ ] No unsupported resource attribute breaks lower API levels.
- [ ] App builds successfully for the configured Android 12+ minimum SDK.
- [ ] APK is only offered if a real build artifact exists and has been verified.

---

## 16. Definition of done

File 04 is implemented when WTMP V2 has an original launcher identity, consistent Material-style interface icons, real installed-app icons from Android where available, accessible icon controls, light/dark theme support, appropriate placeholders, and privacy-respecting camera/screen-recording visual states.

A visually polished icon system is not complete if it misrepresents Android permissions or recording behavior. Accuracy, accessibility, and user awareness are mandatory parts of the design.
