package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-memory bounded LRU cache for real Android launcher icons (decoded off main thread).
 */
object AppIconCache {
  private const val MAX_ICONS = 96
  private val cache = LruCache<String, ImageBitmap>(MAX_ICONS)

  fun get(packageName: String): ImageBitmap? = synchronized(cache) {
    cache.get(packageName)
  }

  fun put(packageName: String, bitmap: ImageBitmap) {
    synchronized(cache) {
      cache.put(packageName, bitmap)
    }
  }

  fun clear() {
    synchronized(cache) {
      cache.evictAll()
    }
  }
}

fun drawableToBoundedImageBitmap(drawable: Drawable, maxPx: Int = 96): ImageBitmap {
  if (drawable is BitmapDrawable && drawable.bitmap != null &&
    drawable.bitmap.width <= maxPx && drawable.bitmap.height <= maxPx
  ) {
    return drawable.bitmap.asImageBitmap()
  }
  val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(maxPx) ?: maxPx
  val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(maxPx) ?: maxPx
  val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
  val canvas = Canvas(bitmap)
  drawable.setBounds(0, 0, canvas.width, canvas.height)
  drawable.draw(canvas)
  return bitmap.asImageBitmap()
}

@Composable
fun AppIconImage(
  packageName: String,
  contentDescription: String?,
  loadIcon: (String) -> Drawable?,
  modifier: Modifier = Modifier,
) {
  var bitmap by remember(packageName) { mutableStateOf(AppIconCache.get(packageName)) }

  LaunchedEffect(packageName) {
    if (bitmap == null && packageName.isNotBlank()) {
      val loaded = withContext(Dispatchers.IO) {
        val drawable = loadIcon(packageName) ?: return@withContext null
        runCatching { drawableToBoundedImageBitmap(drawable) }.getOrNull()
      }
      if (loaded != null) {
        AppIconCache.put(packageName, loaded)
        bitmap = loaded
      }
    }
  }

  val current = bitmap
  if (current != null) {
    Image(
      bitmap = current,
      contentDescription = contentDescription,
      contentScale = ContentScale.Fit,
      modifier = modifier.fillMaxSize(),
    )
  } else {
    Icon(
      imageVector = WtmpIcons.Apps,
      contentDescription = contentDescription,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = modifier.size(22.dp),
    )
  }
}
