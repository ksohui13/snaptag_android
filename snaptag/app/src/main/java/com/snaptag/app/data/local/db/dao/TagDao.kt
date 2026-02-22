package com.snaptag.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.snaptag.app.data.local.db.entity.TagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Query("SELECT * FROM tag ORDER BY usageCount DESC, name ASC")
    fun getAllTags(): Flow<List<TagEntity>>

    /**
     * 즐겨찾기 태그 (알림용, 최대 3개).
     */
    @Query("SELECT * FROM tag WHERE isFavorite = 1 ORDER BY usageCount DESC LIMIT 3")
    fun getFavoriteTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tag WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun getByName(name: String): TagEntity?

    @Query("SELECT * FROM tag WHERE id = :id")
    suspend fun getById(id: Long): TagEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: TagEntity): Long

    @Update
    suspend fun update(entity: TagEntity)

    @Delete
    suspend fun delete(entity: TagEntity)

    @Query("DELETE FROM tag WHERE id = :id")
    suspend fun deleteById(id: Long)

    /**
     * 태그 사용 횟수 1 증가. 스크린샷 저장 시 호출.
     */
    @Query("UPDATE tag SET usageCount = usageCount + 1 WHERE name = :tagName")
    suspend fun incrementUsageCount(tagName: String)

    /**
     * 태그 사용 횟수 1 감소. 스크린샷 삭제/태그 제거 시 호출.
     */
    @Query("UPDATE tag SET usageCount = MAX(0, usageCount - 1) WHERE name = :tagName")
    suspend fun decrementUsageCount(tagName: String)
}
