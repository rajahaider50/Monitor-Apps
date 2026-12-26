package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.InstalledAppDao
import com.example.data.local.dao.MediaItemDao
import com.example.data.local.dao.PermissionStateDao
import com.example.data.local.dao.SecurityEventDao
import com.example.data.local.dao.UsageSummaryDao
import com.example.data.local.entities.InstalledAppEntity
import com.example.data.local.entities.MediaItemEntity
import com.example.data.local.entities.PermissionStateEntity
import com.example.data.local.entities.SecurityEventEntity
import com.example.data.local.entities.UsageSummaryEntity

@Database(
  entities = [
    InstalledAppEntity::class,
    UsageSummaryEntity::class,
    SecurityEventEntity::class,
    MediaItemEntity::class,
    PermissionStateEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class WtmpDatabase : RoomDatabase() {
  abstract fun installedAppDao(): InstalledAppDao
  abstract fun usageSummaryDao(): UsageSummaryDao
  abstract fun securityEventDao(): SecurityEventDao
  abstract fun mediaItemDao(): MediaItemDao
  abstract fun permissionStateDao(): PermissionStateDao

  companion object {
    const val DB_NAME = "wtmp_v2_local.db"

    @Volatile
    private var instance: WtmpDatabase? = null

    fun getInstance(context: Context): WtmpDatabase =
      instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          WtmpDatabase::class.java,
          DB_NAME,
        )
          .fallbackToDestructiveMigration(dropAllTables = false)
          .build()
          .also { instance = it }
      }

    @androidx.annotation.VisibleForTesting
    internal fun resetForTesting() {
      synchronized(this) {
        instance?.close()
        instance = null
      }
    }
  }
}
