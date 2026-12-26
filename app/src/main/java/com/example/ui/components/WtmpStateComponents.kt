package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.WtmpSpacing
import com.example.ui.theme.WtmpTheme

enum class WtmpStatusTone {
  NEUTRAL,
  PRIMARY,
  SUCCESS,
  WARNING,
  ERROR,
}

@Composable
fun WtmpStatusTone.containerColor(): Color = when (this) {
  WtmpStatusTone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant
  WtmpStatusTone.PRIMARY -> MaterialTheme.colorScheme.primaryContainer
  WtmpStatusTone.SUCCESS -> WtmpTheme.extendedColors.successContainer
  WtmpStatusTone.WARNING -> WtmpTheme.extendedColors.warningContainer
  WtmpStatusTone.ERROR -> MaterialTheme.colorScheme.errorContainer
}

@Composable
fun WtmpStatusTone.contentColor(): Color = when (this) {
  WtmpStatusTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
  WtmpStatusTone.PRIMARY -> MaterialTheme.colorScheme.primary
  WtmpStatusTone.SUCCESS -> WtmpTheme.extendedColors.success
  WtmpStatusTone.WARNING -> WtmpTheme.extendedColors.warning
  WtmpStatusTone.ERROR -> MaterialTheme.colorScheme.error
}

/** Accessible badge pairing an icon with a readable text label (never color alone). */
@Composable
fun WtmpStatusBadge(
  label: String,
  tone: WtmpStatusTone,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  Surface(
    modifier = modifier,
    color = tone.containerColor(),
    shape = CircleShape,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = WtmpSpacing.sm, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.xxs),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = tone.contentColor(),
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = tone.contentColor(),
      )
    }
  }
}

@Composable
fun WtmpEmptyState(
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  icon: ImageVector = WtmpIcons.EmptyBox,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  secondaryActionLabel: String? = null,
  onSecondaryActionClick: (() -> Unit)? = null,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(WtmpSpacing.xl),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.size(64.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(32.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(WtmpSpacing.md))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(WtmpSpacing.xs))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (actionLabel != null && onActionClick != null) {
      Spacer(modifier = Modifier.height(WtmpSpacing.lg))
      WtmpPrimaryButton(
        text = actionLabel,
        onClick = onActionClick,
        modifier = Modifier.testTag("empty_state_primary_action"),
      )
    }
    if (secondaryActionLabel != null && onSecondaryActionClick != null) {
      Spacer(modifier = Modifier.height(WtmpSpacing.xs))
      TextButton(
        onClick = onSecondaryActionClick,
        modifier = Modifier.testTag("empty_state_secondary_action"),
      ) {
        Text(text = secondaryActionLabel)
      }
    }
  }
}

@Composable
fun WtmpErrorState(
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  retryLabel: String = stringResource(R.string.action_retry),
  onRetry: (() -> Unit)? = null,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(WtmpSpacing.xl),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.errorContainer,
      modifier = Modifier.size(64.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = WtmpIcons.Error,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(32.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(WtmpSpacing.md))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(WtmpSpacing.xs))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (onRetry != null) {
      Spacer(modifier = Modifier.height(WtmpSpacing.lg))
      WtmpSecondaryButton(
        text = retryLabel,
        onClick = onRetry,
        leadingIcon = WtmpIcons.Refresh,
        modifier = Modifier.testTag("error_state_retry_button"),
      )
    }
  }
}

@Composable
fun WtmpLoadingState(
  message: String = stringResource(R.string.state_loading),
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(WtmpSpacing.xl),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    CircularProgressIndicator(
      color = MaterialTheme.colorScheme.primary,
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.size(36.dp),
      strokeWidth = 3.dp,
    )
    Spacer(modifier = Modifier.height(WtmpSpacing.md))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
fun WtmpConfirmDialog(
  title: String,
  message: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  cancelLabel: String = stringResource(R.string.action_cancel),
  isDestructive: Boolean = false,
  icon: ImageVector? = if (isDestructive) WtmpIcons.Warning else WtmpIcons.Info,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    containerColor = WtmpTheme.extendedColors.surfaceElevated,
    icon = icon?.let {
      {
        Icon(
          imageVector = it,
          contentDescription = null,
          tint = if (isDestructive) {
            MaterialTheme.colorScheme.error
          } else {
            MaterialTheme.colorScheme.primary
          },
        )
      }
    },
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    confirmButton = {
      TextButton(
        onClick = onConfirm,
        colors = ButtonDefaults.textButtonColors(
          contentColor = if (isDestructive) {
            MaterialTheme.colorScheme.error
          } else {
            MaterialTheme.colorScheme.primary
          },
        ),
        modifier = Modifier.testTag("confirm_dialog_confirm_button"),
      ) {
        Spacer(modifier = Modifier.width(WtmpSpacing.xxs))
        Text(text = confirmLabel)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("confirm_dialog_cancel_button"),
      ) {
        Text(text = cancelLabel)
      }
    },
  )
}
