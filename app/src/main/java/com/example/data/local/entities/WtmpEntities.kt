package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "installed_apps")
data class InstalledAppEntity(
  @PrimaryKey val packageName: String,
  val label: String,
  val versionName: String,
  val versionCode: Long,
  val isSystemApp: Boolean,
  val firstSeenAt: Long,
  val lastScannedAt: Long,
  val visibilityState: String,
)

@Entity(
  tableName = "usage_summaries",
  primaryKeys = ["packageName", "dateKey"],
  indices = [Index(value = ["dateKey"])],
)
data class UsageSummaryEntity(
  val packageName: String,
  val dateKey: String,
  val foregroundDurationMs: Long,
  val lastUsedAt: Long,
  val sourceState: String,
  val refreshedAt: Long,
)

@Entity(
  tableName = "security_events",
  indices = [Index(value = ["timestamp"])],
)
data class SecurityEventEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val eventType: String,
  val title: String,
  val description: String,
  val source: String,
  val reliabilityLabel: String,
  val timestamp: Long,
)

@Entity(
  tableName = "media_items",
  indices = [Index(value = ["mediaType"]), Index(value = ["createdAt"])],
)
data class MediaItemEntity(
  @PrimaryKey val id: String,
  val mediaType: String, // "PHOTO" or "SCREEN_RECORDING"
  val relativePath: String,
  val title: String,
  val createdAt: Long,
  val durationMs: Long,
  val sizeBytes: Long,
  val resolution: String,
  val storageCategory: String, // "PRIVATE_APP_STORAGE"
)

@Entity(tableName = "permission_states")
data class PermissionStateEntity(
  @PrimaryKey val permissionKey: String,
  val status: String,
  val lastCheckedAt: Long,
)

object MediaTypes {
  const val PHOTO = "PHOTO"
  const val SCREEN_RECORDING = "SCREEN_RECORDING"
}

object EventReliability {
  const val VERIFIED_LOCAL = "Verified local event"
  const val OS_REPORTED = "Reported by Android"
  const val BEST_EFFORT = "Best-effort"
}
