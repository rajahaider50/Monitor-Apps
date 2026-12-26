package com.example.core.security

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.core.common.WtmpFormatters
import java.io.File

/**
 * Safe app-private file path manager preventing path traversal outside WTMP V2 directories.
 */
class LocalStoragePaths(private val context: Context) {

  val rootDir: File get() = context.filesDir
  val photosDir: File get() = File(rootDir, "captures/photos").also { it.mkdirs() }
  val recordingsDir: File get() = File(rootDir, "captures/recordings").also { it.mkdirs() }
  val exportsDir: File get() = File(rootDir, "exports").also { it.mkdirs() }

  /**
   * Resolve a relative path strictly inside [rootDir].
   * Returns null if the resolved canonical path escapes [rootDir].
   */
  fun resolveSafeFile(relativePath: String): File? {
    if (relativePath.isBlank()) return null
    return try {
      val rootCanonical = rootDir.canonicalFile
      val target = File(rootDir, relativePath).canonicalFile
      if (target.path.startsWith(rootCanonical.path + File.separator)) target else null
    } catch (_: Exception) {
      null
    }
  }

  fun createPhotoFile(baseName: String = "photo_${System.currentTimeMillis()}"): File {
    val safeName = WtmpFormatters.sanitizeFileName(baseName, "photo")
    return File(photosDir, "$safeName.jpg")
  }

  fun createRecordingFile(baseName: String = "screen_${System.currentTimeMillis()}"): File {
    val safeName = WtmpFormatters.sanitizeFileName(baseName, "screen")
    return File(recordingsDir, "$safeName.mp4")
  }

  fun relativePathOf(file: File): String? = try {
    val rootPath = rootDir.canonicalPath + File.separator
    val filePath = file.canonicalPath
    if (filePath.startsWith(rootPath)) filePath.removePrefix(rootPath) else null
  } catch (_: Exception) {
    null
  }

  fun shareUriFor(file: File): Uri? {
    val safe = resolveSafeFile(relativePathOf(file) ?: return null) ?: return null
    if (!safe.exists()) return null
    return FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      safe,
    )
  }

  fun totalBytesInMediaDirs(): Long =
    directorySize(photosDir) + directorySize(recordingsDir)

  fun clearAllMediaAndExports(): Boolean {
    val a = deleteChildren(photosDir)
    val b = deleteChildren(recordingsDir)
    val c = deleteChildren(exportsDir)
    return a && b && c
  }

  private fun directorySize(dir: File): Long {
    if (!dir.exists()) return 0L
    return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
  }

  private fun deleteChildren(dir: File): Boolean {
    if (!dir.exists()) return true
    var ok = true
    dir.listFiles()?.forEach { child ->
      if (!child.deleteRecursively()) ok = false
    }
    return ok
  }
}
