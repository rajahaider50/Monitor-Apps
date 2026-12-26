package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.core.common.WtmpFormatters
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import com.example.core.permissions.WtmpSettingsIntents
import com.example.data.local.entities.SecurityEventEntity
import com.example.ui.WtmpAppUiState
import com.example.ui.components.StorageSegment
import com.example.ui.components.WtmpActivityListItem
import com.example.ui.components.WtmpConfirmDialog
import com.example.ui.components.WtmpEmptyState
import com.example.ui.components.WtmpIconButton
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpPrimaryButton
import com.example.ui.components.WtmpPermissionCard
import com.example.ui.components.WtmpSecondaryButton
import com.example.ui.components.WtmpSectionHeader
import com.example.ui.components.WtmpStatusBadge
import com.example.ui.components.WtmpStatusTone
import com.example.ui.components.WtmpStorageBar
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WtmpSpacing

@Composable
fun AppearanceSettingsScreen(
  currentMode: ThemeMode,
  onSelectMode: (ThemeMode) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(title = "Appearance", onNavigateBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
      ) {
        Text(
          text = "Theme preference is saved locally on this device.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(bottom = WtmpSpacing.xs),
        )
        listOf(
          Triple(ThemeMode.SYSTEM, "System default", "Follows your Android display setting"),
          Triple(ThemeMode.LIGHT, "Light", "Clean bright surfaces for daylight readability"),
          Triple(ThemeMode.DARK, "Dark", "Calm low-glare charcoal theme (default)"),
        ).forEach { (mode, title, subtitle) ->
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelectMode(mode) }
              .testTag("appearance_option_${mode.name.lowercase()}"),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
              width = if (currentMode == mode) 1.5.dp else 1.dp,
              color = if (currentMode == mode) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.outlineVariant
              },
            ),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.sm),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = currentMode == mode,
                onClick = { onSelectMode(mode) },
              )
              Column(modifier = Modifier.padding(start = WtmpSpacing.xs)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                  subtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PrivacyCenterScreen(
  permissions: Map<PermissionKey, PermissionStatus>,
  lastCheckedMs: Long,
  onRefresh: () -> Unit,
  onOpenPermissionDetail: (PermissionKey) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(
      title = "Privacy & permissions",
      onNavigateBack = onBack,
      actions = {
        WtmpIconButton(
          onClick = onRefresh,
          imageVector = WtmpIcons.Refresh,
          contentDescription = "Refresh permission states",
          modifier = Modifier.testTag("privacy_center_refresh_button"),
        )
      },
    )
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
      ) {
        Text(
          text = "WTMP V2 stores data locally on this device. Last checked: ${WtmpFormatters.formatDateTime(lastCheckedMs)}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PermissionKey.entries.forEach { key ->
          val status = permissions[key] ?: PermissionStatus.UNKNOWN
          WtmpPermissionCard(
            title = key.title,
            description = key.summary,
            statusLabel = status.label,
            statusTone = status.toTone(),
            icon = key.toIcon(),
            actionLabel = "Details",
            onActionClick = { onOpenPermissionDetail(key) },
            onCardClick = { onOpenPermissionDetail(key) },
          )
        }
      }
    }
  }
}

@Composable
fun PermissionDetailsScreen(
  permissionKey: PermissionKey?,
  status: PermissionStatus,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(
      title = permissionKey?.title ?: "Permission details",
      onNavigateBack = onBack,
    )
    if (permissionKey == null) {
      WtmpEmptyState(
        title = "Permission not found",
        message = "This permission key is not recognized.",
        icon = WtmpIcons.Warning,
      )
      return@Column
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        WtmpStatusBadge(
          label = status.label,
          tone = status.toTone(),
          icon = permissionKey.toIcon(),
        )
        InfoSectionCard("What it enables", permissionKey.summary)
        InfoSectionCard("Data accessed", permissionKey.accessedData)
        InfoSectionCard("What WTMP V2 does NOT access", permissionKey.notAccessedData)

        if (permissionKey != PermissionKey.SCREEN_CAPTURE) {
          WtmpPrimaryButton(
            text = "Open Android Settings",
            onClick = {
              val intent = when (permissionKey) {
                PermissionKey.USAGE_ACCESS -> WtmpSettingsIntents.usageAccessSettings()
                PermissionKey.NOTIFICATIONS -> WtmpSettingsIntents.notificationSettings(context.packageName)
                PermissionKey.CAMERA -> WtmpSettingsIntents.appDetailsSettings(context.packageName)
                PermissionKey.SCREEN_CAPTURE -> WtmpSettingsIntents.appDetailsSettings(context.packageName)
              }
              runCatching { context.startActivity(intent) }
            },
            leadingIcon = WtmpIcons.OpenInNew,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("permission_open_settings_button"),
          )
        }
        WtmpSecondaryButton(
          text = stringResource(R.string.action_not_now),
          onClick = onBack,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
fun SecurityEventsScreen(
  events: List<SecurityEventEntity>,
  onOpenEvent: (Long) -> Unit,
  onClearHistory: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showClearDialog by remember { mutableStateOf(false) }

  if (showClearDialog) {
    WtmpConfirmDialog(
      title = "Clear event history?",
      message = "This removes all WTMP V2 event records from this device. Your saved photos and recordings will not be deleted.",
      confirmLabel = "Clear history",
      isDestructive = true,
      onConfirm = {
        showClearDialog = false
        onClearHistory()
      },
      onDismiss = { showClearDialog = false },
    )
  }

  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(
      title = "Security events",
      onNavigateBack = onBack,
      actions = {
        if (events.isNotEmpty()) {
          WtmpIconButton(
            onClick = { showClearDialog = true },
            imageVector = WtmpIcons.Delete,
            contentDescription = "Clear event history",
            modifier = Modifier.testTag("security_events_clear_button"),
          )
        }
      },
    )
    if (events.isEmpty()) {
      WtmpEmptyState(
        title = "No security events yet",
        message = "WTMP V2 logs only events it can reliably observe, such as permission changes, app scans, and user-initiated captures.",
        icon = WtmpIcons.Security,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(events, key = { it.id }) { event ->
          WtmpActivityListItem(
            title = event.title,
            subtitle = "${WtmpFormatters.formatDateTime(event.timestamp)} · ${event.source}",
            durationText = event.reliabilityLabel.substringBefore(" "),
            onClick = { onOpenEvent(event.id) },
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}

@Composable
fun EventDetailsScreen(
  event: SecurityEventEntity?,
  onDelete: (Long) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDeleteDialog by remember { mutableStateOf(false) }

  if (showDeleteDialog && event != null) {
    WtmpConfirmDialog(
      title = "Delete this event?",
      message = "This permanently removes this event record from local history.",
      confirmLabel = stringResource(R.string.action_delete),
      isDestructive = true,
      onConfirm = {
        showDeleteDialog = false
        onDelete(event.id)
        onBack()
      },
      onDismiss = { showDeleteDialog = false },
    )
  }

  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(title = "Event details", onNavigateBack = onBack)
    if (event == null) {
      WtmpEmptyState(
        title = "Event not found",
        message = "This record may have been deleted.",
        icon = WtmpIcons.Info,
      )
      return@Column
    }
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .padding(WtmpSpacing.md),
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
    ) {
      WtmpStatusBadge(label = event.reliabilityLabel, tone = WtmpStatusTone.PRIMARY, icon = WtmpIcons.Info)
      InfoSectionCard("Event", event.title)
      InfoSectionCard("Description", event.description)
      InfoSectionCard("Timestamp", WtmpFormatters.formatDateTime(event.timestamp))
      InfoSectionCard("Source", event.source)
      Spacer(modifier = Modifier.weight(1f))
      WtmpSecondaryButton(
        text = "Delete event",
        onClick = { showDeleteDialog = true },
        leadingIcon = WtmpIcons.Delete,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("event_delete_button"),
      )
    }
  }
}

@Composable
fun StorageManagerScreen(
  uiState: WtmpAppUiState,
  onOpenMedia: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(title = "Storage manager", onNavigateBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
          ) {
            Text(
              text = WtmpFormatters.formatBytes(uiState.storageBreakdown.totalBytes),
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${uiState.storageBreakdown.totalItems} file(s) stored privately on this device",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            WtmpStorageBar(
              segments = listOf(
                StorageSegment(
                  label = "Recordings (${WtmpFormatters.formatBytes(uiState.storageBreakdown.recordingsBytes)})",
                  bytes = uiState.storageBreakdown.recordingsBytes,
                  color = MaterialTheme.colorScheme.primary,
                ),
                StorageSegment(
                  label = "Photos (${WtmpFormatters.formatBytes(uiState.storageBreakdown.photosBytes)})",
                  bytes = uiState.storageBreakdown.photosBytes,
                  color = MaterialTheme.colorScheme.secondary,
                ),
              ),
              totalLabel = "Private app storage",
            )
          }
        }
        WtmpSectionHeader(title = "Largest files")
        val largest = uiState.allMedia.sortedByDescending { it.sizeBytes }
        if (largest.isEmpty()) {
          WtmpEmptyState(
            title = "No files stored",
            message = "Photos and screen recordings saved by WTMP V2 will be listed here.",
            icon = WtmpIcons.Storage,
          )
        } else {
          largest.forEach { item ->
            WtmpActivityListItem(
              title = item.title,
              subtitle = WtmpFormatters.formatDateTime(item.createdAt),
              durationText = WtmpFormatters.formatBytes(item.sizeBytes),
              onClick = { onOpenMedia(item.id) },
            )
          }
        }
      }
    }
  }
}

@Composable
fun DataManagementScreen(
  onClearHistory: () -> Unit,
  onDeleteAllData: (Boolean) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showClearHistory by remember { mutableStateOf(false) }
  var showDeleteAll by remember { mutableStateOf(false) }

  if (showClearHistory) {
    WtmpConfirmDialog(
      title = "Clear activity history?",
      message = "Removes all security event logs only. Your media files and theme preference stay intact.",
      confirmLabel = "Clear history",
      isDestructive = true,
      onConfirm = {
        showClearHistory = false
        onClearHistory()
      },
      onDismiss = { showClearHistory = false },
    )
  }

  if (showDeleteAll) {
    WtmpConfirmDialog(
      title = "Delete all WTMP V2 data?",
      message = "This permanently removes saved media, app catalogue snapshots, usage summaries, and event logs from this device.",
      confirmLabel = "Delete all",
      isDestructive = true,
      onConfirm = {
        showDeleteAll = false
        onDeleteAllData(false)
      },
      onDismiss = { showDeleteAll = false },
    )
  }

  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(title = "Data management", onNavigateBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        InfoSectionCard(
          "Separate controls",
          "Clearing activity history does not remove your captured photos or recordings. Use Delete all WTMP V2 data to remove everything permanently.",
        )
        WtmpSecondaryButton(
          text = "Clear activity history",
          onClick = { showClearHistory = true },
          leadingIcon = WtmpIcons.HistoryActionIcon,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("data_clear_history_button"),
        )
        WtmpSecondaryButton(
          text = "Delete all WTMP V2 data",
          onClick = { showDeleteAll = true },
          leadingIcon = WtmpIcons.Delete,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("data_delete_all_button"),
        )
      }
    }
  }
}

private val WtmpIcons.HistoryActionIcon get() = Activity

@Composable
fun AboutScreen(
  onOpenPrivacyPolicy: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(title = "About WTMP V2", onNavigateBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        Spacer(modifier = Modifier.height(WtmpSpacing.sm))
        Image(
          painter = painterResource(id = R.drawable.ic_wtmp_mark),
          contentDescription = stringResource(R.string.cd_wtmp_logo),
          modifier = Modifier.size(64.dp),
        )
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
        Text(
          stringResource(R.string.app_descriptor),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        InfoSectionCard("Version", "${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
        InfoSectionCard("Android OS", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        InfoSectionCard("Data policy", "Local-only storage. No account, no cloud backend, no analytics SDK, and no covert surveillance.")
        WtmpSecondaryButton(
          text = "View privacy policy",
          onClick = onOpenPrivacyPolicy,
          leadingIcon = WtmpIcons.PrivacyTip,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
fun PrivacyPolicyScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(title = "Privacy policy", onNavigateBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        InfoSectionCard(
          "Local-first storage",
          "All structured records and user-created captures remain in WTMP V2's private storage on this device. Cloud Auto Backup is disabled.",
        )
        InfoSectionCard(
          "No network upload",
          "WTMP V2 does not declare internet permission, require sign-in, send analytics, or upload media to any server.",
        )
        InfoSectionCard(
          "Transparent permissions",
          "Usage Access is optional and enabled only through Android Settings. Camera opens only while visible in-app. Screen capture uses Android MediaProjection consent with a visible foreground notification.",
        )
        InfoSectionCard(
          "Export and deletion",
          "Files leave WTMP V2 only when you manually export or share them. You can permanently delete records or all local data from Settings.",
        )
      }
    }
  }
}

@Composable
fun InfoSectionCard(
  title: String,
  body: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(WtmpSpacing.md),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
