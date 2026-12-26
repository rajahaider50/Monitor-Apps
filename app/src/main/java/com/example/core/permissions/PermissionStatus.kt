package com.example.core.permissions

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.core.content.ContextCompat

/** Explicit permission state model per Doc 05 Section 11. */
enum class PermissionStatus(val label: String) {
  GRANTED("Allowed"),
  NOT_GRANTED("Not allowed"),
  LIMITED("Limited"),
  NOT_REQUIRED("Not required"),
  UNAVAILABLE("Unavailable"),
  UNKNOWN("Unknown"),
}

enum class PermissionKey(
  val routeKey: String,
  val title: String,
  val summary: String,
  val accessedData: String,
  val notAccessedData: String,
) {
  USAGE_ACCESS(
    routeKey = "usage_access",
    title = "Usage Access",
    summary = "Optional Android special access used to read OS-provided app usage duration.",
    accessedData = "Foreground duration and last-used timestamps provided by Android UsageStatsManager.",
    notAccessedData = "Does not reveal messages, typed text, passwords, or private screens inside apps.",
  ),
  CAMERA(
    routeKey = "camera",
    title = "Camera",
    summary = "Requested only when you open the visible Camera capture screen.",
    accessedData = "Live camera preview and photos taken when you explicitly press the shutter.",
    notAccessedData = "Never activates in the background or automatically on screen unlock.",
  ),
  NOTIFICATIONS(
    routeKey = "notifications",
    title = "Notifications",
    summary = "Used on Android 13+ to display required ongoing notices during user-started screen capture.",
    accessedData = "Permission to post WTMP V2 foreground service status notifications.",
    notAccessedData = "Does not read notifications from other apps or hide system indicators.",
  ),
  SCREEN_CAPTURE(
    routeKey = "screen_capture",
    title = "Screen capture",
    summary = "Session-based Android MediaProjection consent requested each time you start recording.",
    accessedData = "Screen frames only during an active, visible session you approve.",
    notAccessedData = "Never records secretly, never hides Android privacy indicators, and excludes secure screens.",
  ),
  ;

  companion object {
    fun fromRouteKey(key: String?): PermissionKey? = entries.firstOrNull { it.routeKey == key }
  }
}

interface PermissionChecker {
  fun check(key: PermissionKey): PermissionStatus
  fun checkAll(): Map<PermissionKey, PermissionStatus> =
    PermissionKey.entries.associateWith { check(it) }
}

class AndroidPermissionChecker(private val context: Context) : PermissionChecker {

  override fun check(key: PermissionKey): PermissionStatus = try {
    when (key) {
      PermissionKey.USAGE_ACCESS -> checkUsageAccess()
      PermissionKey.CAMERA -> checkCamera()
      PermissionKey.NOTIFICATIONS -> checkNotifications()
      PermissionKey.SCREEN_CAPTURE -> PermissionStatus.NOT_REQUIRED // Always requested per-session via Android prompt
    }
  } catch (_: SecurityException) {
    PermissionStatus.UNAVAILABLE
  } catch (_: RuntimeException) {
    PermissionStatus.UNKNOWN
  }

  private fun checkUsageAccess(): PermissionStatus {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
      ?: return PermissionStatus.UNAVAILABLE
    val mode = appOps.unsafeCheckOpNoThrow(
      AppOpsManager.OPSTR_GET_USAGE_STATS,
      Process.myUid(),
      context.packageName,
    )
    return when (mode) {
      AppOpsManager.MODE_ALLOWED -> PermissionStatus.GRANTED
      AppOpsManager.MODE_DEFAULT -> {
        val granted = ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.PACKAGE_USAGE_STATS,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED
      }
      else -> PermissionStatus.NOT_GRANTED
    }
  }

  private fun checkCamera(): PermissionStatus {
    val hasCamera = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    if (!hasCamera) return PermissionStatus.UNAVAILABLE
    val granted = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED
    return if (granted) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED
  }

  private fun checkNotifications(): PermissionStatus {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (granted) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED
    } else {
      PermissionStatus.NOT_REQUIRED
    }
  }
}

object WtmpSettingsIntents {
  fun usageAccessSettings(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }

  fun appDetailsSettings(packageName: String): Intent = Intent(
    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
    Uri.fromParts("package", packageName, null),
  ).apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }

  fun notificationSettings(packageName: String): Intent = Intent(
    Settings.ACTION_APP_NOTIFICATION_SETTINGS,
  ).apply {
    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
}
