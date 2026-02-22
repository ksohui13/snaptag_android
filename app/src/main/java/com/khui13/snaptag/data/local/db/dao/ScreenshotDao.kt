package com.khui13.snaptag.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.khui13.snaptag.data.local.db.entity.ScreenshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenshotDao {

    @Query("SELECT * FROM screenshot ORDER BY capturedAt DESC")
    fun getAll(): Flow<List<ScreenshotEntity>>

    @Query("SELECT * FROM screenshot WHERE tags LIKE '%\"' || :tag || '\"%' ORDER BY capturedAt DESC")
    fun getByTag(tag: String): Flow<List<ScreenshotEntity>>

    @Query("SELECT * FROM screenshot WHERE tags = '[]' OR tags IS NULL OR tags = '' ORDER BY capturedAt DESC")
    fun getUntagged(): Flow<List<ScreenshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ScreenshotEntity): Long

    @Update
    suspend fun update(entity: ScreenshotEntity)

    @Delete
    suspend fun delete(entity: ScreenshotEntity)

    @Query("DELETE FROM screenshot WHERE id = :id")
    suspend fun deleteById(id: Long)
}
