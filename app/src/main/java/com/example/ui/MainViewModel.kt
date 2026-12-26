package com.example.ui

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.apps.AppDetailMetadata
import com.example.core.apps.InstalledAppsSource
import com.example.core.capture.CameraDraftStore
import com.example.core.capture.PendingPhotoCapture
import com.example.core.capture.ScreenCaptureSessionManager
import com.example.core.capture.ScreenCaptureSpecs
import com.example.core.capture.ScreenCaptureState
import com.example.core.common.WtmpFormatters
import com.example.core.di.AppContainer
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import com.example.core.security.LocalStoragePaths
import com.example.core.usage.UsageQueryResult
import com.example.core.usage.UsageRangeOption
import com.example.core.usage.UsageReadOutcome
import com.example.core.usage.UsageStatsSource
import com.example.data.local.WtmpPreferences
import com.example.data.local.entities.EventReliability
import com.example.data.local.entities.InstalledAppEntity
import com.example.data.local.entities.MediaItemEntity
import com.example.data.local.entities.SecurityEventEntity
import com.example.data.local.entities.UsageSummaryEntity
import com.example.data.repository.AppRepository
import com.example.data.repository.MediaRepository
import com.example.data.repository.PermissionRepository
import com.example.data.repository.SecurityEventRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.StorageBreakdown
import com.example.data.repository.UsageRepository
import com.example.ui.components.AppIconCache
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WtmpAppUiState(
  val isInitialized: Boolean = false,
  val preferences: WtmpPreferences = WtmpPreferences(),
  val installedApps: List<InstalledAppEntity> = emptyList(),
  val visibleAppsCount: Int = 0,
  val isScanningApps: Boolean = false,
  val appsScanError: String? = null,
  val lastAppsScanMs: Long = 0L,
  val todayUsageMs: Long = 0L,
  val selectedUsageRange: UsageRangeOption = UsageRangeOption.TODAY,
  val usageReport: UsageQueryResult? = null,
  val isRefreshingUsage: Boolean = false,
  val usageError: String? = null,
  val mediaCount: Int = 0,
  val storageBreakdown: StorageBreakdown = StorageBreakdown(),
  val permissions: Map<PermissionKey, PermissionStatus> = emptyMap(),
  val lastPermissionCheckMs: Long = 0L,
  val recentEvents: List<SecurityEventEntity> = emptyList(),
  val allEvents: List<SecurityEventEntity> = emptyList(),
  val allMedia: List<MediaItemEntity> = emptyList(),
  val screenCaptureState: ScreenCaptureState = ScreenCaptureState.Idle,
  val statusMessage: String? = null,
) {
  val usageByPackage: Map<String, Long>
    get() = usageReport?.entries?.associate { it.packageName to it.foregroundDurationMs }.orEmpty()

  val appsByPackage: Map<String, InstalledAppEntity>
    get() = installedApps.associateBy { it.packageName }
}

class MainViewModel(
  private val settingsRepository: SettingsRepository,
  private val appRepository: AppRepository,
  private val usageRepository: UsageRepository,
  private val securityEventRepository: SecurityEventRepository,
  private val mediaRepository: MediaRepository,
  private val permissionRepository: PermissionRepository,
  private val installedAppsSource: InstalledAppsSource,
  private val usageStatsSource: UsageStatsSource,
  private val cameraDraftStore: CameraDraftStore,
  private val screenCaptureSessionManager: ScreenCaptureSessionManager,
  private val storagePaths: LocalStoragePaths,
  val hasCameraHardware: Boolean,
) : ViewModel() {

  private val permissionsFlow = MutableStateFlow<Map<PermissionKey, PermissionStatus>>(emptyMap())
  private val lastCheckFlow = MutableStateFlow(0L)
  private val initializedFlow = MutableStateFlow(false)
  private val statusMessageFlow = MutableStateFlow<String?>(null)

  private val appsScanStateFlow = MutableStateFlow(AppsScanState())
  private val usageStateFlow = MutableStateFlow(UsageUiState())
  private val activeRangeFlow = MutableStateFlow(UsageRangeOption.TODAY)

  private val todayDateKey: String = WtmpFormatters.toDateKey(System.currentTimeMillis())

  private val coreCountsFlow = combine(
    settingsRepository.preferences,
    appRepository.allApps,
    usageRepository.observeTotalDurationForDate(todayDateKey),
    mediaRepository.storageBreakdown,
    initializedFlow,
  ) { prefs, apps, todayUsage, storage, initialized ->
    CoreSnapshot(prefs, apps, todayUsage, storage, initialized)
  }

  private val listsFlow = combine(
    securityEventRepository.observeRecent(5),
    securityEventRepository.allEvents,
    mediaRepository.allMedia,
  ) { recent, allEvents, allMedia ->
    ListsSnapshot(recent, allEvents, allMedia)
  }

  private val liveModulesFlow = combine(
    appsScanStateFlow,
    usageStateFlow,
    activeRangeFlow,
    screenCaptureSessionManager.state,
  ) { scan, usage, range, captureState ->
    LiveModulesSnapshot(scan, usage, range, captureState)
  }

  val uiState: StateFlow<WtmpAppUiState> = combine(
    coreCountsFlow,
    listsFlow,
    permissionsFlow,
    lastCheckFlow,
    liveModulesFlow,
    statusMessageFlow,
  ) { values ->
    val core = values[0] as CoreSnapshot
    val lists = values[1] as ListsSnapshot
    @Suppress("UNCHECKED_CAST")
    val perms = values[2] as Map<PermissionKey, PermissionStatus>
    val lastCheck = values[3] as Long
    val modules = values[4] as LiveModulesSnapshot
    val message = values[5] as String?

    val lastScanFromDb = core.apps.maxOfOrNull { it.lastScannedAt } ?: 0L

    WtmpAppUiState(
      isInitialized = core.initialized,
      preferences = core.preferences,
      installedApps = core.apps,
      visibleAppsCount = core.apps.size,
      isScanningApps = modules.scan.isScanning,
      appsScanError = modules.scan.error,
      lastAppsScanMs = maxOf(modules.scan.lastScanMs, lastScanFromDb),
      todayUsageMs = core.todayUsageMs,
      selectedUsageRange = modules.activeRange,
      usageReport = modules.usage.report,
      isRefreshingUsage = modules.usage.isRefreshing,
      usageError = modules.usage.error,
      mediaCount = core.storage.totalItems,
      storageBreakdown = core.storage,
      permissions = perms,
      lastPermissionCheckMs = lastCheck,
      recentEvents = lists.recentEvents,
      allEvents = lists.allEvents,
      allMedia = lists.allMedia,
      screenCaptureState = modules.captureState,
      statusMessage = message,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = WtmpAppUiState(),
  )

  init {
    viewModelScope.launch {
      val prefs = settingsRepository.preferences.first()
      activeRangeFlow.value = UsageRangeOption.fromDays(prefs.defaultUsageRangeDays)
      val perms = refreshPermissionsInternal()
      initializedFlow.value = true
      if (perms[PermissionKey.USAGE_ACCESS] == PermissionStatus.GRANTED) {
        refreshUsageInternal(activeRangeFlow.value)
      }
    }
  }

  fun refreshPermissions() {
    viewModelScope.launch {
      val updated = refreshPermissionsInternal()
      if (updated[PermissionKey.USAGE_ACCESS] == PermissionStatus.GRANTED) {
        refreshUsageInternal(activeRangeFlow.value)
      } else {
        usageStateFlow.value = UsageUiState()
      }
    }
  }

  private suspend fun refreshPermissionsInternal(): Map<PermissionKey, PermissionStatus> {
    val updated = permissionRepository.refreshAll()
    permissionsFlow.value = updated
    lastCheckFlow.value = System.currentTimeMillis()
    return updated
  }

  fun refreshInstalledApps() {
    if (appsScanStateFlow.value.isScanning) return
    viewModelScope.launch {
      appsScanStateFlow.value = appsScanStateFlow.value.copy(isScanning = true, error = null)
      try {
        val now = System.currentTimeMillis()
        val scanned = withContext(Dispatchers.IO) {
          installedAppsSource.scanLaunchableApps(now)
        }
        appRepository.replaceSnapshot(scanned)
        appsScanStateFlow.value = AppsScanState(
          isScanning = false,
          error = null,
          lastScanMs = now,
        )
      } catch (e: RuntimeException) {
        appsScanStateFlow.value = appsScanStateFlow.value.copy(
          isScanning = false,
          error = e.message ?: "Failed to query launcher-visible apps from Android.",
        )
      }
    }
  }

  fun ensureAppsScannedIfEmpty() {
    viewModelScope.launch {
      val currentCount = appRepository.appCount.first()
      if (currentCount == 0 && !appsScanStateFlow.value.isScanning) {
        refreshInstalledApps()
      }
    }
  }

  fun selectUsageRange(range: UsageRangeOption) {
    activeRangeFlow.value = range
    viewModelScope.launch {
      refreshUsageInternal(range)
    }
  }

  fun setDefaultUsageRange(range: UsageRangeOption) {
    activeRangeFlow.value = range
    viewModelScope.launch {
      settingsRepository.setDefaultUsageRangeDays(range.days)
      refreshUsageInternal(range)
    }
  }

  fun refreshUsage() {
    viewModelScope.launch {
      refreshUsageInternal(activeRangeFlow.value)
    }
  }

  private suspend fun refreshUsageInternal(range: UsageRangeOption) {
    usageStateFlow.value = usageStateFlow.value.copy(isRefreshing = true, error = null)
    val outcome = withContext(Dispatchers.IO) {
      usageStatsSource.queryUsage(range)
    }
    when (outcome) {
      is UsageReadOutcome.Success -> {
        val result = outcome.result
        val entities = result.perPackageDailyTotals.map { day ->
          UsageSummaryEntity(
            packageName = day.packageName,
            dateKey = day.dateKey,
            foregroundDurationMs = day.foregroundDurationMs,
            lastUsedAt = day.lastUsedAt,
            sourceState = result.sourceLabel,
            refreshedAt = result.queriedAtMs,
          )
        }
        if (entities.isNotEmpty()) {
          usageRepository.saveSummaries(entities)
        }
        usageStateFlow.value = UsageUiState(
          report = result,
          isRefreshing = false,
          error = null,
        )
      }
      UsageReadOutcome.PermissionRequired -> {
        usageStateFlow.value = UsageUiState(
          report = null,
          isRefreshing = false,
          error = null,
        )
      }
      is UsageReadOutcome.Error -> {
        usageStateFlow.value = UsageUiState(
          report = usageStateFlow.value.report,
          isRefreshing = false,
          error = outcome.message,
        )
      }
    }
  }

  fun observeUsageHistory(packageName: String): Flow<List<UsageSummaryEntity>> =
    usageRepository.observePackageHistory(packageName)

  fun loadAppMetadata(packageName: String): AppDetailMetadata? =
    installedAppsSource.loadAppMetadata(packageName)

  fun loadAppIcon(packageName: String): Drawable? =
    installedAppsSource.loadAppIcon(packageName)

  fun getLaunchIntent(packageName: String): Intent? =
    installedAppsSource.getLaunchIntent(packageName)

  // Phase 7: Camera draft management
  fun createPhotoDraftTarget() = cameraDraftStore.createDraftFile()

  fun registerPhotoDraft(captureId: String, file: java.io.File, lensLabel: String): PendingPhotoCapture? =
    cameraDraftStore.registerCapturedDraft(captureId, file, lensLabel)

  fun getPhotoDraft(captureId: String): PendingPhotoCapture? =
    cameraDraftStore.getDraft(captureId)

  fun savePhotoDraft(draft: PendingPhotoCapture, onSaved: () -> Unit) {
    viewModelScope.launch {
      val item = withContext(Dispatchers.IO) {
        val title = "Photo ${WtmpFormatters.formatDateTime(draft.createdAtMs)}"
        cameraDraftStore.commitDraft(draft.captureId, title)
      }
      if (item != null) {
        mediaRepository.saveMedia(item)
        securityEventRepository.logEvent(
          eventType = "PHOTO_CAPTURED",
          title = "Photo saved locally",
          description = "Saved ${item.resolution} (${WtmpFormatters.formatBytes(item.sizeBytes)}) from ${draft.lensLabel.lowercase()} camera.",
          reliabilityLabel = EventReliability.VERIFIED_LOCAL,
          timestamp = draft.createdAtMs,
        )
        statusMessageFlow.value = "Photo saved to Media."
        onSaved()
      } else {
        statusMessageFlow.value = "Could not save photo to private storage."
      }
    }
  }

  fun discardPhotoDraft(captureId: String) {
    viewModelScope.launch(Dispatchers.IO) {
      cameraDraftStore.discardDraft(captureId)
    }
  }

  // Phase 8: Screen capture helpers
  fun availableStorageBytes(): Long =
    ScreenCaptureSpecs.availableBytesAt(storagePaths.recordingsDir)

  fun resetScreenCaptureState() {
    screenCaptureSessionManager.resetToIdle()
  }

  fun showMessage(message: String) {
    statusMessageFlow.value = message
  }

  fun completeOnboarding(skipped: Boolean = false) {
    viewModelScope.launch {
      settingsRepository.setOnboardingCompleted(true)
      securityEventRepository.logEvent(
        eventType = "ONBOARDING_COMPLETED",
        title = if (skipped) "Setup deferred" else "Onboarding completed",
        description = "WTMP V2 opened with local-only storage. No optional permissions were forced.",
        reliabilityLabel = EventReliability.VERIFIED_LOCAL,
      )
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch {
      settingsRepository.setThemeMode(mode)
    }
  }

  fun clearSecurityEvents() {
    viewModelScope.launch {
      securityEventRepository.clearAll()
      statusMessageFlow.value = "Event history cleared."
    }
  }

  fun deleteSecurityEvent(eventId: Long) {
    viewModelScope.launch {
      securityEventRepository.deleteEvent(eventId)
      statusMessageFlow.value = "Event deleted."
    }
  }

  fun deleteAllLocalData(resetPreferences: Boolean) {
    viewModelScope.launch {
      val ok = settingsRepository.deleteAllLocalData(resetPreferences = resetPreferences)
      AppIconCache.clear()
      appsScanStateFlow.value = AppsScanState()
      usageStateFlow.value = UsageUiState()
      refreshPermissionsInternal()
      statusMessageFlow.value = if (ok) {
        "All WTMP V2 local data deleted."
      } else {
        "Records cleared, but some files could not be removed."
      }
    }
  }

  fun consumeStatusMessage() {
    statusMessageFlow.value = null
  }

  private data class AppsScanState(
    val isScanning: Boolean = false,
    val error: String? = null,
    val lastScanMs: Long = 0L,
  )

  private data class UsageUiState(
    val report: UsageQueryResult? = null,
    val isRefreshing: Boolean = false,
    val error: String? = null,
  )

  private data class LiveModulesSnapshot(
    val scan: AppsScanState,
    val usage: UsageUiState,
    val activeRange: UsageRangeOption,
    val captureState: ScreenCaptureState,
  )

  private data class CoreSnapshot(
    val preferences: WtmpPreferences,
    val apps: List<InstalledAppEntity>,
    val todayUsageMs: Long,
    val storage: StorageBreakdown,
    val initialized: Boolean,
  )

  private data class ListsSnapshot(
    val recentEvents: List<SecurityEventEntity>,
    val allEvents: List<SecurityEventEntity>,
    val allMedia: List<MediaItemEntity>,
  )

  companion object {
    fun factory(container: AppContainer): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return MainViewModel(
            settingsRepository = container.settingsRepository,
            appRepository = container.appRepository,
            usageRepository = container.usageRepository,
            securityEventRepository = container.securityEventRepository,
            mediaRepository = container.mediaRepository,
            permissionRepository = container.permissionRepository,
            installedAppsSource = container.installedAppsSource,
            usageStatsSource = container.usageStatsSource,
            cameraDraftStore = container.cameraDraftStore,
            screenCaptureSessionManager = container.screenCaptureSessionManager,
            storagePaths = container.storagePaths,
            hasCameraHardware = container.hasCameraHardware,
          ) as T
        }
      }
  }
}
