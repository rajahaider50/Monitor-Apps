package com.example

import com.example.core.capture.ScreenCaptureSessionManager
import com.example.core.capture.ScreenCaptureSpecs
import com.example.core.capture.ScreenCaptureState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WtmpCaptureSpecsTest {

  @Test
  fun computeRecordingDimensions_capsMaxEdgeAndProducesEvenValues() {
    val (w, h) = ScreenCaptureSpecs.computeRecordingDimensions(1080, 2400, maxEdge = 1280)
    assertTrue("Width must be even: $w", w % 2 == 0)
    assertTrue("Height must be even: $h", h % 2 == 0)
    assertTrue("Height must be <= 1280: $h", h <= 1280)
    assertEquals(1280, h)
  }

  @Test
  fun computeRecordingDimensions_preservesSmallerEvenDimensions() {
    val (w, h) = ScreenCaptureSpecs.computeRecordingDimensions(720, 1280, maxEdge = 1280)
    assertEquals(720, w)
    assertEquals(1280, h)
  }

  @Test
  fun computeMaxRecordingBytes_leavesSafetyHeadroomAndCapsAt500Mb() {
    assertEquals(0L, ScreenCaptureSpecs.computeMaxRecordingBytes(10L * 1024L * 1024L))
    val oneGb = 1024L * 1024L * 1024L
    assertEquals(500L * 1024L * 1024L, ScreenCaptureSpecs.computeMaxRecordingBytes(oneGb))
    val hundredMb = 100L * 1024L * 1024L
    assertTrue(ScreenCaptureSpecs.computeMaxRecordingBytes(hundredMb) < hundredMb)
  }

  @Test
  fun sessionManager_doesNotResetWhileActivelyRecording() {
    val manager = ScreenCaptureSessionManager()
    assertEquals(ScreenCaptureState.Idle, manager.state.value)

    val active = ScreenCaptureState.Recording(
      startedAtMs = 1_000L,
      elapsedMs = 4_000L,
      outputFileName = "test.mp4",
      width = 720,
      height = 1280,
    )
    manager.update(active)
    manager.resetToIdle()
    assertEquals(active, manager.state.value)

    val done = ScreenCaptureState.Completed("id1", "Title", 2048L, 4_000L, "720×1280")
    manager.update(done)
    manager.resetToIdle()
    assertEquals(ScreenCaptureState.Idle, manager.state.value)
  }
}
