package com.example.core.capture

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import com.example.core.security.LocalStoragePaths
import com.example.data.local.entities.MediaItemEntity
import com.example.data.local.entities.MediaTypes
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class PendingPhotoCapture(
  val captureId: String,
  val draftFile: File,
  val width: Int,
  val height: Int,
  val sizeBytes: Long,
  val createdAtMs: Long,
  val lensLabel: String,
) {
  val resolutionLabel: String
    get() = if (width > 0 && height > 0) "${width}×${height}" else "Unknown"
}

/**
 * In-memory registry mapping opaque capture IDs to temporary app-private photo draft files.
 * Keeps raw filesystem paths out of Navigation Compose route arguments.
 */
class CameraDraftStore(private val storagePaths: LocalStoragePaths) {

  private val drafts = ConcurrentHashMap<String, PendingPhotoCapture>()

  fun createDraftFile(captureId: String = UUID.randomUUID().toString()): Pair<String, File> {
    val file = File(storagePaths.photosDir, "draft_${captureId}.jpg")
    return captureId to file
  }

  fun registerCapturedDraft(
    captureId: String,
    file: File,
    lensLabel: String,
    createdAtMs: Long = System.currentTimeMillis(),
  ): PendingPhotoCapture? {
    if (!file.exists() || file.length() <= 0L) return null
    val bounds = readImageBounds(file)
    val capture = PendingPhotoCapture(
      captureId = captureId,
      draftFile = file,
      width = bounds.first,
      height = bounds.second,
      sizeBytes = file.length(),
      createdAtMs = createdAtMs,
      lensLabel = lensLabel,
    )
    drafts[captureId] = capture
    return capture
  }

  fun getDraft(captureId: String): PendingPhotoCapture? = drafts[captureId]

  fun commitDraft(captureId: String, title: String = "Photo capture"): MediaItemEntity? {
    val draft = drafts.remove(captureId) ?: return null
    val source = draft.draftFile
    if (!source.exists()) return null

    val finalId = UUID.randomUUID().toString()
    val dest = storagePaths.createPhotoFile("wtmp_photo_${draft.createdAtMs}_${finalId.take(6)}")
    val moved = source.renameTo(dest) || runCatching {
      source.copyTo(dest, overwrite = true)
      source.delete()
    }.isSuccess
    if (!moved || !dest.exists()) return null

    val relative = storagePaths.relativePathOf(dest) ?: return null
    return MediaItemEntity(
      id = finalId,
      mediaType = MediaTypes.PHOTO,
      relativePath = relative,
      title = title,
      createdAt = draft.createdAtMs,
      durationMs = 0L,
      sizeBytes = dest.length(),
      resolution = draft.resolutionLabel,
      storageCategory = "PRIVATE_APP_STORAGE",
    )
  }

  fun discardDraft(captureId: String): Boolean {
    val draft = drafts.remove(captureId) ?: return false
    return !draft.draftFile.exists() || draft.draftFile.delete()
  }

  companion object {
    fun readImageBounds(file: File): Pair<Int, Int> {
      val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(file.absolutePath, opts)
      return opts.outWidth.coerceAtLeast(0) to opts.outHeight.coerceAtLeast(0)
    }

    /** Decode a preview bitmap safely bounded to avoid OutOfMemoryError on large photos. */
    fun decodeBoundedBitmap(file: File, maxDimensionPx: Int = 1440): Bitmap? {
      if (!file.exists()) return null
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(file.absolutePath, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

      var inSampleSize = 1
      val maxRaw = maxOf(bounds.outWidth, bounds.outHeight)
      while (maxRaw / inSampleSize > maxDimensionPx) {
        inSampleSize *= 2
      }
      val decodeOpts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
      val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null

      val rotationDegrees = readExifRotation(file)
      if (rotationDegrees == 0) return decoded
      val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
      return runCatching {
        val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (rotated !== decoded) decoded.recycle()
        rotated
      }.getOrDefault(decoded)
    }

    private fun readExifRotation(file: File): Int = runCatching {
      val exif = ExifInterface(file.absolutePath)
      when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
      }
    }.getOrDefault(0)
  }
}
