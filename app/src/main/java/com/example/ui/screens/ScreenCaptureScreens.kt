package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.capture.ScreenCaptureSpecs
import com.example.core.capture.ScreenCaptureState
import com.example.core.capture.ScreenRecordingService
import com.example.core.common.WtmpFormatters
import com.example.ui.components.WtmpEmptyState
import com.example.ui.components.WtmpErrorState
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpLoadingState
import com.example.ui.components.WtmpPrimaryButton
import com.example.ui.components.WtmpSecondaryButton
import com.example.ui.components.WtmpStatusBadge
import com.example.ui.components.WtmpStatusTone
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.theme.WtmpSpacing
import com.example.ui.theme.tabular

@Composable
fun ScreenCaptureIntroScreen(
  captureState: ScreenCaptureState,
  availableStorageBytes: Long,
  onCaptureStarted: () -> Unit,
  onOpenActiveSession: () -> Unit,
  onOpenPermissionDetails: () -> Unit,
  onShowMessage: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val hasEnoughStorage = availableStorageBytes >= ScreenCaptureSpecs.MIN_FREE_STORAGE_BYTES
  val isSessionActive = captureState is ScreenCaptureState.Recording ||
    captureState is ScreenCaptureState.Starting ||
    captureState is ScreenCaptureState.Stopping

  var hasNotificationPermission by remember {
    mutableStateOf(
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED,
    )
  }

  val projectionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.StartActivityForResult(),
  ) { result ->
    val data = result.data
    if (result.resultCode == Activity.RESULT_OK && data != null) {
      ScreenRecordingService.startRecording(context, result.resultCode, data)
      onCaptureStarted()
    } else {
      onShowMessage("Screen capture cancelled. Nothing was recorded.")
    }
  }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasNotificationPermission = granted
    if (!granted) {
      onShowMessage("Notification permission denied. Android may hide recording status alerts.")
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      WtmpTopAppBar(
        title = "Screen capture",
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
          Column(
            modifier = Modifier.padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = WtmpIcons.ScreenCapture,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
              WtmpStatusBadge(
                label = if (isSessionActive) "Active" else "Video only",
                tone = if (isSessionActive) WtmpStatusTone.PRIMARY else WtmpStatusTone.NEUTRAL,
              )
            }
            Text(
              text = "Session-based recording",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "WTMP V2 starts recording only after you tap Start and approve Android's built-in screen capture prompt.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Honest privacy disclosures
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
              text = "Before you start",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            DisclosureBullet("Android displays a visible privacy indicator and ongoing notification with a Stop button.")
            DisclosureBullet("Video only — microphone and internal audio are not requested or recorded.")
            DisclosureBullet("Protected apps (banking, passwords, DRM) may appear black by Android policy.")
            DisclosureBullet("Saved strictly inside WTMP V2 private storage until you export or delete.")
          }
        }

        // Storage status
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = if (hasEnoughStorage) {
            MaterialTheme.colorScheme.surface
          } else {
            MaterialTheme.colorScheme.errorContainer
          },
          border = BorderStroke(
            1.dp,
            if (hasEnoughStorage) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.error,
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(WtmpSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Available storage",
              style = MaterialTheme.typography.bodyMedium,
              color = if (hasEnoughStorage) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
              text = WtmpFormatters.formatBytes(availableStorageBytes),
              style = MaterialTheme.typography.titleSmall.tabular(),
              color = if (hasEnoughStorage) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
          WtmpSecondaryButton(
            text = "Allow recording notification",
            leadingIcon = WtmpIcons.Notifications,
            onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("screen_capture_notification_permission_button"),
          )
        }

        if (isSessionActive) {
          WtmpPrimaryButton(
            text = "Open active session",
            leadingIcon = WtmpIcons.ScreenCapture,
            onClick = onOpenActiveSession,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("screen_capture_open_active_button"),
          )
        } else {
          WtmpPrimaryButton(
            text = "Start recording",
            leadingIcon = WtmpIcons.ScreenCapture,
            enabled = hasEnoughStorage,
            onClick = {
              val manager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
              if (manager == null) {
                onShowMessage("MediaProjection is unavailable on this device.")
              } else {
                projectionLauncher.launch(manager.createScreenCaptureIntent())
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("screen_capture_start_button"),
          )
        }

        WtmpSecondaryButton(
          text = "Review capture disclosure",
          leadingIcon = WtmpIcons.PrivacyTip,
          onClick = onOpenPermissionDetails,
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(WtmpSpacing.sm))
      }
    }
  }
}

@Composable
fun ScreenCaptureSessionScreen(
  captureState: ScreenCaptureState,
  onStopRecording: () -> Unit,
  onStartAnother: () -> Unit,
  onViewInMedia: () -> Unit,
  onResetAndBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      WtmpTopAppBar(
        title = "Capture session",
        onNavigateBack = onResetAndBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 560.dp)
          .padding(WtmpSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
      ) {
        when (captureState) {
          ScreenCaptureState.Starting -> {
            WtmpLoadingState(message = "Starting visible screen capture...")
          }
          ScreenCaptureState.Stopping -> {
            WtmpLoadingState(message = "Finalizing local MP4 recording...")
          }
          is ScreenCaptureState.Recording -> {
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.primaryContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("screen_capture_active_card"),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(WtmpSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
              ) {
                WtmpStatusBadge(
                  label = "Recording video",
                  tone = WtmpStatusTone.PRIMARY,
                  icon = WtmpIcons.ScreenCapture,
                )
                Text(
                  text = WtmpFormatters.formatClockDuration(captureState.elapsedMs),
                  style = MaterialTheme.typography.displaySmall.tabular(),
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "${captureState.width}×${captureState.height} · Video only",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "You can also stop from Android's ongoing notification.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
              }
            }
            WtmpPrimaryButton(
              text = "Stop recording",
              leadingIcon = WtmpIcons.Stop,
              onClick = onStopRecording,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("screen_capture_stop_button"),
            )
          }
          is ScreenCaptureState.Completed -> {
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("screen_capture_completed_card"),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(WtmpSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(WtmpSpacing.xs),
              ) {
                WtmpStatusBadge(
                  label = "Saved locally",
                  tone = WtmpStatusTone.SUCCESS,
                  icon = WtmpIcons.Success,
                )
                Text(
                  text = captureState.title,
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${WtmpFormatters.formatClockDuration(captureState.durationMs)} · ${WtmpFormatters.formatBytes(captureState.sizeBytes)} · ${captureState.resolution}",
                  style = MaterialTheme.typography.bodyMedium.tabular(),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            WtmpPrimaryButton(
              text = "View in Media",
              leadingIcon = WtmpIcons.Media,
              onClick = onViewInMedia,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("screen_capture_view_media_button"),
            )
            WtmpSecondaryButton(
              text = "Done",
              onClick = onResetAndBack,
              modifier = Modifier.fillMaxWidth(),
            )
          }
          is ScreenCaptureState.Error -> {
            WtmpErrorState(
              title = "Screen capture stopped",
              message = captureState.message,
              retryLabel = "Try again",
              onRetry = onStartAnother,
            )
          }
          ScreenCaptureState.Idle -> {
            WtmpEmptyState(
              title = "No active recording",
              message = "Return to Screen capture setup to start a user-approved session.",
              icon = WtmpIcons.ScreenCaptureStop,
              actionLabel = "Set up recording",
              onActionClick = onStartAnother,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DisclosureBullet(text: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = WtmpIcons.Info,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(18.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
  }
}
