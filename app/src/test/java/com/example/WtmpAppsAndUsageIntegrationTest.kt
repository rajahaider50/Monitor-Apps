package com.example

import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.apps.AndroidInstalledAppsSource
import com.example.core.apps.AppVisibilityStates
import com.example.core.permissions.AndroidPermissionChecker
import com.example.core.usage.AndroidUsageStatsSource
import com.example.core.usage.UsageRangeOption
import com.example.core.usage.UsageReadOutcome
import com.example.data.local.WtmpDatabase
import com.example.data.local.entities.InstalledAppEntity
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowUsageStatsManager
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WtmpAppsAndUsageIntegrationTest {

  private lateinit var context: Context
  private lateinit var db: WtmpDatabase

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, WtmpDatabase::class.java)
      .allowMainThreadQueries()
      .build()
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun androidInstalledAppsSource_scansLauncherVisibleAppsAndLoadsMetadata() {
    val source = AndroidInstalledAppsSource(context)
    val scanned = source.scanLaunchableApps(nowMs = 10_000L)

    assertTrue("Expected at least WTMP V2 or launcher apps in scan", scanned.isNotEmpty())
    assertTrue(scanned.all { it.visibilityState == AppVisibilityStates.LAUNCHER_VISIBLE })
    val first = scanned.first()
    val meta = source.loadAppMetadata(first.packageName)
    assertNotNull(meta)
    assertEquals(first.packageName, meta!!.packageName)
  }

  @Test
  fun appRepository_preservesEarlierFirstSeenAtAcrossRescans() = runTest {
    val repo = AppRepository(db.installedAppDao())
    val initial = listOf(
      InstalledAppEntity("com.example.one", "One", "1.0", 1L, false, 1_000L, 1_000L, AppVisibilityStates.LAUNCHER_VISIBLE),
      InstalledAppEntity("com.example.two", "Two", "1.0", 1L, true, 1_000L, 1_000L, AppVisibilityStates.LAUNCHER_VISIBLE),
    )
    repo.replaceSnapshot(initial)

    val rescanned = listOf(
      InstalledAppEntity("com.example.one", "One Updated", "2.0", 2L, false, 5_000L, 5_000L, AppVisibilityStates.LAUNCHER_VISIBLE),
    )
    repo.replaceSnapshot(rescanned)

    val stored = repo.allApps.first()
    assertEquals(1, stored.size)
    assertEquals("One Updated", stored.first().label)
    assertEquals(1_000L, stored.first().firstSeenAt)
    assertEquals(5_000L, stored.first().lastScannedAt)
  }

  @Test
  fun androidUsageStatsSource_deniesWhenUsageAccessOffAndReadsWhenAllowed() {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val usageManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val checker = AndroidPermissionChecker(context)
    val source = AndroidUsageStatsSource(context, checker)

    // 1. Denied state must return PermissionRequired
    shadowOf(appOps).setMode(
      AppOpsManager.OPSTR_GET_USAGE_STATS,
      Process.myUid(),
      context.packageName,
      AppOpsManager.MODE_IGNORED,
    )
    val deniedOutcome = source.queryUsage(UsageRangeOption.TODAY)
    assertTrue(deniedOutcome is UsageReadOutcome.PermissionRequired)

    // 2. Allowed state reads OS-reported stats from UsageStatsManager
    shadowOf(appOps).setMode(
      AppOpsManager.OPSTR_GET_USAGE_STATS,
      Process.myUid(),
      context.packageName,
      AppOpsManager.MODE_ALLOWED,
    )
    val now = System.currentTimeMillis()
    val sample = ShadowUsageStatsManager.UsageStatsBuilder.newBuilder()
      .setPackageName("com.sample.reader")
      .setFirstTimeStamp(now - TimeUnit.MINUTES.toMillis(5))
      .setLastTimeStamp(now)
      .setLastTimeUsed(now - TimeUnit.SECONDS.toMillis(5))
      .setTotalTimeInForeground(120_000L)
      .build()
    shadowOf(usageManager).addUsageStats(UsageStatsManager.INTERVAL_DAILY, sample)

    val allowedOutcome = source.queryUsage(UsageRangeOption.TODAY, nowMs = now)
    assertTrue(allowedOutcome is UsageReadOutcome.Success)
    val result = (allowedOutcome as UsageReadOutcome.Success).result
    assertEquals(120_000L, result.totalDurationMs)
    assertEquals("com.sample.reader", result.entries.single().packageName)
  }
}
