package com.shaur.aiscreenshotcompanion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.shaur.aiscreenshotcompanion.data.local.entity.ScreenshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenshotDao {

    @Query("SELECT * FROM screenshots ORDER BY dateAdded DESC")
    fun getAllScreenshotsFlow(): Flow<List<ScreenshotEntity>>

    @Query("SELECT * FROM screenshots ORDER BY dateAdded DESC")
    suspend fun getAllScreenshots(): List<ScreenshotEntity>

    @Query("SELECT * FROM screenshots WHERE mediaStoreId = :id")
    suspend fun getById(id: Long): ScreenshotEntity?

    @Query("SELECT mediaStoreId FROM screenshots")
    suspend fun getAllIds(): List<Long>

    @Query("""
        SELECT screenshots.* FROM screenshots
        JOIN screenshots_fts ON screenshots.rowid = screenshots_fts.docid
        WHERE screenshots_fts MATCH :ftsQuery
        ORDER BY dateAdded DESC
    """)
    fun searchScreenshotsFlow(ftsQuery: String): Flow<List<ScreenshotEntity>>

    @Query("SELECT * FROM screenshots WHERE ocrStatus = 'PENDING' OR ocrStatus = 'PROCESSING' ORDER BY dateAdded DESC LIMIT :limit")
    suspend fun getPendingOcrScreenshots(limit: Int): List<ScreenshotEntity>

    @Query("UPDATE screenshots SET ocrStatus = 'PENDING' WHERE ocrStatus = 'PROCESSING'")
    suspend fun resetStuckOcrToPending(): Int

    @Query("UPDATE screenshots SET ocrText = :text, ocrStatus = :status, ocrProcessedAt = :processedAt, ocrError = :error WHERE mediaStoreId = :id")
    suspend fun updateOcrResult(id: Long, text: String?, status: String, processedAt: Long?, error: String?): Int

    @Query("UPDATE screenshots SET isFavorite = :favorite WHERE mediaStoreId = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean): Int

    @Query("UPDATE screenshots SET isFavorite = :favorite WHERE mediaStoreId IN (:ids)")
    suspend fun setFavorites(ids: List<Long>, favorite: Boolean): Int

    @Query("UPDATE screenshots SET ocrText = NULL, ocrStatus = 'PENDING', ocrProcessedAt = NULL, ocrError = NULL WHERE mediaStoreId = :id")
    suspend fun resetOcrForRetry(id: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: ScreenshotEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(entities: List<ScreenshotEntity>): List<Long>

    @Update
    suspend fun update(entity: ScreenshotEntity): Int

    @Upsert
    suspend fun upsert(entity: ScreenshotEntity)

    @Upsert
    suspend fun upsertAll(entities: List<ScreenshotEntity>)

    @Query("DELETE FROM screenshots WHERE mediaStoreId = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM screenshots WHERE mediaStoreId IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>): Int

    @Query("SELECT COUNT(*) FROM screenshots")
    suspend fun getCount(): Int
}
