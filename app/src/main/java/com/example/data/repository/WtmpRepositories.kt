package com.example.data.repository

import com.example.core.permissions.PermissionChecker
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import com.example.core.security.LocalStoragePaths
import com.example.data.local.PreferencesSource
import com.example.data.local.WtmpPreferences
import com.example.data.local.dao.InstalledAppDao
import com.example.data.local.dao.MediaItemDao
import com.example.data.local.dao.PermissionStateDao
import com.example.data.local.dao.SecurityEventDao
import com.example.data.local.dao.UsageSummaryDao
import com.example.data.local.entities.EventReliability
import com.example.data.local.entities.InstalledAppEntity
import com.example.data.local.entities.MediaItemEntity
import com.example.data.local.entities.MediaTypes
import com.example.data.local.entities.PermissionStateEntity
import com.example.data.local.entities.SecurityEventEntity
import com.example.data.local.entities.UsageSummaryEntity
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class AppRepository(private val dao: InstalledAppDao) {
  val allApps: Flow<List<InstalledAppEntity>> = dao.observeAll()
  val appCount: Flow<Int> = dao.observeCount()

  fun observeApp(packageName: String): Flow<InstalledAppEntity?> = dao.observeByPackage(packageName)

  suspend fun replaceSnapshot(apps: List<InstalledAppEntity>) = withContext(Dispatchers.IO) {
    if (apps.isEmpty()) {
      dao.clearAll()
    } else {
      val existingFirstSeen = dao.observeAll().first().associate { it.packageName to it.firstSeenAt }
      val merged = apps.map { app ->
        val earlier = existingFirstSeen[app.packageName]
        if (earlier != null && earlier > 0L && earlier < app.firstSeenAt) {
          app.copy(firstSeenAt = earlier)
        } else {
          app
        }
      }
      dao.upsertAll(merged)
      dao.deleteNotIn(merged.map { it.packageName })
    }
  }

  suspend fun clearAll() = dao.clearAll()
}

class UsageRepository(private val dao: UsageSummaryDao) {
  fun observeByDate(dateKey: String): Flow<List<UsageSummaryEntity>> = dao.observeByDate(dateKey)
  fun observeSince(fromDateKey: String): Flow<List<UsageSummaryEntity>> = dao.observeSince(fromDateKey)
  fun observePackageHistory(packageName: String): Flow<List<UsageSummaryEntity>> =
    dao.observeByPackage(packageName)

  fun observeTotalDurationForDate(dateKey: String): Flow<Long> =
    dao.observeTotalDurationForDate(dateKey)

  suspend fun saveSummaries(entries: List<UsageSummaryEntity>) = dao.upsertAll(entries)
  suspend fun clearAll() = dao.clearAll()
}

class SecurityEventRepository(private val dao: SecurityEventDao) {
  val allEvents: Flow<List<SecurityEventEntity>> = dao.observeAll()
  fun observeRecent(limit: Int = 5): Flow<List<SecurityEventEntity>> = dao.observeRecent(limit)
  fun observeEvent(id: Long): Flow<SecurityEventEntity?> = dao.observeById(id)

  suspend fun logEvent(
    eventType: String,
    title: String,
    description: String,
    source: String = "WTMP V2",
    reliabilityLabel: String = EventReliability.VERIFIED_LOCAL,
    timestamp: Long = System.currentTimeMillis(),
  ): Long = dao.insert(
    SecurityEventEntity(
      eventType = eventType,
      title = title,
      description = description,
      source = source,
      reliabilityLabel = reliabilityLabel,
      timestamp = timestamp,
    ),
  )

  suspend fun deleteEvent(id: Long) = dao.deleteById(id)
  suspend fun clearAll() = dao.clearAll()
}

data class StorageBreakdown(
  val photosBytes: Long = 0L,
  val recordingsBytes: Long = 0L,
  val totalItems: Int = 0,
) {
  val totalBytes: Long get() = photosBytes + recordingsBytes
}

sealed interface DeleteMediaResult {
  data object Deleted : DeleteMediaResult
  data object NotFound : DeleteMediaResult
  data class Failed(val reason: String) : DeleteMediaResult
}

class MediaRepository(
  private val dao: MediaItemDao,
  private val storagePaths: LocalStoragePaths? = null,
) {
  val allMedia: Flow<List<MediaItemEntity>> = dao.observeAll()
  val photos: Flow<List<MediaItemEntity>> = dao.observeByType(MediaTypes.PHOTO)
  val recordings: Flow<List<MediaItemEntity>> = dao.observeByType(MediaTypes.SCREEN_RECORDING)
  val mediaCount: Flow<Int> = dao.observeCount()

  val storageBreakdown: Flow<StorageBreakdown> = combine(
    dao.observeTotalBytesByType(MediaTypes.PHOTO),
    dao.observeTotalBytesByType(MediaTypes.SCREEN_RECORDING),
    dao.observeCount(),
  ) { photoBytes, recBytes, count ->
    StorageBreakdown(
      photosBytes = photoBytes,
      recordingsBytes = recBytes,
      totalItems = count,
    )
  }

  fun observeMedia(id: String): Flow<MediaItemEntity?> = dao.observeById(id)

  suspend fun saveMedia(item: MediaItemEntity) = dao.upsert(item)

  suspend fun renameMedia(id: String, newTitle: String) {
    val trimmed = newTitle.trim().take(80)
    if (trimmed.isNotEmpty()) dao.updateTitle(id, trimmed)
  }

  suspend fun deleteMedia(id: String): DeleteMediaResult = withContext(Dispatchers.IO) {
    val item = dao.getById(id) ?: return@withContext DeleteMediaResult.NotFound
    if (storagePaths != null) {
      val file = storagePaths.resolveSafeFile(item.relativePath)
      if (file != null && file.exists() && !file.delete()) {
        return@withContext DeleteMediaResult.Failed("Could not delete file from device storage.")
      }
    }
    dao.deleteById(id)
    DeleteMediaResult.Deleted
  }

  suspend fun clearAllRecords() = dao.clearAll()
}

class PermissionRepository(
  private val checker: PermissionChecker,
  private val dao: PermissionStateDao,
  private val eventRepository: SecurityEventRepository,
) {
  val persistedStates: Flow<List<PermissionStateEntity>> = dao.observeAll()

  suspend fun refreshAll(): Map<PermissionKey, PermissionStatus> = withContext(Dispatchers.IO) {
    val now = System.currentTimeMillis()
    val current = checker.checkAll()
    current.forEach { (key, status) ->
      val previous = dao.getByKey(key.routeKey)
      if (previous != null && previous.status != status.name && key != PermissionKey.SCREEN_CAPTURE) {
        eventRepository.logEvent(
          eventType = "PERMISSION_CHANGED",
          title = "${key.title} ${status.label.lowercase()}",
          description = "Status changed from ${previous.status.lowercase()} to ${status.label.lowercase()}.",
          source = "Android Permission Check",
          reliabilityLabel = EventReliability.OS_REPORTED,
          timestamp = now,
        )
      }
      dao.upsert(
        PermissionStateEntity(
          permissionKey = key.routeKey,
          status = status.name,
          lastCheckedAt = now,
        ),
      )
    }
    current
  }

  suspend fun clearAll() = dao.clearAll()
}

class SettingsRepository(
  private val preferencesSource: PreferencesSource,
  private val appRepository: AppRepository,
  private val usageRepository: UsageRepository,
  private val eventRepository: SecurityEventRepository,
  private val mediaRepository: MediaRepository,
  private val permissionRepository: PermissionRepository,
  private val storagePaths: LocalStoragePaths? = null,
) {
  val preferences: Flow<WtmpPreferences> = preferencesSource.preferencesFlow

  suspend fun setThemeMode(mode: ThemeMode) = preferencesSource.setThemeMode(mode)
  suspend fun setOnboardingCompleted(completed: Boolean) =
    preferencesSource.setOnboardingCompleted(completed)
  suspend fun setAppLockEnabled(enabled: Boolean) = preferencesSource.setAppLockEnabled(enabled)
  suspend fun setDefaultUsageRangeDays(days: Int) = preferencesSource.setDefaultUsageRangeDays(days)
  suspend fun setMediaRetentionDays(days: Int) = preferencesSource.setMediaRetentionDays(days)
  suspend fun setMediaSortOrder(order: String) = preferencesSource.setMediaSortOrder(order)

  /**
   * Delete all WTMP V2 local media files, Room tables, and optionally reset preferences.
   * Returns true only when file deletion succeeded.
   */
  suspend fun deleteAllLocalData(resetPreferences: Boolean): Boolean = withContext(Dispatchers.IO) {
    val filesDeleted = storagePaths?.clearAllMediaAndExports() ?: true
    if (filesDeleted) {
      mediaRepository.clearAllRecords()
    }
    appRepository.clearAll()
    usageRepository.clearAll()
    eventRepository.clearAll()
    permissionRepository.clearAll()
    if (resetPreferences) {
      preferencesSource.clearAll()
    }
    filesDeleted
  }
}
