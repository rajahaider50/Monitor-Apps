package com.example.core.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import com.example.data.local.entities.InstalledAppEntity

object AppVisibilityStates {
  const val LAUNCHER_VISIBLE = "LAUNCHER_VISIBLE"
}

data class AppDetailMetadata(
  val packageName: String,
  val label: String,
  val versionName: String,
  val versionCode: Long,
  val isSystemApp: Boolean,
  val isEnabled: Boolean,
  val firstInstallTimeMs: Long,
  val lastUpdateTimeMs: Long,
  val targetSdkVersion: Int,
  val minSdkVersion: Int,
  val visibilitySource: String,
  val hasLaunchIntent: Boolean,
)

interface InstalledAppsSource {
  fun scanLaunchableApps(nowMs: Long = System.currentTimeMillis()): List<InstalledAppEntity>
  fun loadAppMetadata(packageName: String): AppDetailMetadata?
  fun loadAppIcon(packageName: String): Drawable?
  fun getLaunchIntent(packageName: String): Intent?
}

/**
 * Narrow PackageManager source querying only launcher-visible apps (ACTION_MAIN + CATEGORY_LAUNCHER).
 * Does not require QUERY_ALL_PACKAGES.
 */
class AndroidInstalledAppsSource(private val context: Context) : InstalledAppsSource {

  private val packageManager: PackageManager
    get() = context.packageManager

  override fun scanLaunchableApps(nowMs: Long): List<InstalledAppEntity> {
    val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
      addCategory(Intent.CATEGORY_LAUNCHER)
    }
    val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      packageManager.queryIntentActivities(
        launcherIntent,
        PackageManager.ResolveInfoFlags.of(0L),
      )
    } else {
      @Suppress("DEPRECATION")
      packageManager.queryIntentActivities(launcherIntent, 0)
    }

    val seenPackages = LinkedHashMap<String, InstalledAppEntity>()
    for (info in resolved) {
      val activityInfo = info.activityInfo ?: continue
      val pkg = activityInfo.packageName ?: continue
      if (seenPackages.containsKey(pkg)) continue

      val pkgInfo = getPackageInfoSafe(pkg)
      val appInfo = pkgInfo?.applicationInfo ?: activityInfo.applicationInfo
      val label = runCatching { info.loadLabel(packageManager)?.toString() }
        .getOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: runCatching { appInfo?.loadLabel(packageManager)?.toString() }
          .getOrNull()
          ?.takeIf { it.isNotBlank() }
        ?: pkg

      val versionName = pkgInfo?.versionName?.takeIf { it.isNotBlank() } ?: "Unknown"
      val versionCode = pkgInfo?.longVersionCode ?: 0L
      val isSystemApp = appInfo?.let { (it.flags and ApplicationInfo.FLAG_SYSTEM) != 0 } ?: false

      seenPackages[pkg] = InstalledAppEntity(
        packageName = pkg,
        label = label,
        versionName = versionName,
        versionCode = versionCode,
        isSystemApp = isSystemApp,
        firstSeenAt = nowMs,
        lastScannedAt = nowMs,
        visibilityState = AppVisibilityStates.LAUNCHER_VISIBLE,
      )
    }

    return seenPackages.values.sortedBy { it.label.lowercase() }
  }

  override fun loadAppMetadata(packageName: String): AppDetailMetadata? {
    if (packageName.isBlank()) return null
    val pkgInfo = getPackageInfoSafe(packageName) ?: return null
    val appInfo = pkgInfo.applicationInfo ?: return null
    val label = runCatching { appInfo.loadLabel(packageManager)?.toString() }
      .getOrNull()
      ?.takeIf { it.isNotBlank() }
      ?: packageName
    return AppDetailMetadata(
      packageName = pkgInfo.packageName,
      label = label,
      versionName = pkgInfo.versionName?.takeIf { it.isNotBlank() } ?: "Unknown",
      versionCode = pkgInfo.longVersionCode,
      isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
      isEnabled = appInfo.enabled,
      firstInstallTimeMs = pkgInfo.firstInstallTime.coerceAtLeast(0L),
      lastUpdateTimeMs = pkgInfo.lastUpdateTime.coerceAtLeast(0L),
      targetSdkVersion = appInfo.targetSdkVersion,
      minSdkVersion = appInfo.minSdkVersion,
      visibilitySource = "Launcher intent (ACTION_MAIN / CATEGORY_LAUNCHER)",
      hasLaunchIntent = getLaunchIntent(packageName) != null,
    )
  }

  override fun loadAppIcon(packageName: String): Drawable? {
    if (packageName.isBlank()) return null
    return try {
      packageManager.getApplicationIcon(packageName)
    } catch (_: PackageManager.NameNotFoundException) {
      null
    } catch (_: RuntimeException) {
      null
    }
  }

  override fun getLaunchIntent(packageName: String): Intent? {
    if (packageName.isBlank()) return null
    return try {
      packageManager.getLaunchIntentForPackage(packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    } catch (_: RuntimeException) {
      null
    }
  }

  private fun getPackageInfoSafe(packageName: String): PackageInfo? {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(
          packageName,
          PackageManager.PackageInfoFlags.of(0L),
        )
      } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
      }
    } catch (_: PackageManager.NameNotFoundException) {
      null
    } catch (_: RuntimeException) {
      null
    }
  }
}
