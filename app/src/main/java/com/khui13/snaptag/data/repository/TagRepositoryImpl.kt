package com.khui13.snaptag.data.repository

import com.khui13.snaptag.data.local.db.dao.TagDao
import com.khui13.snaptag.data.mapper.toDomain
import com.khui13.snaptag.data.mapper.toEntity
import com.khui13.snaptag.domain.model.Tag
import com.khui13.snaptag.domain.repository.TagRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TagRepositoryImpl @Inject constructor(
    private val tagDao: TagDao
) : TagRepository {

    override fun getAllTags(): Flow<List<Tag>> =
        tagDao.getAllTags().map { list -> list.map { it.toDomain() } }

    override fun getFavoriteTags(): Flow<List<Tag>> =
        tagDao.getFavoriteTags().map { list -> list.map { it.toDomain() } }

    override fun searchByName(query: String): Flow<List<Tag>> =
        tagDao.searchByName(query).map { list -> list.map { it.toDomain() } }

    override suspend fun insert(tag: Tag): Long =
        tagDao.insert(tag.toEntity())

    override suspend fun update(tag: Tag) {
        tagDao.update(tag.toEntity())
    }

    override suspend fun delete(tag: Tag) {
        tagDao.delete(tag.toEntity())
    }

    override suspend fun incrementUsageCount(tagName: String) {
        tagDao.incrementUsageCount(tagName)
    }

    override suspend fun decrementUsageCount(tagName: String) {
        tagDao.decrementUsageCount(tagName)
    }
}
