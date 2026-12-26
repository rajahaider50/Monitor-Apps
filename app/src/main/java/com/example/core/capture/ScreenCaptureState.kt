package com.example.core.capture

import android.os.StatFs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

sealed interface ScreenCaptureState {
  data object Idle : ScreenCaptureState
  data object Starting : ScreenCaptureState
  data class Recording(
    val startedAtMs: Long,
    val elapsedMs: Long,
    val outputFileName: String,
    val width: Int,
    val height: Int,
  ) : ScreenCaptureState
  data object Stopping : ScreenCaptureState
  data class Completed(
    val mediaId: String,
    val title: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val resolution: String,
  ) : ScreenCaptureState
  data class Error(
    val message: String,
    val canRetry: Boolean = true,
  ) : ScreenCaptureState
}

object ScreenCaptureSpecs {
  const val MIN_FREE_STORAGE_BYTES = 25L * 1024L * 1024L // 25 MB safety floor
  const val DEFAULT_MAX_EDGE_PX = 1280
  const val DEFAULT_FPS = 30
  const val DEFAULT_BITRATE_BPS = 4_000_000

  /**
   * Scale raw display dimensions down cleanly to even numbers capped at [maxEdge],
   * satisfying H.264 MediaRecorder encoder requirements.
   */
  fun computeRecordingDimensions(
    rawWidth: Int,
    rawHeight: Int,
    maxEdge: Int = DEFAULT_MAX_EDGE_PX,
  ): Pair<Int, Int> {
    val safeW = rawWidth.coerceAtLeast(320)
    val safeH = rawHeight.coerceAtLeast(320)
    val longest = maxOf(safeW, safeH)
    val scale = if (longest > maxEdge) maxEdge.toFloat() / longest.toFloat() else 1f
    val targetW = ((safeW * scale).toInt() / 2 * 2).coerceAtLeast(240)
    val targetH = ((safeH * scale).toInt() / 2 * 2).coerceAtLeast(240)
    return targetW to targetH
  }

  /** Compute a safe MediaRecorder maxFileSize leaving room for OS stability. */
  fun computeMaxRecordingBytes(availableBytes: Long): Long {
    val usable = (availableBytes - (MIN_FREE_STORAGE_BYTES / 2)).coerceAtLeast(0L)
    return usable.coerceAtMost(500L * 1024L * 1024L) // Cap individual session at 500 MB
  }

  fun availableBytesAt(dir: File): Long = runCatching {
    dir.mkdirs()
    val stat = StatFs(dir.absolutePath)
    stat.availableBytes
  }.getOrDefault(0L)
}

/** Shared live state bridge between ScreenRecordingService and Compose UI. */
class ScreenCaptureSessionManager {
  private val _state = MutableStateFlow<ScreenCaptureState>(ScreenCaptureState.Idle)
  val state: StateFlow<ScreenCaptureState> = _state.asStateFlow()

  fun update(newState: ScreenCaptureState) {
    _state.value = newState
  }

  fun resetToIdle() {
    if (_state.value !is ScreenCaptureState.Recording &&
      _state.value !is ScreenCaptureState.Starting &&
      _state.value !is ScreenCaptureState.Stopping
    ) {
      _state.value = ScreenCaptureState.Idle
    }
  }
}
