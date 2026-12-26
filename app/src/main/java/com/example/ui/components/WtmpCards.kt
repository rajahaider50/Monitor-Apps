package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.WtmpSpacing
import com.example.ui.theme.WtmpTheme
import com.example.ui.theme.tabular

@Composable
fun WtmpStatusCard(
  title: String,
  subtitle: String,
  badgeLabel: String,
  tone: WtmpStatusTone,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  val content: @Composable () -> Unit = {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(WtmpSpacing.md),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
    ) {
      Surface(
        shape = MaterialTheme.shapes.small,
        color = tone.containerColor(),
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tone.contentColor(),
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      WtmpStatusBadge(label = badgeLabel, tone = tone)
    }
  }

  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      content()
    }
  } else {
    Surface(
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      content()
    }
  }
}

@Composable
fun WtmpMetricCard(
  label: String,
  value: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  supportingText: String? = null,
  onClick: (() -> Unit)? = null,
) {
  val content: @Composable () -> Unit = {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(WtmpSpacing.md),
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall.tabular(),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (supportingText != null) {
        Text(
          text = supportingText,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }

  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = modifier,
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      content()
    }
  } else {
    Surface(
      modifier = modifier,
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      content()
    }
  }
}

@Composable
fun WtmpPermissionCard(
  title: String,
  description: String,
  statusLabel: String,
  statusTone: WtmpStatusTone,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  onCardClick: (() -> Unit)? = null,
) {
  val content: @Composable () -> Unit = {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(WtmpSpacing.md),
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
      ) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = statusTone.contentColor(),
              modifier = Modifier.size(22.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        WtmpStatusBadge(
          label = statusLabel,
          tone = statusTone,
          icon = when (statusTone) {
            WtmpStatusTone.SUCCESS -> WtmpIcons.Success
            WtmpStatusTone.WARNING -> WtmpIcons.Warning
            WtmpStatusTone.ERROR -> WtmpIcons.Error
            else -> null
          },
        )
      }
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (actionLabel != null && onActionClick != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          WtmpSecondaryButton(
            text = actionLabel,
            onClick = onActionClick,
          )
        }
      }
    }
  }

  if (onCardClick != null) {
    Surface(
      onClick = onCardClick,
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      content()
    }
  } else {
    Surface(
      modifier = modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      content()
    }
  }
}

@Composable
fun WtmpCaptureSessionCard(
  isActive: Boolean,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  elapsedText: String? = null,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
) {
  val tone = if (isActive) WtmpStatusTone.PRIMARY else WtmpStatusTone.NEUTRAL
  val borderColor = if (isActive) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.outlineVariant
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = if (isActive) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(WtmpSpacing.md),
      verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = if (isActive) WtmpIcons.ScreenCapture else WtmpIcons.ScreenCaptureStop,
            contentDescription = null,
            tint = tone.contentColor(),
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        WtmpStatusBadge(
          label = stringResource(
            if (isActive) R.string.status_active else R.string.status_not_active,
          ),
          tone = tone,
        )
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (elapsedText != null || (actionLabel != null && onActionClick != null)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          if (elapsedText != null) {
            Text(
              text = elapsedText,
              style = MaterialTheme.typography.titleLarge.tabular(),
              color = MaterialTheme.colorScheme.onSurface,
            )
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }
          if (actionLabel != null && onActionClick != null) {
            if (isActive) {
              WtmpPrimaryButton(
                text = actionLabel,
                onClick = onActionClick,
                leadingIcon = WtmpIcons.Stop,
              )
            } else {
              WtmpSecondaryButton(
                text = actionLabel,
                onClick = onActionClick,
                leadingIcon = WtmpIcons.ScreenCapture,
              )
            }
          }
        }
      }
    }
  }
}

data class StorageSegment(
  val label: String,
  val bytes: Long,
  val color: Color,
)

@Composable
fun WtmpStorageBar(
  segments: List<StorageSegment>,
  totalLabel: String,
  modifier: Modifier = Modifier,
) {
  val totalBytes = segments.sumOf { it.bytes.coerceAtLeast(0L) }
  val summaryDescription = buildString {
    append(totalLabel)
    segments.forEach { seg ->
      append(", ")
      append(seg.label)
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .semantics { contentDescription = summaryDescription },
    verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(10.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
      if (totalBytes > 0L) {
        segments.forEach { seg ->
          val weight = (seg.bytes.coerceAtLeast(0L).toFloat() / totalBytes.toFloat())
          if (weight > 0.01f) {
            Box(
              modifier = Modifier
                .weight(weight)
                .fillMaxHeight()
                .background(seg.color),
            )
          }
        }
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm)) {
        segments.forEach { seg ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xxs),
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(seg.color),
            )
            Text(
              text = seg.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Text(
        text = totalLabel,
        style = MaterialTheme.typography.labelMedium.tabular(),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
