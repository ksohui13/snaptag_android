package com.snaptag.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.snaptag.app.data.local.db.entity.ScreenshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenshotDao {

    @Query("SELECT * FROM screenshot ORDER BY capturedAt DESC")
    fun getAll(): Flow<List<ScreenshotEntity>>

    /**
     * 특정 태그 이름이 포함된 스크린샷 목록.
     * tags JSON 배열에 해당 태그가 요소로 포함된 행 조회 (부분 일치 방지).
     */
    @Query("""
        SELECT * FROM screenshot 
        WHERE tags LIKE '%"' || :tag || '"%' 
        ORDER BY capturedAt DESC
    """)
    fun getByTag(tag: String): Flow<List<ScreenshotEntity>>

    /**
     * 미분류 스크린샷 (tags가 빈 배열 또는 null).
     */
    @Query("SELECT * FROM screenshot WHERE tags = '[]' OR tags IS NULL ORDER BY capturedAt DESC")
    fun getUntagged(): Flow<List<ScreenshotEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ScreenshotEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(entities: List<ScreenshotEntity>)

    @Update
    suspend fun update(entity: ScreenshotEntity)

    @Delete
    suspend fun delete(entity: ScreenshotEntity)

    @Query("DELETE FROM screenshot WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM screenshot WHERE id = :id")
    suspend fun getById(id: Long): ScreenshotEntity?

    @Query("SELECT * FROM screenshot WHERE mediaStoreUri = :uri LIMIT 1")
    suspend fun getByUri(uri: String): ScreenshotEntity?
}
