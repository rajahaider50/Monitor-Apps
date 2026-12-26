package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.components.WtmpEmptyState
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.theme.WtmpSpacing

/**
 * Honest Doc 03 destination shells for Phases 5–10 hardware/feature modules.
 * Prevents dead buttons while clearly labeling when each live integration activates.
 */
@Composable
fun PhaseModuleShellScreen(
  title: String,
  description: String,
  phaseLabel: String,
  icon: ImageVector,
  onBack: () -> Unit,
  primaryActionLabel: String? = null,
  onPrimaryAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    WtmpTopAppBar(title = title, onNavigateBack = onBack)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(
        modifier = Modifier
          .widthIn(max = 560.dp)
          .padding(WtmpSpacing.md),
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        WtmpEmptyState(
          title = phaseLabel,
          message = description,
          icon = icon,
          actionLabel = primaryActionLabel,
          onActionClick = onPrimaryAction,
        )
      }
    }
  }
}

@Composable
fun ScreenCaptureIntroShell(
  onBack: () -> Unit,
  onViewPermissionDetails: () -> Unit,
) {
  PhaseModuleShellScreen(
    title = "Screen capture",
    description = "Before recording begins, Android shows its system consent prompt and keeps a visible notification and privacy indicator active. Live MediaProjection capture connects in Phase 8.",
    phaseLabel = "Scheduled for Phase 8",
    icon = WtmpIcons.ScreenCapture,
    onBack = onBack,
    primaryActionLabel = "Review capture disclosure",
    onPrimaryAction = onViewPermissionDetails,
  )
}

@Composable
fun CameraCaptureShell(
  onBack: () -> Unit,
  onViewPermissionDetails: () -> Unit,
) {
  PhaseModuleShellScreen(
    title = "Camera capture",
    description = "Visible CameraX preview with explicit shutter button and review screen connects in Phase 7. Camera never activates secretly or in the background.",
    phaseLabel = "Scheduled for Phase 7",
    icon = WtmpIcons.Camera,
    onBack = onBack,
    primaryActionLabel = "Review camera permission",
    onPrimaryAction = onViewPermissionDetails,
  )
}

@Composable
fun AppLockShell(onBack: () -> Unit) {
  PhaseModuleShellScreen(
    title = "App lock",
    description = "Android BiometricPrompt and device-credential lock for WTMP V2 screens connects in Phase 10. No custom PIN is collected or stored.",
    phaseLabel = "Scheduled for Phase 10",
    icon = WtmpIcons.Lock,
    onBack = onBack,
  )
}
