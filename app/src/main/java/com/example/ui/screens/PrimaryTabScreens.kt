package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.WtmpFormatters
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import com.example.data.local.entities.MediaTypes
import com.example.ui.WtmpAppUiState
import com.example.ui.components.StorageSegment
import com.example.ui.components.WtmpActivityListItem
import com.example.ui.components.WtmpCaptureSessionCard
import com.example.ui.components.WtmpEmptyState
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpMediaGridItem
import com.example.ui.components.WtmpMetricCard
import com.example.ui.components.WtmpSectionHeader
import com.example.ui.components.WtmpStatusBadge
import com.example.ui.components.WtmpStatusCard
import com.example.ui.components.WtmpStatusTone
import com.example.ui.components.WtmpStorageBar
import com.example.ui.theme.WtmpSpacing

@Composable
fun HomeScreen(
  uiState: WtmpAppUiState,
  onNavigateApps: () -> Unit,
  onNavigateActivity: () -> Unit,
  onNavigateMedia: () -> Unit,
  onNavigateScreenCapture: () -> Unit,
  onNavigateCamera: () -> Unit,
  onNavigatePrivacyCenter: () -> Unit,
  onNavigateStorageManager: () -> Unit,
  onNavigateSecurityEvents: () -> Unit,
  onOpenEvent: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val usageStatus = uiState.permissions[PermissionKey.USAGE_ACCESS] ?: PermissionStatus.UNKNOWN
  val cameraStatus = uiState.permissions[PermissionKey.CAMERA] ?: PermissionStatus.UNKNOWN
  val notifStatus = uiState.permissions[PermissionKey.NOTIFICATIONS] ?: PermissionStatus.UNKNOWN

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.xs),
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.ds_section_overview),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      WtmpStatusCard(
        title = stringResource(R.string.ds_local_storage_title),
        subtitle = "Usage Access: ${usageStatus.label} · Camera: ${cameraStatus.label}",
        badgeLabel = stringResource(R.string.status_on_device),
        tone = WtmpStatusTone.SUCCESS,
        icon = WtmpIcons.Shield,
        onClick = onNavigatePrivacyCenter,
        modifier = Modifier.testTag("home_privacy_status_card"),
      )

      // Permission status strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
      ) {
        WtmpStatusBadge(
          label = "Usage: ${usageStatus.label}",
          tone = usageStatus.toTone(),
          icon = WtmpIcons.Activity,
          modifier = Modifier.clickable(onClick = onNavigatePrivacyCenter),
        )
        WtmpStatusBadge(
          label = "Alerts: ${notifStatus.label}",
          tone = notifStatus.toTone(),
          icon = WtmpIcons.Notifications,
          modifier = Modifier.clickable(onClick = onNavigatePrivacyCenter),
        )
      }

      // Real local DB metric cards
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
      ) {
        WtmpMetricCard(
          label = "Usage today",
          value = if (usageStatus == PermissionStatus.GRANTED) {
            WtmpFormatters.formatDuration(uiState.todayUsageMs)
          } else {
            "Off"
          },
          supportingText = if (usageStatus == PermissionStatus.GRANTED) {
            "From Android Usage Access"
          } else {
            "Enable Usage Access"
          },
          icon = WtmpIcons.Activity,
          onClick = onNavigateActivity,
          modifier = Modifier
            .weight(1f)
            .testTag("home_usage_metric_card"),
        )
        WtmpMetricCard(
          label = "Visible apps",
          value = uiState.visibleAppsCount.toString(),
          supportingText = if (uiState.visibleAppsCount == 0) "Tap to scan apps" else "Local snapshot",
          icon = WtmpIcons.Apps,
          onClick = onNavigateApps,
          modifier = Modifier
            .weight(1f)
            .testTag("home_apps_metric_card"),
        )
      }

      WtmpMetricCard(
        label = "Saved media",
        value = uiState.mediaCount.toString(),
        supportingText = "${WtmpFormatters.formatBytes(uiState.storageBreakdown.totalBytes)} in private storage",
        icon = WtmpIcons.Media,
        onClick = onNavigateMedia,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_media_metric_card"),
      )

      val captureState = uiState.screenCaptureState
      val isRecordingActive = captureState is com.example.core.capture.ScreenCaptureState.Recording
      val captureSubtitle = when (captureState) {
        is com.example.core.capture.ScreenCaptureState.Recording ->
          "Recording video only (${captureState.width}×${captureState.height})"
        is com.example.core.capture.ScreenCaptureState.Starting ->
          "Starting session-based recording..."
        is com.example.core.capture.ScreenCaptureState.Stopping ->
          "Finalizing local recording..."
        else -> stringResource(R.string.ds_capture_subtitle)
      }
      WtmpCaptureSessionCard(
        isActive = isRecordingActive,
        title = stringResource(R.string.ds_capture_title),
        subtitle = captureSubtitle,
        elapsedText = if (captureState is com.example.core.capture.ScreenCaptureState.Recording) {
          WtmpFormatters.formatClockDuration(captureState.elapsedMs)
        } else {
          null
        },
        actionLabel = if (isRecordingActive) "View session" else "Set up",
        onActionClick = onNavigateScreenCapture,
        modifier = Modifier.testTag("home_capture_card"),
      )

      // Quick actions grid
      Column(verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs)) {
        WtmpSectionHeader(title = "Quick actions")
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
        ) {
          QuickActionTile(
            label = "Apps",
            icon = WtmpIcons.Apps,
            onClick = onNavigateApps,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_action_apps"),
          )
          QuickActionTile(
            label = "Activity",
            icon = WtmpIcons.Activity,
            onClick = onNavigateActivity,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_action_activity"),
          )
          QuickActionTile(
            label = "Screen",
            icon = WtmpIcons.ScreenCapture,
            onClick = onNavigateScreenCapture,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_action_screen_capture"),
          )
          QuickActionTile(
            label = "Camera",
            icon = WtmpIcons.Camera,
            onClick = onNavigateCamera,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_action_camera"),
          )
        }
      }

      // Top apps today (only shown when Usage Access is granted and OS reported real data)
      if (usageStatus == PermissionStatus.GRANTED && uiState.usageReport != null && uiState.usageReport.entries.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs)) {
          WtmpSectionHeader(
            title = "Top apps (${uiState.selectedUsageRange.label.lowercase()})",
            actionLabel = "See report",
            onActionClick = onNavigateActivity,
          )
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            val topEntries = uiState.usageReport.entries.take(3)
            Column {
              topEntries.forEachIndexed { index, entry ->
                val label = uiState.appsByPackage[entry.packageName]?.label ?: entry.packageName
                WtmpActivityListItem(
                  title = label,
                  subtitle = entry.packageName,
                  durationText = WtmpFormatters.formatDuration(entry.foregroundDurationMs),
                  onClick = onNavigateActivity,
                )
                if (index < topEntries.lastIndex) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
              }
            }
          }
        }
      }

      // Recent events (real Room records)
      Column(verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs)) {
        WtmpSectionHeader(
          title = "Recent events",
          actionLabel = "View all",
          onActionClick = onNavigateSecurityEvents,
        )
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          if (uiState.recentEvents.isEmpty()) {
            WtmpEmptyState(
              title = "No events recorded yet",
              message = "Local WTMP V2 actions like permission changes and captures will appear here.",
              icon = WtmpIcons.Activity,
            )
          } else {
            Column {
              uiState.recentEvents.forEachIndexed { index, event ->
                WtmpActivityListItem(
                  title = event.title,
                  subtitle = WtmpFormatters.formatDateTime(event.timestamp),
                  durationText = event.reliabilityLabel.substringBefore(" "),
                  onClick = { onOpenEvent(event.id) },
                )
                if (index < uiState.recentEvents.lastIndex) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
              }
            }
          }
        }
      }

      // Local storage summary
      Surface(
        onClick = onNavigateStorageManager,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_storage_card"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(WtmpSpacing.md),
          verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Local storage",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
              imageVector = WtmpIcons.ChevronRight,
              contentDescription = "Open storage manager",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          WtmpStorageBar(
            segments = listOf(
              StorageSegment(
                label = "Recordings",
                bytes = uiState.storageBreakdown.recordingsBytes,
                color = MaterialTheme.colorScheme.primary,
              ),
              StorageSegment(
                label = "Photos",
                bytes = uiState.storageBreakdown.photosBytes,
                color = MaterialTheme.colorScheme.secondary,
              ),
            ),
            totalLabel = "${WtmpFormatters.formatBytes(uiState.storageBreakdown.totalBytes)} used",
          )
        }
      }

      Spacer(modifier = Modifier.height(WtmpSpacing.sm))
    }
  }
}

@Composable
private fun QuickActionTile(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 72.dp),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(vertical = WtmpSpacing.sm, horizontal = WtmpSpacing.xxs),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xxs),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun MediaTabScreen(
  uiState: WtmpAppUiState,
  onOpenMedia: (String) -> Unit,
  onNavigateCamera: () -> Unit,
  onNavigateScreenCapture: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  val filtered = uiState.allMedia.filter { item ->
    if (selectedTab == 0) item.mediaType == MediaTypes.SCREEN_RECORDING
    else item.mediaType == MediaTypes.PHOTO
  }

  Column(modifier = modifier.fillMaxSize()) {
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.background,
      contentColor = MaterialTheme.colorScheme.primary,
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Screen recordings") },
        modifier = Modifier.testTag("media_tab_recordings"),
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Photos") },
        modifier = Modifier.testTag("media_tab_photos"),
      )
    }

    if (filtered.isEmpty()) {
      WtmpEmptyState(
        title = "No saved media yet",
        message = if (selectedTab == 0) {
          "Recordings you create after accepting Android's screen capture prompt will appear here."
        } else {
          "Photos captured inside the visible Camera screen will appear here."
        },
        icon = if (selectedTab == 0) WtmpIcons.Video else WtmpIcons.Photo,
        actionLabel = if (selectedTab == 0) "Open screen capture" else "Open camera",
        onActionClick = if (selectedTab == 0) onNavigateScreenCapture else onNavigateCamera,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
      ) {
        items(filtered, key = { it.id }) { item ->
          WtmpMediaGridItem(
            title = item.title,
            dateLabel = WtmpFormatters.formatDateTime(item.createdAt),
            sizeLabel = WtmpFormatters.formatBytes(item.sizeBytes),
            isVideo = item.mediaType == MediaTypes.SCREEN_RECORDING,
            durationLabel = if (item.durationMs > 0L) {
              WtmpFormatters.formatClockDuration(item.durationMs)
            } else null,
            onClick = { onOpenMedia(item.id) },
          )
        }
      }
    }
  }
}

@Composable
fun SettingsTabScreen(
  themeLabel: String,
  onNavigateAppearance: () -> Unit,
  onNavigatePrivacyCenter: () -> Unit,
  onNavigateAppLock: () -> Unit,
  onNavigateUsageSettings: () -> Unit,
  onNavigateMediaSettings: () -> Unit,
  onNavigateStorageManager: () -> Unit,
  onNavigateDataManagement: () -> Unit,
  onNavigateAbout: () -> Unit,
  onNavigatePrivacyPolicy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .verticalScroll(rememberScrollState())
        .padding(vertical = WtmpSpacing.xs),
    ) {
      SettingsRow("Appearance", themeLabel, WtmpIcons.ThemeDark, onNavigateAppearance, "settings_appearance")
      SettingsRow("Privacy & permissions", "Check actual Android access states", WtmpIcons.Shield, onNavigatePrivacyCenter, "settings_privacy")
      SettingsRow("App lock", "Biometric / device credential", WtmpIcons.Lock, onNavigateAppLock, "settings_app_lock")
      SettingsRow("Usage reports", "Usage Access & report range", WtmpIcons.Activity, onNavigateUsageSettings, "settings_usage")
      SettingsRow("Media settings", "Private storage & retention", WtmpIcons.Media, onNavigateMediaSettings, "settings_media")
      SettingsRow("Storage manager", "Inspect and delete saved items", WtmpIcons.Storage, onNavigateStorageManager, "settings_storage")
      SettingsRow("Data management", "Clear history or delete all data", WtmpIcons.Delete, onNavigateDataManagement, "settings_data")
      HorizontalDivider(
        modifier = Modifier.padding(vertical = WtmpSpacing.xs, horizontal = WtmpSpacing.md),
        color = MaterialTheme.colorScheme.outlineVariant,
      )
      SettingsRow("About WTMP V2", "Version, build & Android OS info", WtmpIcons.Info, onNavigateAbout, "settings_about")
      SettingsRow("Privacy policy", "Local-only data statement", WtmpIcons.PrivacyTip, onNavigatePrivacyPolicy, "settings_privacy_policy")
    }
  }
}

@Composable
private fun SettingsRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .clickable(onClick = onClick)
      .testTag(testTag)
      .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.sm),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(24.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = WtmpIcons.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
