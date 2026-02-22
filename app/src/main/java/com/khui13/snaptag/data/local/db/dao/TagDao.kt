package com.khui13.snaptag.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.khui13.snaptag.data.local.db.entity.TagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Query("SELECT * FROM tag ORDER BY usageCount DESC, createdAt ASC")
    fun getAllTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tag WHERE isFavorite = 1 ORDER BY usageCount DESC LIMIT 3")
    fun getFavoriteTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tag WHERE name LIKE '%' || :query || '%' COLLATE NOCASE ORDER BY usageCount DESC")
    fun searchByName(query: String): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TagEntity): Long

    @Update
    suspend fun update(entity: TagEntity)

    @Delete
    suspend fun delete(entity: TagEntity)

    @Query("UPDATE tag SET usageCount = usageCount + 1 WHERE name = :tagName")
    suspend fun incrementUsageCount(tagName: String)

    @Query("UPDATE tag SET usageCount = GREATEST(0, usageCount - 1) WHERE name = :tagName")
    suspend fun decrementUsageCount(tagName: String)
}
