package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.WtmpSpacing
import com.example.ui.theme.tabular

@Composable
fun WtmpAppListItem(
  appName: String,
  packageName: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  usageLabel: String? = null,
  onMoreClick: (() -> Unit)? = null,
  iconContent: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 68.dp)
      .clickable(onClick = onClick)
      .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.xs),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.size(44.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        if (iconContent != null) {
          iconContent()
        } else {
          Icon(
            imageVector = WtmpIcons.Apps,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = appName,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = packageName,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (usageLabel != null) {
      Text(
        text = usageLabel,
        style = MaterialTheme.typography.labelMedium.tabular(),
        color = MaterialTheme.colorScheme.primary,
      )
    }
    if (onMoreClick != null) {
      WtmpIconButton(
        onClick = onMoreClick,
        imageVector = WtmpIcons.More,
        contentDescription = "App options for $appName",
      )
    }
  }
}

@Composable
fun WtmpActivityListItem(
  title: String,
  durationText: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  onClick: (() -> Unit)? = null,
  iconContent: (@Composable () -> Unit)? = null,
) {
  val rowModifier = if (onClick != null) {
    modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .clickable(onClick = onClick)
      .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.xs)
  } else {
    modifier
      .fillMaxWidth()
      .heightIn(min = 64.dp)
      .padding(horizontal = WtmpSpacing.md, vertical = WtmpSpacing.xs)
  }

  Row(
    modifier = rowModifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.size(40.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        if (iconContent != null) {
          iconContent()
        } else {
          Icon(
            imageVector = WtmpIcons.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    Text(
      text = durationText,
      style = MaterialTheme.typography.labelLarge.tabular(),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun WtmpMediaGridItem(
  title: String,
  dateLabel: String,
  sizeLabel: String,
  isVideo: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  durationLabel: String? = null,
  selected: Boolean = false,
  thumbnailContent: (@Composable () -> Unit)? = null,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (selected) 2.dp else 1.dp,
      color = if (selected) {
        MaterialTheme.colorScheme.primary
      } else {
        MaterialTheme.colorScheme.outlineVariant
      },
    ),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 10f)
          .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
      ) {
        if (thumbnailContent != null) {
          Box(modifier = Modifier.fillMaxSize()) { thumbnailContent() }
        } else {
          Icon(
            imageVector = if (isVideo) WtmpIcons.Video else WtmpIcons.Photo,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(32.dp),
          )
        }
        if (isVideo && durationLabel != null) {
          Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
            shape = CircleShape,
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(WtmpSpacing.xs),
          ) {
            Text(
              text = durationLabel,
              style = MaterialTheme.typography.labelSmall.tabular(),
              color = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.padding(horizontal = WtmpSpacing.xs, vertical = 2.dp),
            )
          }
        }
        if (selected) {
          Icon(
            imageVector = WtmpIcons.Success,
            contentDescription = "Selected",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(WtmpSpacing.xs)
              .size(22.dp),
          )
        }
      }
      Column(modifier = Modifier.padding(WtmpSpacing.sm)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
          Text(
            text = sizeLabel,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }
    }
  }
}
