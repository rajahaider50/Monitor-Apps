package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.example.core.capture.ScreenCaptureSpecs
import com.example.core.capture.ScreenCaptureState
import com.example.ui.screens.CameraCaptureScreen
import com.example.ui.screens.ScreenCaptureIntroScreen
import com.example.ui.screens.ScreenCaptureSessionScreen
import com.example.ui.theme.WtmpTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WtmpCaptureUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun cameraCaptureScreen_showsUnavailableWhenNoHardware() {
    composeTestRule.setContent {
      WtmpTheme {
        CameraCaptureScreen(
          hasCameraHardware = false,
          createDraftTarget = { "id" to File("/tmp/unused.jpg") },
          onPhotoCaptured = { _, _, _ -> null },
          onOpenCameraPermissionDetails = {},
          onPermissionStateChanged = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithText("Camera unavailable").assertIsDisplayed()
  }

  @Test
  fun cameraCaptureScreen_requestsPermissionBeforePreview() {
    composeTestRule.setContent {
      WtmpTheme {
        CameraCaptureScreen(
          hasCameraHardware = true,
          createDraftTarget = { "id" to File("/tmp/unused.jpg") },
          onPhotoCaptured = { _, _, _ -> null },
          onOpenCameraPermissionDetails = {},
          onPermissionStateChanged = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithText("Camera permission needed").assertIsDisplayed()
    composeTestRule.onNodeWithText("Allow camera").assertIsDisplayed()
  }

  @Test
  fun screenCaptureIntro_disablesStartWhenStorageTooLow() {
    composeTestRule.setContent {
      WtmpTheme {
        ScreenCaptureIntroScreen(
          captureState = ScreenCaptureState.Idle,
          availableStorageBytes = ScreenCaptureSpecs.MIN_FREE_STORAGE_BYTES - 1L,
          onCaptureStarted = {},
          onOpenActiveSession = {},
          onOpenPermissionDetails = {},
          onShowMessage = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("screen_capture_start_button").performScrollTo().assertIsNotEnabled()
  }

  @Test
  fun screenCaptureIntro_enablesStartWithSufficientStorage() {
    composeTestRule.setContent {
      WtmpTheme {
        ScreenCaptureIntroScreen(
          captureState = ScreenCaptureState.Idle,
          availableStorageBytes = 200L * 1024L * 1024L,
          onCaptureStarted = {},
          onOpenActiveSession = {},
          onOpenPermissionDetails = {},
          onShowMessage = {},
          onBack = {},
        )
      }
    }
    composeTestRule.onNodeWithTag("screen_capture_start_button").performScrollTo().assertIsEnabled()
  }

  @Test
  fun screenCaptureSession_rendersActiveRecordingAndStopButton() {
    composeTestRule.setContent {
      WtmpTheme {
        ScreenCaptureSessionScreen(
          captureState = ScreenCaptureState.Recording(
            startedAtMs = 1_000L,
            elapsedMs = 15_000L,
            outputFileName = "session.mp4",
            width = 720,
            height = 1280,
          ),
          onStopRecording = {},
          onStartAnother = {},
          onViewInMedia = {},
          onResetAndBack = {},
        )
      }
    }
    composeTestRule.onNodeWithText("00:15").assertIsDisplayed()
    composeTestRule.onNodeWithTag("screen_capture_stop_button").assertIsDisplayed()
  }
}
