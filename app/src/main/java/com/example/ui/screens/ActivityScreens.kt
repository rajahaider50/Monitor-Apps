package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.WtmpFormatters
import com.example.core.permissions.PermissionStatus
import com.example.core.permissions.WtmpSettingsIntents
import com.example.core.usage.UsageDailyBucket
import com.example.core.usage.UsageQueryResult
import com.example.core.usage.UsageRangeOption
import com.example.data.local.entities.InstalledAppEntity
import com.example.data.local.entities.UsageSummaryEntity
import com.example.ui.components.AppIconImage
import com.example.ui.components.WtmpActivityListItem
import com.example.ui.components.WtmpEmptyState
import com.example.ui.components.WtmpErrorState
import com.example.ui.components.WtmpFilterChip
import com.example.ui.components.WtmpIconButton
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpLoadingState
import com.example.ui.components.WtmpPrimaryButton
import com.example.ui.components.WtmpSecondaryButton
import com.example.ui.components.WtmpSectionHeader
import com.example.ui.components.WtmpStatusBadge
import com.example.ui.components.WtmpStatusCard
import com.example.ui.components.WtmpStatusTone
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.theme.WtmpSpacing
import com.example.ui.theme.tabular

@Composable
fun ActivityTabScreen(
  usageStatus: PermissionStatus,
  selectedRange: UsageRangeOption,
  usageReport: UsageQueryResult?,
  usageError: String?,
  isRefreshingUsage: Boolean,
  installedAppsByPackage: Map<String, InstalledAppEntity>,
  onSelectRange: (UsageRangeOption) -> Unit,
  onRefreshUsage: () -> Unit,
  onOpenUsageDetails: (String) -> Unit,
  onOpenUsageAccessExplanation: () -> Unit,
  onOpenSecurityEvents: () -> Unit,
  loadIcon: (String) -> Drawable?,
  modifier: Modifier = Modifier,
) {
  var showChartAsList by rememberSaveable { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .verticalScroll(rememberScrollState())
        .padding(WtmpSpacing.md),
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
    ) {
      if (usageStatus != PermissionStatus.GRANTED) {
        WtmpEmptyState(
          title = "Usage access is not enabled",
          message = "Android controls app-usage statistics. WTMP V2 cannot see what you viewed or typed inside an app.",
          icon = WtmpIcons.Activity,
          actionLabel = "Review Usage Access",
          onActionClick = onOpenUsageAccessExplanation,
        )
      } else {
        // Range selector + refresh
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
          ) {
            UsageRangeOption.entries.forEach { range ->
              WtmpFilterChip(
                label = range.label,
                selected = selectedRange == range,
                onClick = { onSelectRange(range) },
                modifier = Modifier.testTag("activity_range_chip_${range.name.lowercase()}"),
              )
            }
          }
          WtmpIconButton(
            onClick = onRefreshUsage,
            enabled = !isRefreshingUsage,
            imageVector = WtmpIcons.Refresh,
            contentDescription = "Refresh usage report",
            modifier = Modifier.testTag("activity_refresh_button"),
          )
        }

        when {
          isRefreshingUsage && usageReport == null -> {
            WtmpLoadingState(message = "Reading Android usage statistics...")
          }
          usageError != null && usageReport == null -> {
            WtmpErrorState(
              title = "Could not load usage report",
              message = usageError,
              onRetry = onRefreshUsage,
            )
          }
          usageReport == null || usageReport.totalDurationMs <= 0L -> {
            WtmpEmptyState(
              title = "No usage data reported yet",
              message = "Android UsageStatsManager returned 0 ms for ${selectedRange.label.lowercase()}. Open apps and refresh later.",
              icon = WtmpIcons.Schedule,
              actionLabel = "Refresh",
              onActionClick = onRefreshUsage,
            )
          }
          else -> {
            // Summary card
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("activity_summary_card"),
            ) {
              Column(
                modifier = Modifier.padding(WtmpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "OS-reported foreground time",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  WtmpStatusBadge(
                    label = "Android OS",
                    tone = WtmpStatusTone.PRIMARY,
                  )
                }
                Text(
                  text = WtmpFormatters.formatDuration(usageReport.totalDurationMs),
                  style = MaterialTheme.typography.headlineLarge.tabular(),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${usageReport.entries.size} apps · Updated ${WtmpFormatters.formatDateTime(usageReport.queriedAtMs)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            // Accessible daily chart with list alternative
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
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Daily breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  WtmpFilterChip(
                    label = if (showChartAsList) "Chart" else "List",
                    selected = showChartAsList,
                    onClick = { showChartAsList = !showChartAsList },
                    modifier = Modifier.testTag("activity_chart_toggle_button"),
                  )
                }

                if (showChartAsList) {
                  Column(verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs)) {
                    usageReport.dailyBuckets.forEach { bucket ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Text(
                          text = bucket.dateKey,
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                          text = WtmpFormatters.formatDuration(bucket.totalMs),
                          style = MaterialTheme.typography.bodyMedium.tabular(),
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    }
                  }
                } else {
                  WtmpUsageBarChart(
                    buckets = usageReport.dailyBuckets,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(140.dp)
                      .testTag("activity_usage_bar_chart"),
                  )
                }
              }
            }

            // Per-app ranked breakdown
            Column(verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs)) {
              WtmpSectionHeader(title = "Apps by foreground time")
              Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                val maxAppMs = usageReport.entries.firstOrNull()?.foregroundDurationMs?.coerceAtLeast(1L) ?: 1L
                Column {
                  usageReport.entries.forEachIndexed { index, entry ->
                    val appLabel = installedAppsByPackage[entry.packageName]?.label ?: entry.packageName
                    val share = (entry.foregroundDurationMs.toFloat() / maxAppMs.toFloat()).coerceIn(0f, 1f)
                    Column {
                      WtmpActivityListItem(
                        title = appLabel,
                        subtitle = entry.packageName,
                        durationText = WtmpFormatters.formatDuration(entry.foregroundDurationMs),
                        onClick = { onOpenUsageDetails(entry.packageName) },
                        iconContent = {
                          AppIconImage(
                            packageName = entry.packageName,
                            contentDescription = "$appLabel icon",
                            loadIcon = loadIcon,
                          )
                        },
                        modifier = Modifier.testTag("usage_item_${entry.packageName}"),
                      )
                      Box(
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(start = 72.dp, end = WtmpSpacing.md, bottom = WtmpSpacing.xs)
                          .height(4.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.surfaceVariant),
                      ) {
                        Box(
                          modifier = Modifier
                            .fillMaxWidth(share)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        )
                      }
                    }
                    if (index < usageReport.entries.lastIndex) {
                      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                  }
                }
              }
            }

            Text(
              text = "Reported by Android UsageStatsManager. WTMP V2 never reads messages, typed text, or private app screens.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      WtmpStatusCard(
        title = "Security events journal",
        subtitle = "Verified WTMP V2 local events (permissions, captures, data actions).",
        badgeLabel = "View",
        tone = WtmpStatusTone.PRIMARY,
        icon = WtmpIcons.Security,
        onClick = onOpenSecurityEvents,
        modifier = Modifier.testTag("activity_open_security_events_card"),
      )

      Spacer(modifier = Modifier.height(WtmpSpacing.sm))
    }
  }
}

@Composable
fun WtmpUsageBarChart(
  buckets: List<UsageDailyBucket>,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val maxMs = buckets.maxOfOrNull { it.totalMs }?.coerceAtLeast(1L) ?: 1L
  val summaryText = buildString {
    append("Usage bar chart. ")
    buckets.forEach { bucket ->
      append("${bucket.label}: ${WtmpFormatters.formatDuration(bucket.totalMs)}. ")
    }
  }

  Column(
    modifier = modifier.semantics { contentDescription = summaryText },
    verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
    ) {
      if (buckets.isEmpty()) return@Canvas
      val count = buckets.size
      val spacing = (size.width / count) * 0.25f
      val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(4f)
      val corner = CornerRadius(barWidth / 3f, barWidth / 3f)

      buckets.forEachIndexed { index, bucket ->
        val left = index * (barWidth + spacing)
        drawRoundRect(
          color = trackColor,
          topLeft = Offset(left, 0f),
          size = Size(barWidth, size.height),
          cornerRadius = corner,
        )
        if (bucket.totalMs > 0L) {
          val fraction = (bucket.totalMs.toFloat() / maxMs.toFloat()).coerceIn(0.05f, 1f)
          val barHeight = size.height * fraction
          drawRoundRect(
            color = primaryColor,
            topLeft = Offset(left, size.height - barHeight),
            size = Size(barWidth, barHeight),
            cornerRadius = corner,
          )
        }
      }
    }
    // Show concise x-axis labels (every few items for 30 days)
    val labelStep = when {
      buckets.size > 14 -> 5
      buckets.size > 7 -> 2
      else -> 1
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      buckets.forEachIndexed { index, bucket ->
        val show = index % labelStep == 0 || index == buckets.lastIndex
        Text(
          text = if (show) bucket.label else "",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Clip,
        )
      }
    }
  }
}

@Composable
fun UsageDetailsScreen(
  packageName: String,
  appLabel: String,
  history: List<UsageSummaryEntity>,
  rangeTotalMs: Long,
  selectedRange: UsageRangeOption,
  loadIcon: (String) -> Drawable?,
  onOpenAppDetails: (String) -> Unit,
  onShowMessage: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val latestUsed = history.maxOfOrNull { it.lastUsedAt } ?: 0L

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      WtmpTopAppBar(
        title = "Usage details",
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
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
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
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.size(56.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                AppIconImage(
                  packageName = packageName,
                  contentDescription = "$appLabel icon",
                  loadIcon = loadIcon,
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = appLabel,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
          ) {
            Text(
              text = "${selectedRange.label} foreground time",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = WtmpFormatters.formatDuration(rangeTotalMs),
              style = MaterialTheme.typography.headlineMedium.tabular(),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Last reported use: ${WtmpFormatters.formatDateTime(latestUsed)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        WtmpSectionHeader(title = "Stored daily history")
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (history.isEmpty()) {
            WtmpEmptyState(
              title = "No daily history stored",
              message = "Refresh the Activity report after Usage Access is enabled to store Android usage summaries locally.",
              icon = WtmpIcons.Schedule,
            )
          } else {
            Column {
              history.forEachIndexed { index, item ->
                WtmpActivityListItem(
                  title = item.dateKey,
                  subtitle = item.sourceState,
                  durationText = WtmpFormatters.formatDuration(item.foregroundDurationMs),
                )
                if (index < history.lastIndex) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
              }
            }
          }
        }

        WtmpPrimaryButton(
          text = "Open app details",
          leadingIcon = WtmpIcons.Apps,
          onClick = { onOpenAppDetails(packageName) },
          modifier = Modifier.fillMaxWidth(),
        )
        WtmpSecondaryButton(
          text = "Open Android App Info",
          leadingIcon = WtmpIcons.OpenInNew,
          onClick = {
            try {
              context.startActivity(WtmpSettingsIntents.appDetailsSettings(packageName))
            } catch (_: ActivityNotFoundException) {
              onShowMessage("Android App Info screen is unavailable.")
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
fun UsageSettingsScreen(
  usageStatus: PermissionStatus,
  defaultRange: UsageRangeOption,
  isRefreshingUsage: Boolean,
  onSelectDefaultRange: (UsageRangeOption) -> Unit,
  onRefreshUsage: () -> Unit,
  onOpenUsageAccess: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      WtmpTopAppBar(
        title = "Usage settings",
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
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        WtmpStatusCard(
          title = "Usage Access",
          subtitle = "Optional Android special access for foreground usage duration.",
          badgeLabel = usageStatus.label,
          tone = usageStatus.toTone(),
          icon = WtmpIcons.Activity,
          onClick = onOpenUsageAccess,
        )

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
          ) {
            Text(
              text = "Default report range",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            UsageRangeOption.entries.forEach { range ->
              Surface(
                onClick = { onSelectDefaultRange(range) },
                shape = MaterialTheme.shapes.small,
                color = if (defaultRange == range) {
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                  MaterialTheme.colorScheme.surface
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = WtmpSpacing.minTouchTarget)
                  .testTag("usage_settings_range_${range.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WtmpSpacing.sm, vertical = WtmpSpacing.xs),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
                ) {
                  RadioButton(selected = defaultRange == range, onClick = null)
                  Text(
                    text = range.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        WtmpPrimaryButton(
          text = if (isRefreshingUsage) "Refreshing..." else "Refresh usage now",
          leadingIcon = WtmpIcons.Refresh,
          enabled = !isRefreshingUsage && usageStatus == PermissionStatus.GRANTED,
          onClick = onRefreshUsage,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("usage_settings_refresh_button"),
        )

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Data source: Android UsageStatsManager. Reports only OS-aggregated foreground duration and last-used timestamps. Screen contents, messages, and typed text are never available to WTMP V2.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(WtmpSpacing.md),
          )
        }
      }
    }
  }
}
