package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entities.InstalledAppEntity
import com.example.data.local.entities.MediaItemEntity
import com.example.data.local.entities.PermissionStateEntity
import com.example.data.local.entities.SecurityEventEntity
import com.example.data.local.entities.UsageSummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InstalledAppDao {
  @Query("SELECT * FROM installed_apps ORDER BY label COLLATE NOCASE ASC")
  fun observeAll(): Flow<List<InstalledAppEntity>>

  @Query("SELECT COUNT(*) FROM installed_apps")
  fun observeCount(): Flow<Int>

  @Query("SELECT * FROM installed_apps WHERE packageName = :packageName LIMIT 1")
  fun observeByPackage(packageName: String): Flow<InstalledAppEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(apps: List<InstalledAppEntity>)

  @Query("DELETE FROM installed_apps WHERE packageName NOT IN (:keepPackages)")
  suspend fun deleteNotIn(keepPackages: List<String>)

  @Query("DELETE FROM installed_apps")
  suspend fun clearAll()
}

@Dao
interface UsageSummaryDao {
  @Query("SELECT * FROM usage_summaries WHERE dateKey = :dateKey ORDER BY foregroundDurationMs DESC")
  fun observeByDate(dateKey: String): Flow<List<UsageSummaryEntity>>

  @Query("SELECT * FROM usage_summaries WHERE dateKey >= :fromDateKey ORDER BY foregroundDurationMs DESC")
  fun observeSince(fromDateKey: String): Flow<List<UsageSummaryEntity>>

  @Query("SELECT * FROM usage_summaries WHERE packageName = :packageName ORDER BY dateKey DESC")
  fun observeByPackage(packageName: String): Flow<List<UsageSummaryEntity>>

  @Query("SELECT COALESCE(SUM(foregroundDurationMs), 0) FROM usage_summaries WHERE dateKey = :dateKey")
  fun observeTotalDurationForDate(dateKey: String): Flow<Long>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(entries: List<UsageSummaryEntity>)

  @Query("DELETE FROM usage_summaries")
  suspend fun clearAll()
}

@Dao
interface SecurityEventDao {
  @Query("SELECT * FROM security_events ORDER BY timestamp DESC")
  fun observeAll(): Flow<List<SecurityEventEntity>>

  @Query("SELECT * FROM security_events ORDER BY timestamp DESC LIMIT :limit")
  fun observeRecent(limit: Int): Flow<List<SecurityEventEntity>>

  @Query("SELECT * FROM security_events WHERE id = :eventId LIMIT 1")
  fun observeById(eventId: Long): Flow<SecurityEventEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(event: SecurityEventEntity): Long

  @Query("DELETE FROM security_events WHERE id = :eventId")
  suspend fun deleteById(eventId: Long)

  @Query("DELETE FROM security_events")
  suspend fun clearAll()
}

@Dao
interface MediaItemDao {
  @Query("SELECT * FROM media_items ORDER BY createdAt DESC")
  fun observeAll(): Flow<List<MediaItemEntity>>

  @Query("SELECT * FROM media_items WHERE mediaType = :mediaType ORDER BY createdAt DESC")
  fun observeByType(mediaType: String): Flow<List<MediaItemEntity>>

  @Query("SELECT * FROM media_items WHERE id = :mediaId LIMIT 1")
  fun observeById(mediaId: String): Flow<MediaItemEntity?>

  @Query("SELECT * FROM media_items WHERE id = :mediaId LIMIT 1")
  suspend fun getById(mediaId: String): MediaItemEntity?

  @Query("SELECT COUNT(*) FROM media_items")
  fun observeCount(): Flow<Int>

  @Query("SELECT COALESCE(SUM(sizeBytes), 0) FROM media_items WHERE mediaType = :mediaType")
  fun observeTotalBytesByType(mediaType: String): Flow<Long>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: MediaItemEntity)

  @Query("UPDATE media_items SET title = :title WHERE id = :mediaId")
  suspend fun updateTitle(mediaId: String, title: String)

  @Query("DELETE FROM media_items WHERE id = :mediaId")
  suspend fun deleteById(mediaId: String)

  @Query("DELETE FROM media_items")
  suspend fun clearAll()
}

@Dao
interface PermissionStateDao {
  @Query("SELECT * FROM permission_states")
  fun observeAll(): Flow<List<PermissionStateEntity>>

  @Query("SELECT * FROM permission_states WHERE permissionKey = :key LIMIT 1")
  suspend fun getByKey(key: String): PermissionStateEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(state: PermissionStateEntity)

  @Query("DELETE FROM permission_states")
  suspend fun clearAll()
}
