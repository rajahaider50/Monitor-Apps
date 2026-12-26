package com.example

import com.example.core.common.WtmpFormatters
import com.example.core.usage.UsageAggregator
import com.example.core.usage.UsagePackageDay
import com.example.core.usage.UsageRangeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class WtmpUsageAggregatorTest {

  private fun localTimeMs(year: Int, monthZeroBased: Int, day: Int, hour: Int = 12): Long {
    return Calendar.getInstance().apply {
      set(year, monthZeroBased, day, hour, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }

  @Test
  fun buildExpectedDateKeys_matchesRangeCountAndOrder() {
    val now = localTimeMs(2026, Calendar.DECEMBER, 26)
    val todayKeys = UsageAggregator.buildExpectedDateKeys(UsageRangeOption.TODAY, now)
    val weekKeys = UsageAggregator.buildExpectedDateKeys(UsageRangeOption.WEEK, now)
    val monthKeys = UsageAggregator.buildExpectedDateKeys(UsageRangeOption.MONTH, now)

    assertEquals(1, todayKeys.size)
    assertEquals("2026-12-26", todayKeys.first())
    assertEquals(7, weekKeys.size)
    assertEquals("2026-12-20", weekKeys.first())
    assertEquals("2026-12-26", weekKeys.last())
    assertEquals(30, monthKeys.size)
    assertEquals("2026-12-26", monthKeys.last())
  }

  @Test
  fun aggregate_mergesDuplicatesFiltersZeroAndRanksDescending() {
    val now = localTimeMs(2026, Calendar.DECEMBER, 26, hour = 15)
    val todayKey = WtmpFormatters.toDateKey(now)
    val yesterdayKey = WtmpFormatters.toDateKey(localTimeMs(2026, Calendar.DECEMBER, 25))
    val oldKey = WtmpFormatters.toDateKey(localTimeMs(2026, Calendar.DECEMBER, 1))

    val raw = listOf(
      UsagePackageDay("com.alpha", todayKey, 60_000L, now - 5_000L),
      UsagePackageDay("com.alpha", todayKey, 30_000L, now - 1_000L),
      UsagePackageDay("com.beta", yesterdayKey, 180_000L, now - 86_400_000L),
      UsagePackageDay("com.zero", todayKey, 0L, now),
      UsagePackageDay("com.negative", todayKey, -10_000L, now),
      UsagePackageDay("com.old", oldKey, 999_000L, now - 25L * 86_400_000L),
    )

    val result = UsageAggregator.aggregate(UsageRangeOption.WEEK, raw, now)

    assertEquals(270_000L, result.totalDurationMs)
    assertEquals(listOf("com.beta", "com.alpha"), result.entries.map { it.packageName })
    assertEquals(180_000L, result.entries[0].foregroundDurationMs)
    assertEquals(90_000L, result.entries[1].foregroundDurationMs)
    assertEquals(now - 1_000L, result.entries[1].lastUsedAt)

    val todayBucket = result.dailyBuckets.first { it.dateKey == todayKey }
    val yesterdayBucket = result.dailyBuckets.first { it.dateKey == yesterdayKey }
    assertEquals(90_000L, todayBucket.totalMs)
    assertEquals(180_000L, yesterdayBucket.totalMs)
    assertEquals(2, result.perPackageDailyTotals.size)
  }

  @Test
  fun aggregate_emptyInputReturnsZeroTotalsWithExpectedBuckets() {
    val now = localTimeMs(2026, Calendar.DECEMBER, 26)
    val result = UsageAggregator.aggregate(UsageRangeOption.WEEK, emptyList(), now)

    assertEquals(0L, result.totalDurationMs)
    assertTrue(result.entries.isEmpty())
    assertEquals(7, result.dailyBuckets.size)
    assertTrue(result.dailyBuckets.all { it.totalMs == 0L })
  }

  @Test
  fun rangeOptionFromDays_mapsThresholdsAccurately() {
    assertEquals(UsageRangeOption.TODAY, UsageRangeOption.fromDays(1))
    assertEquals(UsageRangeOption.WEEK, UsageRangeOption.fromDays(7))
    assertEquals(UsageRangeOption.MONTH, UsageRangeOption.fromDays(30))
    assertEquals(UsageRangeOption.MONTH, UsageRangeOption.fromDays(60))
  }
}
