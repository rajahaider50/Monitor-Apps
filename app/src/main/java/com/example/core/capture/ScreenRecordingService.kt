package com.example.core.capture

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.WtmpApplication
import com.example.core.common.WtmpFormatters
import com.example.data.local.entities.EventReliability
import com.example.data.local.entities.MediaItemEntity
import com.example.data.local.entities.MediaTypes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

/**
 * User-consented video-only MediaProjection foreground service (no RECORD_AUDIO).
 * Follows Android 14+ requirement: calls startForeground(..., MEDIA_PROJECTION)
 * BEFORE calling getMediaProjection(), and registers MediaProjection.Callback.
 */
class ScreenRecordingService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var tickerJob: Job? = null

  private var mediaProjection: MediaProjection? = null
  private var virtualDisplay: VirtualDisplay? = null
  private var mediaRecorder: MediaRecorder? = null

  private var outputFile: File? = null
  private var startedAtMs: Long = 0L
  private var recordWidth: Int = 0
  private var recordHeight: Int = 0
  private var isStopping: Boolean = false

  private val projectionCallback = object : MediaProjection.Callback() {
    override fun onStop() {
      stopRecordingAndFinalize(stoppedBySystem = true)
    }
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_START -> {
        val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
        val dataIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
          @Suppress("DEPRECATION")
          intent.getParcelableExtra(EXTRA_RESULT_DATA)
        }
        if (resultCode != Activity.RESULT_OK || dataIntent == null) {
          sessionManager().update(
            ScreenCaptureState.Error("Screen capture consent was cancelled or unavailable."),
          )
          stopSelf()
          return START_NOT_STICKY
        }
        startForegroundForProjection(0L)
        startRecordingSession(resultCode, dataIntent)
      }
      ACTION_STOP -> {
        stopRecordingAndFinalize(stoppedBySystem = false)
      }
      else -> {
        stopSelf()
      }
    }
    return START_NOT_STICKY
  }

  private fun startForegroundForProjection(elapsedMs: Long) {
    val notification = buildNotification(elapsedMs)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      startForeground(
        NOTIFICATION_ID,
        notification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION,
      )
    } else {
      startForeground(NOTIFICATION_ID, notification)
    }
  }

  private fun startRecordingSession(resultCode: Int, consentData: Intent) {
    val container = (application as WtmpApplication).container
    val freeBytes = ScreenCaptureSpecs.availableBytesAt(container.storagePaths.recordingsDir)
    if (freeBytes < ScreenCaptureSpecs.MIN_FREE_STORAGE_BYTES) {
      failAndShutdown("Not enough local storage to start screen capture (at least 25 MB required).")
      return
    }

    sessionManager().update(ScreenCaptureState.Starting)

    val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
    if (manager == null) {
      failAndShutdown("Android MediaProjection service is unavailable on this device.")
      return
    }

    val (rawW, rawH, densityDpi) = readDisplayMetrics()
    val (w, h) = ScreenCaptureSpecs.computeRecordingDimensions(rawW, rawH)
    recordWidth = w
    recordHeight = h

    val file = container.storagePaths.createRecordingFile("wtmp_screen_${System.currentTimeMillis()}")
    outputFile = file

    try {
      val projection = manager.getMediaProjection(resultCode, consentData)
      if (projection == null) {
        failAndShutdown("Could not initialize MediaProjection session.")
        return
      }
      mediaProjection = projection
      projection.registerCallback(projectionCallback, Handler(Looper.getMainLooper()))

      val maxFileBytes = ScreenCaptureSpecs.computeMaxRecordingBytes(freeBytes)
      val recorder = MediaRecorder(this).apply {
        setVideoSource(MediaRecorder.VideoSource.SURFACE)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setVideoEncoder(MediaRecorder.VideoEncoder.H264)
        setVideoEncodingBitRate(ScreenCaptureSpecs.DEFAULT_BITRATE_BPS)
        setVideoFrameRate(ScreenCaptureSpecs.DEFAULT_FPS)
        setVideoSize(w, h)
        setOutputFile(file.absolutePath)
        if (maxFileBytes > 0L) {
          setMaxFileSize(maxFileBytes)
        }
        setOnInfoListener { _, what, _ ->
          if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED) {
            stopRecordingAndFinalize(stoppedBySystem = true, reason = "Storage limit reached")
          }
        }
        prepare()
      }
      mediaRecorder = recorder

      virtualDisplay = projection.createVirtualDisplay(
        VIRTUAL_DISPLAY_NAME,
        w,
        h,
        densityDpi,
        DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
        recorder.surface,
        null,
        null,
      )

      recorder.start()
      startedAtMs = System.currentTimeMillis()
      isStopping = false

      sessionManager().update(
        ScreenCaptureState.Recording(
          startedAtMs = startedAtMs,
          elapsedMs = 0L,
          outputFileName = file.name,
          width = w,
          height = h,
        ),
      )

      serviceScope.launch {
        container.securityEventRepository.logEvent(
          eventType = "SCREEN_CAPTURE_STARTED",
          title = "Screen capture started",
          description = "Visible video-only recording started (${w}×${h}).",
          reliabilityLabel = EventReliability.VERIFIED_LOCAL,
          timestamp = startedAtMs,
        )
      }

      startElapsedTicker()
    } catch (_: SecurityException) {
      cleanupResources()
      deleteEmptyOrCorruptFile()
      failAndShutdown("Android denied screen capture permission for this session.")
    } catch (e: Exception) {
      cleanupResources()
      deleteEmptyOrCorruptFile()
      failAndShutdown(e.message ?: "Could not start screen recording on this device.")
    }
  }

  private fun startElapsedTicker() {
    tickerJob?.cancel()
    tickerJob = serviceScope.launch {
      while (!isStopping) {
        delay(1_000L)
        val elapsed = (System.currentTimeMillis() - startedAtMs).coerceAtLeast(0L)
        sessionManager().update(
          ScreenCaptureState.Recording(
            startedAtMs = startedAtMs,
            elapsedMs = elapsed,
            outputFileName = outputFile?.name.orEmpty(),
            width = recordWidth,
            height = recordHeight,
          ),
        )
        val notifManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notifManager?.notify(NOTIFICATION_ID, buildNotification(elapsed))
      }
    }
  }

  private fun stopRecordingAndFinalize(stoppedBySystem: Boolean, reason: String? = null) {
    if (isStopping) return
    isStopping = true
    tickerJob?.cancel()
    sessionManager().update(ScreenCaptureState.Stopping)

    val container = (application as WtmpApplication).container
    val finishedAt = System.currentTimeMillis()
    val durationMs = if (startedAtMs > 0L) (finishedAt - startedAtMs).coerceAtLeast(0L) else 0L
    val file = outputFile
    val resolution = if (recordWidth > 0 && recordHeight > 0) "${recordWidth}×${recordHeight}" else "Unknown"

    val recorderStopOk = try {
      mediaRecorder?.stop()
      true
    } catch (_: RuntimeException) {
      false
    } finally {
      cleanupResources()
    }

    if (file == null || !file.exists() || !recorderStopOk || file.length() <= 0L) {
      file?.takeIf { it.exists() }?.delete()
      sessionManager().update(
        ScreenCaptureState.Error(
          message = reason ?: "Recording stopped before enough video frames were saved.",
          canRetry = true,
        ),
      )
      stopForeground(STOP_FOREGROUND_REMOVE)
      stopSelf()
      return
    }

    val mediaId = UUID.randomUUID().toString()
    val relativePath = container.storagePaths.relativePathOf(file)
    if (relativePath == null) {
      file.delete()
      failAndShutdown("Could not store recording inside WTMP V2 private storage.")
      return
    }

    val title = "Screen recording ${WtmpFormatters.formatDateTime(startedAtMs)}"
    val sizeBytes = file.length()

    serviceScope.launch {
      container.mediaRepository.saveMedia(
        MediaItemEntity(
          id = mediaId,
          mediaType = MediaTypes.SCREEN_RECORDING,
          relativePath = relativePath,
          title = title,
          createdAt = startedAtMs,
          durationMs = durationMs,
          sizeBytes = sizeBytes,
          resolution = resolution,
          storageCategory = "PRIVATE_APP_STORAGE",
        ),
      )
      container.securityEventRepository.logEvent(
        eventType = "SCREEN_CAPTURE_STOPPED",
        title = if (stoppedBySystem) "Screen capture ended by Android" else "Screen capture stopped",
        description = buildString {
          append("Saved local video (${WtmpFormatters.formatClockDuration(durationMs)}, ")
          append("${WtmpFormatters.formatBytes(sizeBytes)}).")
          if (!reason.isNullOrBlank()) append(" Reason: $reason.")
        },
        reliabilityLabel = EventReliability.VERIFIED_LOCAL,
        timestamp = finishedAt,
      )
      sessionManager().update(
        ScreenCaptureState.Completed(
          mediaId = mediaId,
          title = title,
          sizeBytes = sizeBytes,
          durationMs = durationMs,
          resolution = resolution,
        ),
      )
      stopForeground(STOP_FOREGROUND_REMOVE)
      stopSelf()
    }
  }

  private fun failAndShutdown(message: String) {
    sessionManager().update(ScreenCaptureState.Error(message = message, canRetry = true))
    stopForeground(STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  private fun cleanupResources() {
    runCatching { virtualDisplay?.release() }
    virtualDisplay = null

    runCatching { mediaRecorder?.reset() }
    runCatching { mediaRecorder?.release() }
    mediaRecorder = null

    runCatching { mediaProjection?.unregisterCallback(projectionCallback) }
    runCatching { mediaProjection?.stop() }
    mediaProjection = null
  }

  private fun deleteEmptyOrCorruptFile() {
    outputFile?.takeIf { it.exists() }?.delete()
    outputFile = null
  }

  private fun readDisplayMetrics(): Triple<Int, Int, Int> {
    val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val dm = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    val dpi = dm.getDisplay(Display.DEFAULT_DISPLAY)?.let { display ->
      val metrics = DisplayMetrics()
      @Suppress("DEPRECATION")
      display.getRealMetrics(metrics)
      metrics.densityDpi
    } ?: resources.displayMetrics.densityDpi

    val bounds = wm.currentWindowMetrics.bounds
    return Triple(bounds.width(), bounds.height(), dpi)
  }

  private fun createNotificationChannel() {
    val channel = NotificationChannel(
      CHANNEL_ID,
      "Screen capture status",
      NotificationManager.IMPORTANCE_LOW,
    ).apply {
      description = "Shown whenever you actively start a WTMP V2 screen recording session."
      setShowBadge(false)
    }
    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    manager?.createNotificationChannel(channel)
  }

  private fun buildNotification(elapsedMs: Long): Notification {
    val openIntent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val openPendingIntent = PendingIntent.getActivity(
      this,
      1,
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val stopIntent = Intent(this, ScreenRecordingService::class.java).apply {
      action = ACTION_STOP
    }
    val stopPendingIntent = PendingIntent.getService(
      this,
      2,
      stopIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val elapsedText = WtmpFormatters.formatClockDuration(elapsedMs)
    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_wtmp_monochrome)
      .setContentTitle("Screen recording active")
      .setContentText("Recording video only · $elapsedText")
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .setCategory(NotificationCompat.CATEGORY_SERVICE)
      .setContentIntent(openPendingIntent)
      .addAction(0, "Stop", stopPendingIntent)
      .build()
  }

  private fun sessionManager(): ScreenCaptureSessionManager =
    (application as WtmpApplication).container.screenCaptureSessionManager

  override fun onDestroy() {
    tickerJob?.cancel()
    cleanupResources()
    serviceScope.cancel()
    super.onDestroy()
  }

  companion object {
    const val CHANNEL_ID = "wtmp_screen_capture"
    const val NOTIFICATION_ID = 8201
    const val VIRTUAL_DISPLAY_NAME = "WTMP_V2_ScreenCapture"
    const val ACTION_START = "com.example.action.SCREEN_CAPTURE_START"
    const val ACTION_STOP = "com.example.action.SCREEN_CAPTURE_STOP"
    const val EXTRA_RESULT_CODE = "extra_result_code"
    const val EXTRA_RESULT_DATA = "extra_result_data"

    fun startRecording(context: Context, resultCode: Int, consentData: Intent) {
      val intent = Intent(context, ScreenRecordingService::class.java).apply {
        action = ACTION_START
        putExtra(EXTRA_RESULT_CODE, resultCode)
        putExtra(EXTRA_RESULT_DATA, consentData)
      }
      ContextCompat.startForegroundService(context, intent)
    }

    fun stopRecording(context: Context) {
      val intent = Intent(context, ScreenRecordingService::class.java).apply {
        action = ACTION_STOP
      }
      context.startService(intent)
    }
  }
}
