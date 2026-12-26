package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.permissions.PermissionChecker
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import com.example.core.security.LocalStoragePaths
import com.example.data.local.PreferencesSource
import com.example.data.local.WtmpDatabase
import com.example.data.local.WtmpPreferences
import com.example.data.local.entities.InstalledAppEntity
import com.example.data.local.entities.MediaItemEntity
import com.example.data.local.entities.MediaTypes
import com.example.data.local.entities.UsageSummaryEntity
import com.example.data.repository.AppRepository
import com.example.data.repository.DeleteMediaResult
import com.example.data.repository.MediaRepository
import com.example.data.repository.PermissionRepository
import com.example.data.repository.SecurityEventRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.UsageRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WtmpDataLayerTest {

  private lateinit var context: Context
  private lateinit var database: WtmpDatabase
  private lateinit var storagePaths: LocalStoragePaths
  private lateinit var fakePrefs: FakePreferencesSource
  private lateinit var fakeChecker: FakePermissionChecker

  private lateinit var appRepo: AppRepository
  private lateinit var usageRepo: UsageRepository
  private lateinit var eventRepo: SecurityEventRepository
  private lateinit var mediaRepo: MediaRepository
  private lateinit var permissionRepo: PermissionRepository
  private lateinit var settingsRepo: SettingsRepository

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    database = Room.inMemoryDatabaseBuilder(context, WtmpDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    storagePaths = LocalStoragePaths(context)
    storagePaths.clearAllMediaAndExports()
    fakePrefs = FakePreferencesSource()
    fakeChecker = FakePermissionChecker()

    appRepo = AppRepository(database.installedAppDao())
    usageRepo = UsageRepository(database.usageSummaryDao())
    eventRepo = SecurityEventRepository(database.securityEventDao())
    mediaRepo = MediaRepository(database.mediaItemDao(), storagePaths)
    permissionRepo = PermissionRepository(fakeChecker, database.permissionStateDao(), eventRepo)
    settingsRepo = SettingsRepository(
      preferencesSource = fakePrefs,
      appRepository = appRepo,
      usageRepository = usageRepo,
      eventRepository = eventRepo,
      mediaRepository = mediaRepo,
      permissionRepository = permissionRepo,
      storagePaths = storagePaths,
    )
  }

  @After
  fun tearDown() {
    storagePaths.clearAllMediaAndExports()
    database.close()
  }

  @Test
  fun localStoragePaths_blocksPathTraversal() {
    assertNull(storagePaths.resolveSafeFile("../../etc/passwd"))
    assertNull(storagePaths.resolveSafeFile(""))
    val photo = storagePaths.createPhotoFile("unit_test_photo")
    val rel = storagePaths.relativePathOf(photo)
    assertNotNull(rel)
    assertEquals(photo.canonicalPath, storagePaths.resolveSafeFile(rel!!)?.canonicalPath)
  }

  @Test
  fun appRepository_replaceSnapshotUpdatesAndPrunesRemovedApps() = runTest {
    val first = listOf(
      InstalledAppEntity("com.one", "Alpha", "1.0", 1L, false, 100L, 100L, "VISIBLE"),
      InstalledAppEntity("com.two", "Beta", "1.0", 1L, true, 100L, 100L, "VISIBLE"),
    )
    appRepo.replaceSnapshot(first)
    assertEquals(2, appRepo.appCount.first())

    val second = listOf(
      InstalledAppEntity("com.one", "Alpha Updated", "2.0", 2L, false, 100L, 200L, "VISIBLE"),
    )
    appRepo.replaceSnapshot(second)
    val stored = appRepo.allApps.first()
    assertEquals(1, stored.size)
    assertEquals("Alpha Updated", stored.first().label)
  }

  @Test
  fun usageRepository_sumsDurationByDateKey() = runTest {
    usageRepo.saveSummaries(
      listOf(
        UsageSummaryEntity("com.one", "2026-12-26", 120_000L, 1000L, "OS", 2000L),
        UsageSummaryEntity("com.two", "2026-12-26", 60_000L, 1500L, "OS", 2000L),
        UsageSummaryEntity("com.one", "2026-12-25", 900_000L, 500L, "OS", 2000L),
      ),
    )
    assertEquals(180_000L, usageRepo.observeTotalDurationForDate("2026-12-26").first())
    assertEquals(900_000L, usageRepo.observeTotalDurationForDate("2026-12-25").first())
    assertEquals(0L, usageRepo.observeTotalDurationForDate("2026-12-20").first())
  }

  @Test
  fun mediaRepository_savesComputesBreakdownAndDeletesRealFile() = runTest {
    val file = storagePaths.createPhotoFile("sample_capture")
    file.writeBytes(ByteArray(2048) { 1 })
    val relPath = storagePaths.relativePathOf(file)!!

    mediaRepo.saveMedia(
      MediaItemEntity(
        id = "media-1",
        mediaType = MediaTypes.PHOTO,
        relativePath = relPath,
        title = "Sample photo",
        createdAt = 5000L,
        durationMs = 0L,
        sizeBytes = file.length(),
        resolution = "100x100",
        storageCategory = "PRIVATE_APP_STORAGE",
      ),
    )

    val breakdown = mediaRepo.storageBreakdown.first()
    assertEquals(1, breakdown.totalItems)
    assertEquals(2048L, breakdown.photosBytes)
    assertEquals(0L, breakdown.recordingsBytes)

    mediaRepo.renameMedia("media-1", "Renamed photo")
    assertEquals("Renamed photo", mediaRepo.observeMedia("media-1").first()?.title)

    val result = mediaRepo.deleteMedia("media-1")
    assertEquals(DeleteMediaResult.Deleted, result)
    assertFalse(file.exists())
    assertEquals(0, mediaRepo.mediaCount.first())
  }

  @Test
  fun permissionRepository_logsOnlyWhenStatusChanges() = runTest {
    permissionRepo.refreshAll()
    assertEquals(0, eventRepo.allEvents.first().size)

    fakeChecker.states[PermissionKey.USAGE_ACCESS] = PermissionStatus.GRANTED
    permissionRepo.refreshAll()
    val events = eventRepo.allEvents.first()
    assertEquals(1, events.size)
    assertTrue(events.first().title.contains("Usage Access"))
  }

  @Test
  fun settingsRepository_deleteAllClearsDataAndOptionallyKeepsPrefs() = runTest {
    fakePrefs.setThemeMode(ThemeMode.LIGHT)
    fakePrefs.setOnboardingCompleted(true)
    val file = storagePaths.createRecordingFile("clip_to_delete")
    file.writeBytes(ByteArray(512))
    mediaRepo.saveMedia(
      MediaItemEntity(
        id = "rec-1",
        mediaType = MediaTypes.SCREEN_RECORDING,
        relativePath = storagePaths.relativePathOf(file)!!,
        title = "Recording",
        createdAt = 1000L,
        durationMs = 5000L,
        sizeBytes = 512L,
        resolution = "720x1280",
        storageCategory = "PRIVATE_APP_STORAGE",
      ),
    )
    eventRepo.logEvent("TEST", "Test event", "desc")
    appRepo.replaceSnapshot(
      listOf(InstalledAppEntity("com.test", "Test", "1.0", 1L, false, 1L, 1L, "VISIBLE")),
    )

    val deleted = settingsRepo.deleteAllLocalData(resetPreferences = false)
    assertTrue(deleted)
    assertFalse(file.exists())
    assertEquals(0, mediaRepo.mediaCount.first())
    assertEquals(0, appRepo.appCount.first())
    assertEquals(0, eventRepo.allEvents.first().size)
    assertEquals(ThemeMode.LIGHT, fakePrefs.preferencesFlow.first().themeMode)

    settingsRepo.deleteAllLocalData(resetPreferences = true)
    assertEquals(ThemeMode.DARK, fakePrefs.preferencesFlow.first().themeMode)
    assertFalse(fakePrefs.preferencesFlow.first().onboardingCompleted)
  }

  private class FakePreferencesSource : PreferencesSource {
    private val state = MutableStateFlow(WtmpPreferences())
    override val preferencesFlow: Flow<WtmpPreferences> = state

    override suspend fun setThemeMode(mode: ThemeMode) = state.update { it.copy(themeMode = mode) }
    override suspend fun setOnboardingCompleted(completed: Boolean) =
      state.update { it.copy(onboardingCompleted = completed) }
    override suspend fun setAppLockEnabled(enabled: Boolean) =
      state.update { it.copy(appLockEnabled = enabled) }
    override suspend fun setDefaultUsageRangeDays(days: Int) =
      state.update { it.copy(defaultUsageRangeDays = days) }
    override suspend fun setMediaRetentionDays(days: Int) =
      state.update { it.copy(mediaRetentionDays = days) }
    override suspend fun setMediaSortOrder(order: String) =
      state.update { it.copy(mediaSortOrder = order) }
    override suspend fun clearAll() {
      state.value = WtmpPreferences()
    }
  }

  private class FakePermissionChecker : PermissionChecker {
    val states = mutableMapOf(
      PermissionKey.USAGE_ACCESS to PermissionStatus.NOT_GRANTED,
      PermissionKey.CAMERA to PermissionStatus.NOT_GRANTED,
      PermissionKey.NOTIFICATIONS to PermissionStatus.NOT_GRANTED,
      PermissionKey.SCREEN_CAPTURE to PermissionStatus.NOT_REQUIRED,
    )

    override fun check(key: PermissionKey): PermissionStatus =
      states[key] ?: PermissionStatus.UNKNOWN
  }
}
