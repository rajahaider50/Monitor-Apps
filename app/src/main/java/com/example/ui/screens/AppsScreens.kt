package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.apps.AppDetailMetadata
import com.example.core.common.WtmpFormatters
import com.example.core.permissions.PermissionStatus
import com.example.core.permissions.WtmpSettingsIntents
import com.example.data.local.entities.InstalledAppEntity
import com.example.ui.components.AppIconImage
import com.example.ui.components.WtmpAppListItem
import com.example.ui.components.WtmpEmptyState
import com.example.ui.components.WtmpErrorState
import com.example.ui.components.WtmpFilterChip
import com.example.ui.components.WtmpIconButton
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpLoadingState
import com.example.ui.components.WtmpPrimaryButton
import com.example.ui.components.WtmpSecondaryButton
import com.example.ui.components.WtmpStatusBadge
import com.example.ui.components.WtmpStatusTone
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.theme.WtmpSpacing
import com.example.ui.theme.tabular
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AppsFilter(val label: String) {
  ALL("All"),
  USER("User apps"),
  SYSTEM("System"),
  RECENT("Recently used"),
}

enum class AppsSort(val label: String) {
  NAME_ASC("Name (A–Z)"),
  RECENT_USAGE("Most used"),
  VERSION("Version"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppsTabScreen(
  apps: List<InstalledAppEntity>,
  usageByPackage: Map<String, Long>,
  usageStatus: PermissionStatus,
  isScanning: Boolean,
  scanError: String?,
  lastScanMs: Long,
  onRefreshApps: () -> Unit,
  onOpenAppDetails: (String) -> Unit,
  loadIcon: (String) -> Drawable?,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedFilter by rememberSaveable { mutableStateOf(AppsFilter.ALL) }
  var selectedSort by rememberSaveable { mutableStateOf(AppsSort.NAME_ASC) }
  var showFilterSheet by remember { mutableStateOf(false) }

  val filteredApps = remember(apps, searchQuery, selectedFilter, selectedSort, usageByPackage) {
    val q = searchQuery.trim().lowercase()
    val filtered = apps.filter { app ->
      val matchesQuery = q.isEmpty() ||
        app.label.lowercase().contains(q) ||
        app.packageName.lowercase().contains(q)
      val matchesFilter = when (selectedFilter) {
        AppsFilter.ALL -> true
        AppsFilter.USER -> !app.isSystemApp
        AppsFilter.SYSTEM -> app.isSystemApp
        AppsFilter.RECENT -> (usageByPackage[app.packageName] ?: 0L) > 0L
      }
      matchesQuery && matchesFilter
    }
    when (selectedSort) {
      AppsSort.NAME_ASC -> filtered.sortedBy { it.label.lowercase() }
      AppsSort.RECENT_USAGE -> filtered.sortedWith(
        compareByDescending<InstalledAppEntity> { usageByPackage[it.packageName] ?: 0L }
          .thenBy { it.label.lowercase() },
      )
      AppsSort.VERSION -> filtered.sortedWith(
        compareByDescending<InstalledAppEntity> { it.versionCode }
          .thenBy { it.label.lowercase() },
      )
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
    ) {
      // Search + actions bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = {
            Text(
              text = "Search apps or package",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = WtmpIcons.Search,
              contentDescription = null,
            )
          },
          trailingIcon = if (searchQuery.isNotEmpty()) {
            {
              WtmpIconButton(
                onClick = { searchQuery = "" },
                imageVector = WtmpIcons.Close,
                contentDescription = "Clear search",
              )
            }
          } else {
            null
          },
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("apps_search_input"),
        )
        WtmpIconButton(
          onClick = { showFilterSheet = true },
          imageVector = WtmpIcons.Filter,
          contentDescription = "Filter and sort apps",
          modifier = Modifier.testTag("apps_filter_sheet_button"),
        )
        WtmpIconButton(
          onClick = onRefreshApps,
          enabled = !isScanning,
          imageVector = WtmpIcons.Refresh,
          contentDescription = "Refresh installed apps",
          modifier = Modifier.testTag("apps_refresh_button"),
        )
      }

      // Filter chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
      ) {
        AppsFilter.entries.forEach { filter ->
          WtmpFilterChip(
            label = filter.label,
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            modifier = Modifier.testTag("apps_filter_chip_${filter.name.lowercase()}"),
          )
        }
      }

      // Summary & narrow-visibility disclosure
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (apps.isEmpty()) {
            "Launcher-visible apps only"
          } else {
            "${filteredApps.size} of ${apps.size} visible apps · ${selectedSort.label}"
          },
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (lastScanMs > 0L) {
          Text(
            text = WtmpFormatters.formatDateTime(lastScanMs).substringAfter(", "),
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      when {
        isScanning && apps.isEmpty() -> {
          WtmpLoadingState(
            message = "Scanning launcher-visible apps on this device...",
            modifier = Modifier.weight(1f),
          )
        }
        scanError != null && apps.isEmpty() -> {
          WtmpErrorState(
            title = "Could not scan apps",
            message = scanError,
            onRetry = onRefreshApps,
            modifier = Modifier.weight(1f),
          )
        }
        apps.isEmpty() -> {
          WtmpEmptyState(
            title = "No apps scanned yet",
            message = "Scan launcher-visible apps using Android's narrow package query. No broad all-apps permission is requested.",
            icon = WtmpIcons.Apps,
            actionLabel = "Scan apps",
            onActionClick = onRefreshApps,
            modifier = Modifier.weight(1f),
          )
        }
        filteredApps.isEmpty() -> {
          val message = if (selectedFilter == AppsFilter.RECENT && usageStatus != PermissionStatus.GRANTED) {
            "Usage Access is not enabled, so recently used apps cannot be identified yet."
          } else {
            "No visible apps match your current search or filter."
          }
          WtmpEmptyState(
            title = "No matching apps",
            message = message,
            icon = WtmpIcons.Search,
            actionLabel = "Reset filters",
            onActionClick = {
              searchQuery = ""
              selectedFilter = AppsFilter.ALL
            },
            modifier = Modifier.weight(1f),
          )
        }
        else -> {
          LazyColumn(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .testTag("apps_list"),
            contentPadding = PaddingValues(bottom = WtmpSpacing.xl),
          ) {
            items(
              items = filteredApps,
              key = { it.packageName },
            ) { app ->
              val durationMs = usageByPackage[app.packageName] ?: 0L
              WtmpAppListItem(
                appName = app.label,
                packageName = app.packageName,
                usageLabel = if (durationMs > 0L) WtmpFormatters.formatDuration(durationMs) else null,
                onClick = { onOpenAppDetails(app.packageName) },
                iconContent = {
                  AppIconImage(
                    packageName = app.packageName,
                    contentDescription = "${app.label} icon",
                    loadIcon = loadIcon,
                  )
                },
                modifier = Modifier.testTag("app_item_${app.packageName}"),
              )
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(start = 72.dp),
              )
            }
          }
        }
      }
    }
  }

  if (showFilterSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showFilterSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = WtmpSpacing.md)
          .padding(bottom = WtmpSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
      ) {
        Text(
          text = "Filter and sort apps",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Sort order",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AppsSort.entries.forEach { sort ->
          Surface(
            onClick = {
              selectedSort = sort
              showFilterSheet = false
            },
            shape = MaterialTheme.shapes.small,
            color = if (selectedSort == sort) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
              MaterialTheme.colorScheme.surface
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = WtmpSpacing.minTouchTarget)
              .testTag("apps_sort_option_${sort.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WtmpSpacing.sm, vertical = WtmpSpacing.xs),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
            ) {
              RadioButton(
                selected = selectedSort == sort,
                onClick = null,
              )
              Text(
                text = sort.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(WtmpSpacing.xs))
        Text(
          text = "Only apps exposing a launcher icon (ACTION_MAIN / CATEGORY_LAUNCHER) are queried by WTMP V2.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun AppDetailsScreen(
  packageName: String,
  cachedApp: InstalledAppEntity?,
  usageStatus: PermissionStatus,
  usageDurationMs: Long,
  loadMetadata: (String) -> AppDetailMetadata?,
  loadIcon: (String) -> Drawable?,
  getLaunchIntent: (String) -> android.content.Intent?,
  onOpenUsageDetails: (String) -> Unit,
  onOpenUsageAccess: () -> Unit,
  onShowMessage: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var isLoading by remember(packageName) { mutableStateOf(true) }
  var metadata by remember(packageName) { mutableStateOf<AppDetailMetadata?>(null) }

  LaunchedEffect(packageName) {
    isLoading = true
    metadata = withContext(Dispatchers.IO) { loadMetadata(packageName) }
    isLoading = false
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      WtmpTopAppBar(
        title = "App details",
        onNavigateBack = onBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      when {
        isLoading -> WtmpLoadingState(message = "Loading app information...")
        metadata == null && cachedApp == null -> WtmpEmptyState(
          title = "App not available",
          message = "This package is no longer installed or is not visible under Android package visibility rules.",
          icon = WtmpIcons.Apps,
          actionLabel = "Go back",
          onActionClick = onBack,
        )
        else -> {
          val label = metadata?.label ?: cachedApp?.label ?: packageName
          val versionName = metadata?.versionName ?: cachedApp?.versionName ?: "Unknown"
          val versionCode = metadata?.versionCode ?: cachedApp?.versionCode ?: 0L
          val isSystem = metadata?.isSystemApp ?: cachedApp?.isSystemApp ?: false
          val canLaunch = metadata?.hasLaunchIntent == true

          Column(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 600.dp)
              .verticalScroll(rememberScrollState())
              .padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
          ) {
            // App header card
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(WtmpSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
              ) {
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.size(64.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    AppIconImage(
                      packageName = packageName,
                      contentDescription = "$label icon",
                      loadIcon = loadIcon,
                    )
                  }
                }
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  WtmpStatusBadge(
                    label = if (isSystem) "System app" else "User app",
                    tone = if (isSystem) WtmpStatusTone.NEUTRAL else WtmpStatusTone.PRIMARY,
                  )
                }
              }
            }

            // Metadata card
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(WtmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
              ) {
                Text(
                  text = "Package metadata",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                DetailMetadataRow("Version", "$versionName ($versionCode)")
                DetailMetadataRow(
                  "Status",
                  when {
                    metadata == null -> "Unavailable"
                    metadata?.isEnabled == true -> "Enabled"
                    else -> "Disabled"
                  },
                )
                metadata?.let { info ->
                  if (info.firstInstallTimeMs > 0L) {
                    DetailMetadataRow("Installed", WtmpFormatters.formatDateTime(info.firstInstallTimeMs))
                  }
                  if (info.lastUpdateTimeMs > 0L) {
                    DetailMetadataRow("Updated", WtmpFormatters.formatDateTime(info.lastUpdateTimeMs))
                  }
                  DetailMetadataRow("Target SDK", "API ${info.targetSdkVersion}")
                  DetailMetadataRow("Visibility", info.visibilitySource)
                }
              }
            }

            // Usage card
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(WtmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
              ) {
                Text(
                  text = "Usage summary",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (usageStatus == PermissionStatus.GRANTED) {
                  DetailMetadataRow(
                    "Selected range",
                    if (usageDurationMs > 0L) WtmpFormatters.formatDuration(usageDurationMs) else "0s reported",
                  )
                  WtmpSecondaryButton(
                    text = "Open usage details",
                    leadingIcon = WtmpIcons.Activity,
                    onClick = { onOpenUsageDetails(packageName) },
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("app_details_open_usage_button"),
                  )
                } else {
                  Text(
                    text = "Usage Access is optional and currently off. Enable it to view OS-reported foreground duration.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  WtmpSecondaryButton(
                    text = "Review Usage Access",
                    leadingIcon = WtmpIcons.PrivacyTip,
                    onClick = onOpenUsageAccess,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }

            // Actions
            Column(verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs)) {
              WtmpPrimaryButton(
                text = "Open Android App Info",
                leadingIcon = WtmpIcons.OpenInNew,
                onClick = {
                  try {
                    context.startActivity(WtmpSettingsIntents.appDetailsSettings(packageName))
                  } catch (_: ActivityNotFoundException) {
                    onShowMessage("Android App Info screen is unavailable.")
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("app_details_system_info_button"),
              )
              WtmpSecondaryButton(
                text = "Copy package name",
                leadingIcon = WtmpIcons.Copy,
                onClick = {
                  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  clipboard?.setPrimaryClip(ClipData.newPlainText("Package name", packageName))
                  onShowMessage("Package name copied.")
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("app_details_copy_package_button"),
              )
              if (canLaunch) {
                WtmpSecondaryButton(
                  text = "Open app",
                  leadingIcon = WtmpIcons.OpenInNew,
                  onClick = {
                    val intent = getLaunchIntent(packageName)
                    if (intent != null) {
                      try {
                        context.startActivity(intent)
                      } catch (_: ActivityNotFoundException) {
                        onShowMessage("Could not launch this app.")
                      } catch (_: SecurityException) {
                        onShowMessage("Android blocked launching this app.")
                      }
                    } else {
                      onShowMessage("No launch activity found.")
                    }
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_details_launch_button"),
                )
              }
            }

            Spacer(modifier = Modifier.height(WtmpSpacing.sm))
          }
        }
      }
    }
  }
}

@Composable
private fun DetailMetadataRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(end = WtmpSpacing.md),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.tabular(),
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f, fill = false),
    )
  }
}
