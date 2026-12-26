package com.example.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.capture.CameraDraftStore
import com.example.core.capture.PendingPhotoCapture
import com.example.core.common.WtmpFormatters
import com.example.core.permissions.WtmpSettingsIntents
import com.example.ui.components.WtmpConfirmDialog
import com.example.ui.components.WtmpEmptyState
import com.example.ui.components.WtmpIconButton
import com.example.ui.components.WtmpIcons
import com.example.ui.components.WtmpLoadingState
import com.example.ui.components.WtmpPrimaryButton
import com.example.ui.components.WtmpSecondaryButton
import com.example.ui.components.WtmpStatusBadge
import com.example.ui.components.WtmpStatusTone
import com.example.ui.components.WtmpTopAppBar
import com.example.ui.theme.WtmpSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun CameraCaptureScreen(
  hasCameraHardware: Boolean,
  createDraftTarget: () -> Pair<String, File>,
  onPhotoCaptured: (captureId: String, file: File, lensLabel: String) -> PendingPhotoCapture?,
  onOpenCameraPermissionDetails: () -> Unit,
  onPermissionStateChanged: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val view = LocalView.current

  var hasPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED,
    )
  }
  var permissionDeniedOnce by rememberSaveable { mutableStateOf(false) }
  var lensFacing by rememberSaveable { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
  var hasBackCamera by remember { mutableStateOf(false) }
  var hasFrontCamera by remember { mutableStateOf(false) }
  var isCapturing by remember { mutableStateOf(false) }
  var cameraError by remember { mutableStateOf<String?>(null) }
  var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasPermission = granted
    if (!granted) permissionDeniedOnce = true
    onPermissionStateChanged()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      WtmpTopAppBar(
        title = "Camera capture",
        onNavigateBack = onBack,
        actions = {
          if (hasPermission && hasCameraHardware) {
            Box(modifier = Modifier.padding(end = WtmpSpacing.sm)) {
              WtmpStatusBadge(
                label = "Visible",
                tone = WtmpStatusTone.PRIMARY,
                icon = WtmpIcons.Camera,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.Center,
    ) {
      when {
        !hasCameraHardware -> {
          WtmpEmptyState(
            title = "Camera unavailable",
            message = "This device does not report a usable camera sensor.",
            icon = WtmpIcons.Camera,
            actionLabel = "Go back",
            onActionClick = onBack,
          )
        }
        !hasPermission -> {
          Column(
            modifier = Modifier
              .widthIn(max = 560.dp)
              .verticalScroll(rememberScrollState())
              .padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            WtmpEmptyState(
              title = "Camera permission needed",
              message = "Camera preview opens only while this screen is visible and captures a photo only when you press the shutter. It never activates in the background.",
              icon = WtmpIcons.Camera,
              actionLabel = "Allow camera",
              onActionClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            )
            if (permissionDeniedOnce) {
              WtmpSecondaryButton(
                text = "Open Android App Settings",
                leadingIcon = WtmpIcons.OpenInNew,
                onClick = {
                  try {
                    context.startActivity(WtmpSettingsIntents.appDetailsSettings(context.packageName))
                  } catch (_: ActivityNotFoundException) {
                    onOpenCameraPermissionDetails()
                  }
                },
              )
            }
            WtmpSecondaryButton(
              text = "Review camera disclosure",
              leadingIcon = WtmpIcons.PrivacyTip,
              onClick = onOpenCameraPermissionDetails,
              modifier = Modifier.testTag("camera_permission_disclosure_button"),
            )
          }
        }
        else -> {
          val previewView = remember {
            PreviewView(context).apply {
              implementationMode = PreviewView.ImplementationMode.COMPATIBLE
              scaleType = PreviewView.ScaleType.FILL_CENTER
            }
          }

          DisposableEffect(lifecycleOwner, lensFacing) {
            val mainExecutor = ContextCompat.getMainExecutor(context)
            val providerFuture = ProcessCameraProvider.getInstance(context)
            var activeProvider: ProcessCameraProvider? = null
            var cancelled = false

            providerFuture.addListener({
              if (cancelled) return@addListener
              try {
                val provider = providerFuture.get()
                activeProvider = provider
                hasBackCamera = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                hasFrontCamera = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)

                val selector = when {
                  lensFacing == CameraSelector.LENS_FACING_FRONT && hasFrontCamera ->
                    CameraSelector.DEFAULT_FRONT_CAMERA
                  hasBackCamera -> CameraSelector.DEFAULT_BACK_CAMERA
                  hasFrontCamera -> CameraSelector.DEFAULT_FRONT_CAMERA
                  else -> {
                    cameraError = "No camera lens is available on this device."
                    return@addListener
                  }
                }

                val rotation = view.display?.rotation ?: Surface.ROTATION_0
                val preview = Preview.Builder()
                  .setTargetRotation(rotation)
                  .build()
                  .also { it.surfaceProvider = previewView.surfaceProvider }

                val capture = ImageCapture.Builder()
                  .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                  .setTargetRotation(rotation)
                  .build()

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                imageCapture = capture
                cameraError = null
              } catch (e: Exception) {
                cameraError = e.message ?: "Could not open camera preview."
              }
            }, mainExecutor)

            onDispose {
              cancelled = true
              runCatching { activeProvider?.unbindAll() }
              imageCapture = null
            }
          }

          Column(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 600.dp)
              .padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
              AndroidView(
                factory = { previewView },
                modifier = Modifier
                  .fillMaxSize()
                  .testTag("camera_preview_view"),
              )
              cameraError?.let { errorMsg ->
                Surface(
                  color = MaterialTheme.colorScheme.errorContainer,
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(WtmpSpacing.md)
                    .fillMaxWidth(),
                ) {
                  Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(WtmpSpacing.sm),
                  )
                }
              }
            }

            // Bottom shutter controls
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = WtmpSpacing.sm),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              WtmpIconButton(
                onClick = onOpenCameraPermissionDetails,
                imageVector = WtmpIcons.PrivacyTip,
                contentDescription = "Camera privacy disclosure",
                modifier = Modifier.size(56.dp),
              )

              Surface(
                onClick = {
                  val captureUseCase = imageCapture ?: return@Surface
                  if (isCapturing) return@Surface
                  isCapturing = true
                  cameraError = null
                  val (captureId, draftFile) = createDraftTarget()
                  val outputOptions = ImageCapture.OutputFileOptions.Builder(draftFile).build()
                  val lensLabel = if (lensFacing == CameraSelector.LENS_FACING_FRONT) "Front" else "Rear"
                  captureUseCase.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                      override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        isCapturing = false
                        val draft = onPhotoCaptured(captureId, draftFile, lensLabel)
                        if (draft == null) {
                          draftFile.takeIf { it.exists() }?.delete()
                          cameraError = "Photo file could not be verified."
                        }
                      }

                      override fun onError(exception: ImageCaptureException) {
                        isCapturing = false
                        draftFile.takeIf { it.exists() }?.delete()
                        cameraError = exception.message ?: "Photo capture failed."
                      }
                    },
                  )
                },
                enabled = !isCapturing && imageCapture != null,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                border = BorderStroke(4.dp, MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                  .size(72.dp)
                  .testTag("camera_shutter_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  if (isCapturing) {
                    CircularProgressIndicator(
                      color = MaterialTheme.colorScheme.onPrimary,
                      strokeWidth = 2.dp,
                      modifier = Modifier.size(28.dp),
                    )
                  } else {
                    Icon(
                      imageVector = WtmpIcons.Camera,
                      contentDescription = "Take photo",
                      tint = MaterialTheme.colorScheme.onPrimary,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                }
              }

              WtmpIconButton(
                onClick = {
                  lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                    CameraSelector.LENS_FACING_FRONT
                  } else {
                    CameraSelector.LENS_FACING_BACK
                  }
                },
                enabled = hasBackCamera && hasFrontCamera && !isCapturing,
                imageVector = WtmpIcons.CameraSwitch,
                contentDescription = "Switch front or rear camera",
                modifier = Modifier
                  .size(56.dp)
                  .testTag("camera_switch_button"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun CameraReviewScreen(
  draft: PendingPhotoCapture?,
  onSavePhoto: (PendingPhotoCapture) -> Unit,
  onRetake: (String) -> Unit,
  onDelete: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var bitmap by remember(draft?.captureId) { mutableStateOf<Bitmap?>(null) }
  var isLoading by remember(draft?.captureId) { mutableStateOf(draft != null) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  LaunchedEffect(draft?.captureId) {
    if (draft != null) {
      isLoading = true
      bitmap = withContext(Dispatchers.IO) {
        CameraDraftStore.decodeBoundedBitmap(draft.draftFile)
      }
      isLoading = false
    } else {
      isLoading = false
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      WtmpTopAppBar(
        title = "Review photo",
        onNavigateBack = onBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.Center,
    ) {
      when {
        isLoading -> WtmpLoadingState(message = "Loading captured photo...")
        draft == null -> WtmpEmptyState(
          title = "No photo draft available",
          message = "Return to the camera screen to capture a new photo.",
          icon = WtmpIcons.Photo,
          actionLabel = "Back to camera",
          onActionClick = onBack,
        )
        else -> {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 600.dp)
              .padding(WtmpSpacing.md),
            verticalArrangement = Arrangement.spacedBy(WtmpSpacing.md),
          ) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            ) {
              val preview = bitmap
              if (preview != null) {
                Image(
                  bitmap = preview.asImageBitmap(),
                  contentDescription = "Captured photo preview",
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.fillMaxSize(),
                )
              } else {
                WtmpEmptyState(
                  title = "Could not preview image",
                  message = "The photo file could not be decoded. You can retake or delete it.",
                  icon = WtmpIcons.Photo,
                )
              }
            }

            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(WtmpSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "${draft.resolutionLabel} · ${WtmpFormatters.formatBytes(draft.sizeBytes)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${draft.lensLabel} camera · Private app storage",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                WtmpStatusBadge(
                  label = "Draft",
                  tone = WtmpStatusTone.WARNING,
                )
              }
            }

            WtmpPrimaryButton(
              text = "Save to Media",
              leadingIcon = WtmpIcons.Success,
              onClick = { onSavePhoto(draft) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("camera_review_save_button"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(WtmpSpacing.sm),
            ) {
              WtmpSecondaryButton(
                text = "Retake",
                leadingIcon = WtmpIcons.Refresh,
                onClick = { onRetake(draft.captureId) },
                modifier = Modifier
                  .weight(1f)
                  .testTag("camera_review_retake_button"),
              )
              WtmpSecondaryButton(
                text = "Delete",
                leadingIcon = WtmpIcons.Delete,
                onClick = { showDeleteDialog = true },
                modifier = Modifier
                  .weight(1f)
                  .testTag("camera_review_delete_button"),
              )
            }
          }
        }
      }
    }
  }

  if (showDeleteDialog && draft != null) {
    WtmpConfirmDialog(
      title = "Delete photo draft?",
      message = "This photo has not been saved to Media and will be permanently removed from this device.",
      confirmLabel = "Delete",
      isDestructive = true,
      onConfirm = {
        showDeleteDialog = false
        onDelete(draft.captureId)
      },
      onDismiss = { showDeleteDialog = false },
    )
  }
}
