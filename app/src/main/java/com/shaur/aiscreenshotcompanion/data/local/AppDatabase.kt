package com.shaur.aiscreenshotcompanion.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.shaur.aiscreenshotcompanion.data.local.dao.ScreenshotDao
import com.shaur.aiscreenshotcompanion.data.local.entity.ScreenshotEntity
import com.shaur.aiscreenshotcompanion.data.local.entity.ScreenshotFtsEntity

@Database(
    entities = [
        ScreenshotEntity::class,
        ScreenshotFtsEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun screenshotDao(): ScreenshotDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `screenshot_groups` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT,
                        `parentGroupId` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `screenshot_group_memberships` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `screenshotId` INTEGER NOT NULL,
                        `groupId` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `confidence` REAL NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `screenshot_ai_analyses` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `screenshotId` INTEGER NOT NULL,
                        `providerId` TEXT NOT NULL,
                        `modelId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `conceptsJson` TEXT NOT NULL,
                        `tagsJson` TEXT NOT NULL,
                        `importantTextJson` TEXT NOT NULL,
                        `confidence` REAL NOT NULL,
                        `processingStatus` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `screenshot_embeddings` (
                        `screenshotId` INTEGER NOT NULL,
                        `embeddingBlob` BLOB NOT NULL,
                        `modelVersion` TEXT NOT NULL,
                        `generatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`screenshotId`)
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `group_centroids` (
                        `groupId` TEXT NOT NULL,
                        `centroidBlob` BLOB NOT NULL,
                        `memberCount` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`groupId`)
                    )
                """.trimIndent())
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `screenshot_ai_results`")
                db.execSQL("DROP TABLE IF EXISTS `screenshot_groups`")
                db.execSQL("DROP TABLE IF EXISTS `screenshot_group_memberships`")
                db.execSQL("DROP TABLE IF EXISTS `screenshot_ai_analyses`")
                db.execSQL("DROP TABLE IF EXISTS `screenshot_embeddings`")
                db.execSQL("DROP TABLE IF EXISTS `group_centroids`")
            }
        }

        // The screenshot and FTS schemas at v3 and v9 are the same. Keep old
        // screenshot libraries intact when upgrading installations from v3.
        val MIGRATION_3_9 = object : Migration(3, 9) {
            override fun migrate(db: SupportSQLiteDatabase) = Unit
        }

        val MIGRATION_2_9 = object : Migration(2, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS `screenshots_fts` USING FTS4(`fileName` TEXT NOT NULL, `ocrText` TEXT, content=`screenshots`)")
                db.execSQL("INSERT INTO `screenshots_fts`(`screenshots_fts`) VALUES('rebuild')")
            }
        }

        // Version 4 was not retained in source history; its screenshot row
        // shape matches v2/v3 and it already includes the v3 FTS table.
        val MIGRATION_4_9 = object : Migration(4, 9) {
            override fun migrate(db: SupportSQLiteDatabase) = Unit
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) = Unit
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `screenshots` ADD COLUMN `isFavorite` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_screenshot_companion.db"
                )
                .addMigrations(
                    MIGRATION_3_9,
                    MIGRATION_2_9,
                    MIGRATION_4_9,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10
                )
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
