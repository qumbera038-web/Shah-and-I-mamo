package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [MemoryEntity::class, WorkspaceMetadataEntity::class],
    version = 2,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun workspaceMetadataDao(): WorkspaceMetadataDao

    companion object {
        @Volatile
        private var instance: StudioDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workspace_metadata` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `shortTag` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `cardLabel` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `safetyNote` TEXT NOT NULL,
                        `kind` TEXT NOT NULL,
                        `quickPromptsCount` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `accessCount` INTEGER NOT NULL,
                        `lastOpenedAtMillis` INTEGER,
                        `lastSummarySnippet` TEXT NOT NULL,
                        `lastSyncedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): StudioDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "aliraza_studio_v200.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
