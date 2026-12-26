package com.example.core.usage

import android.app.usage.UsageStatsManager
import android.content.Context
import com.example.core.common.WtmpFormatters
import com.example.core.permissions.PermissionChecker
import com.example.core.permissions.PermissionKey
import com.example.core.permissions.PermissionStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class UsageRangeOption(val days: Int, val label: String) {
  TODAY(1, "Today"),
  WEEK(7, "7 days"),
  MONTH(30, "30 days"),
  ;

  companion object {
    fun fromDays(days: Int): UsageRangeOption = when {
      days >= 30 -> MONTH
      days >= 7 -> WEEK
      else -> TODAY
    }
  }
}

data class UsageEntryRaw(
  val packageName: String,
  val foregroundDurationMs: Long,
  val lastUsedAt: Long,
)

data class UsageDailyBucket(
  val dateKey: String,
  val label: String,
  val totalMs: Long,
)

data class UsageQueryResult(
  val range: UsageRangeOption,
  val entries: List<UsageEntryRaw>,
  val dailyBuckets: List<UsageDailyBucket>,
  val perPackageDailyTotals: List<UsagePackageDay>,
  val totalDurationMs: Long,
  val queriedAtMs: Long,
  val sourceLabel: String = "Android UsageStatsManager",
)

data class UsagePackageDay(
  val packageName: String,
  val dateKey: String,
  val foregroundDurationMs: Long,
  val lastUsedAt: Long,
)

sealed interface UsageReadOutcome {
  data class Success(val result: UsageQueryResult) : UsageReadOutcome
  data object PermissionRequired : UsageReadOutcome
  data class Error(val message: String) : UsageReadOutcome
}

interface UsageStatsSource {
  fun queryUsage(range: UsageRangeOption, nowMs: Long = System.currentTimeMillis()): UsageReadOutcome
}

/**
 * Pure aggregation helper so Android API records and unit tests share exact calculation logic.
 */
object UsageAggregator {

  fun startOfDayMs(timestampMs: Long): Long {
    return Calendar.getInstance().apply {
      timeInMillis = timestampMs
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }

  fun windowStartMs(range: UsageRangeOption, nowMs: Long): Long {
    return Calendar.getInstance().apply {
      timeInMillis = startOfDayMs(nowMs)
      add(Calendar.DAY_OF_YEAR, -(range.days - 1))
    }.timeInMillis
  }

  fun buildExpectedDateKeys(range: UsageRangeOption, nowMs: Long): List<String> {
    val keys = mutableListOf<String>()
    val cal = Calendar.getInstance().apply {
      timeInMillis = startOfDayMs(nowMs)
      add(Calendar.DAY_OF_YEAR, -(range.days - 1))
    }
    repeat(range.days) {
      keys.add(WtmpFormatters.toDateKey(cal.timeInMillis))
      cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return keys
  }

  fun bucketLabel(dateKey: String, range: UsageRangeOption): String {
    return try {
      val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) ?: return dateKey
      when (range) {
        UsageRangeOption.TODAY -> "Today"
        UsageRangeOption.WEEK -> SimpleDateFormat("EEE", Locale.getDefault()).format(parsed)
        UsageRangeOption.MONTH -> SimpleDateFormat("d", Locale.getDefault()).format(parsed)
      }
    } catch (_: Exception) {
      dateKey
    }
  }

  fun aggregate(
    range: UsageRangeOption,
    rawPackageDays: List<UsagePackageDay>,
    queriedAtMs: Long,
  ): UsageQueryResult {
    val expectedKeys = buildExpectedDateKeys(range, queriedAtMs)
    val allowedKeys = expectedKeys.toSet()

    val filteredDays = rawPackageDays.filter { day ->
      day.foregroundDurationMs > 0L && day.dateKey in allowedKeys
    }

    val perPackageMap = mutableMapOf<String, MutableEntry>()
    val dailyTotals = expectedKeys.associateWith { 0L }.toMutableMap()

    val mergedPackageDay = mutableMapOf<Pair<String, String>, MutableEntry>()

    for (item in filteredDays) {
      val entry = perPackageMap.getOrPut(item.packageName) { MutableEntry(item.packageName) }
      entry.totalMs += item.foregroundDurationMs
      if (item.lastUsedAt > entry.lastUsedAt) entry.lastUsedAt = item.lastUsedAt

      val dayKey = item.packageName to item.dateKey
      val dayEntry = mergedPackageDay.getOrPut(dayKey) { MutableEntry(item.packageName) }
      dayEntry.totalMs += item.foregroundDurationMs
      if (item.lastUsedAt > dayEntry.lastUsedAt) dayEntry.lastUsedAt = item.lastUsedAt

      dailyTotals[item.dateKey] = (dailyTotals[item.dateKey] ?: 0L) + item.foregroundDurationMs
    }

    val entries = perPackageMap.values
      .map { UsageEntryRaw(it.packageName, it.totalMs, it.lastUsedAt) }
      .sortedByDescending { it.foregroundDurationMs }

    val dailyBuckets = expectedKeys.map { key ->
      UsageDailyBucket(
        dateKey = key,
        label = bucketLabel(key, range),
        totalMs = dailyTotals[key] ?: 0L,
      )
    }

    val mergedList = mergedPackageDay.entries.map { (pair, entry) ->
      UsagePackageDay(
        packageName = pair.first,
        dateKey = pair.second,
        foregroundDurationMs = entry.totalMs,
        lastUsedAt = entry.lastUsedAt,
      )
    }

    return UsageQueryResult(
      range = range,
      entries = entries,
      dailyBuckets = dailyBuckets,
      perPackageDailyTotals = mergedList,
      totalDurationMs = entries.sumOf { it.foregroundDurationMs },
      queriedAtMs = queriedAtMs,
    )
  }

  private class MutableEntry(
    val packageName: String,
    var totalMs: Long = 0L,
    var lastUsedAt: Long = 0L,
  )
}

/** Real Android UsageStatsManager reader gated strictly by PermissionChecker. */
class AndroidUsageStatsSource(
  private val context: Context,
  private val permissionChecker: PermissionChecker,
) : UsageStatsSource {

  override fun queryUsage(range: UsageRangeOption, nowMs: Long): UsageReadOutcome {
    if (permissionChecker.check(PermissionKey.USAGE_ACCESS) != PermissionStatus.GRANTED) {
      return UsageReadOutcome.PermissionRequired
    }

    val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
      ?: return UsageReadOutcome.Error("Android UsageStats service is unavailable on this device.")

    return try {
      val startMs = UsageAggregator.windowStartMs(range, nowMs)
      val stats = manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, nowMs)
        .orEmpty()
      val clampedEnd = nowMs
      val rawDays = stats.mapNotNull { stat ->
        val duration = stat.totalTimeInForeground
        if (duration <= 0L || stat.packageName.isNullOrBlank()) return@mapNotNull null
        val anchorTime = when {
          stat.firstTimeStamp in startMs..clampedEnd -> stat.firstTimeStamp
          stat.lastTimeUsed in startMs..clampedEnd -> stat.lastTimeUsed
          else -> return@mapNotNull null
        }
        val dateKey = WtmpFormatters.toDateKey(anchorTime)
        UsagePackageDay(
          packageName = stat.packageName,
          dateKey = dateKey,
          foregroundDurationMs = duration,
          lastUsedAt = stat.lastTimeUsed.coerceAtLeast(0L),
        )
      }
      UsageReadOutcome.Success(
        UsageAggregator.aggregate(
          range = range,
          rawPackageDays = rawDays,
          queriedAtMs = nowMs,
        ),
      )
    } catch (_: SecurityException) {
      UsageReadOutcome.PermissionRequired
    } catch (e: RuntimeException) {
      UsageReadOutcome.Error(e.message ?: "Could not read usage statistics from Android.")
    }
  }
}
