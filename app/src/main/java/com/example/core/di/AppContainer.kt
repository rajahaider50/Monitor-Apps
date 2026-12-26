package com.example.core.di

import android.content.Context
import android.content.pm.PackageManager
import com.example.core.apps.AndroidInstalledAppsSource
import com.example.core.apps.InstalledAppsSource
import com.example.core.capture.CameraDraftStore
import com.example.core.capture.ScreenCaptureSessionManager
import com.example.core.permissions.AndroidPermissionChecker
import com.example.core.permissions.PermissionChecker
import com.example.core.security.KeystoreCrypto
import com.example.core.security.LocalStoragePaths
import com.example.core.usage.AndroidUsageStatsSource
import com.example.core.usage.UsageStatsSource
import com.example.data.local.WtmpDatabase
import com.example.data.local.WtmpPreferencesDataStore
import com.example.data.repository.AppRepository
import com.example.data.repository.MediaRepository
import com.example.data.repository.PermissionRepository
import com.example.data.repository.SecurityEventRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.UsageRepository

/** Manual dependency container for WTMP V2 (local-only, zero network clients). */
class AppContainer(context: Context) {
  private val appContext = context.applicationContext

  val database: WtmpDatabase by lazy { WtmpDatabase.getInstance(appContext) }
  val preferencesDataStore: WtmpPreferencesDataStore by lazy { WtmpPreferencesDataStore(appContext) }
  val storagePaths: LocalStoragePaths by lazy { LocalStoragePaths(appContext) }
  val keystoreCrypto: KeystoreCrypto by lazy { KeystoreCrypto() }
  val cameraDraftStore: CameraDraftStore by lazy { CameraDraftStore(storagePaths) }
  val screenCaptureSessionManager: ScreenCaptureSessionManager by lazy {
    ScreenCaptureSessionManager()
  }
  val hasCameraHardware: Boolean by lazy {
    appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
  }
  val permissionChecker: PermissionChecker by lazy { AndroidPermissionChecker(appContext) }
  val installedAppsSource: InstalledAppsSource by lazy { AndroidInstalledAppsSource(appContext) }
  val usageStatsSource: UsageStatsSource by lazy {
    AndroidUsageStatsSource(appContext, permissionChecker)
  }

  val appRepository: AppRepository by lazy { AppRepository(database.installedAppDao()) }
  val usageRepository: UsageRepository by lazy { UsageRepository(database.usageSummaryDao()) }
  val securityEventRepository: SecurityEventRepository by lazy {
    SecurityEventRepository(database.securityEventDao())
  }
  val mediaRepository: MediaRepository by lazy {
    MediaRepository(database.mediaItemDao(), storagePaths)
  }
  val permissionRepository: PermissionRepository by lazy {
    PermissionRepository(
      checker = permissionChecker,
      dao = database.permissionStateDao(),
      eventRepository = securityEventRepository,
    )
  }
  val settingsRepository: SettingsRepository by lazy {
    SettingsRepository(
      preferencesSource = preferencesDataStore,
      appRepository = appRepository,
      usageRepository = usageRepository,
      eventRepository = securityEventRepository,
      mediaRepository = mediaRepository,
      permissionRepository = permissionRepository,
      storagePaths = storagePaths,
    )
  }
}
