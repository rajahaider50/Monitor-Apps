package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.core.capture.CameraDraftStore
import com.example.core.capture.ScreenCaptureState
import com.example.core.capture.ScreenRecordingService
import com.example.core.security.LocalStoragePaths
import com.example.data.local.entities.MediaTypes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WtmpCaptureIntegrationTest {

  private lateinit var context: Context
  private lateinit var storagePaths: LocalStoragePaths
  private lateinit var draftStore: CameraDraftStore

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    storagePaths = LocalStoragePaths(context)
    storagePaths.clearAllMediaAndExports()
    draftStore = CameraDraftStore(storagePaths)
    (context.applicationContext as WtmpApplication).container.screenCaptureSessionManager.update(
      ScreenCaptureState.Idle,
    )
  }

  @After
  fun tearDown() {
    storagePaths.clearAllMediaAndExports()
    (context.applicationContext as WtmpApplication).container.screenCaptureSessionManager.update(
      ScreenCaptureState.Idle,
    )
  }

  @Test
  fun cameraDraftStore_registersCommitsAndReadsRealDimensions() {
    val (captureId, draftFile) = draftStore.createDraftFile()
    val bitmap = Bitmap.createBitmap(160, 120, Bitmap.Config.ARGB_8888)
    FileOutputStream(draftFile).use { out ->
      bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }
    bitmap.recycle()

    val registered = draftStore.registerCapturedDraft(captureId, draftFile, lensLabel = "Rear")
    assertNotNull(registered)
    assertEquals(160, registered!!.width)
    assertEquals(120, registered.height)
    assertEquals("160×120", registered.resolutionLabel)

    val savedItem = draftStore.commitDraft(captureId, title = "Test photo")
    assertNotNull(savedItem)
    assertEquals(MediaTypes.PHOTO, savedItem!!.mediaType)
    assertTrue(savedItem.sizeBytes > 0L)
    assertEquals("160×120", savedItem.resolution)
    assertNull(draftStore.getDraft(captureId))

    val resolved = storagePaths.resolveSafeFile(savedItem.relativePath)
    assertNotNull(resolved)
    assertTrue(resolved!!.exists())
  }

  @Test
  fun cameraDraftStore_discardRemovesDraftFileFromDisk() {
    val (captureId, draftFile) = draftStore.createDraftFile()
    draftFile.writeBytes(byteArrayOf(1, 2, 3, 4))
    assertNotNull(draftStore.registerCapturedDraft(captureId, draftFile, lensLabel = "Front"))

    val discarded = draftStore.discardDraft(captureId)
    assertTrue(discarded)
    assertFalse(draftFile.exists())
    assertNull(draftStore.getDraft(captureId))
  }

  @Test
  fun screenRecordingService_cancelledConsentReportsErrorWithoutCrashing() {
    val container = (context.applicationContext as WtmpApplication).container
    val intent = Intent(context, ScreenRecordingService::class.java).apply {
      action = ScreenRecordingService.ACTION_START
      putExtra(ScreenRecordingService.EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
    }
    val controller = Robolectric.buildService(ScreenRecordingService::class.java, intent)
    controller.create().startCommand(0, 1)

    val state = container.screenCaptureSessionManager.state.value
    assertTrue("Expected Error state on cancelled consent, got $state", state is ScreenCaptureState.Error)
  }
}
