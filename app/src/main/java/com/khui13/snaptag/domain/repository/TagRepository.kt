package com.khui13.snaptag.domain.repository

import com.khui13.snaptag.domain.model.Tag
import kotlinx.coroutines.flow.Flow

/**
 * 태그 데이터 소스 추상화.
 */
interface TagRepository {

    fun getAllTags(): Flow<List<Tag>>
    fun getFavoriteTags(): Flow<List<Tag>>
    fun searchByName(query: String): Flow<List<Tag>>
    suspend fun insert(tag: Tag): Long
    suspend fun update(tag: Tag)
    suspend fun delete(tag: Tag)
    suspend fun incrementUsageCount(tagName: String)
    suspend fun decrementUsageCount(tagName: String)
}
