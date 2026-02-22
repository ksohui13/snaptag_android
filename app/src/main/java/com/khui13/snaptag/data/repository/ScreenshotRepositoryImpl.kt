package com.khui13.snaptag.data.repository

import com.khui13.snaptag.data.local.db.dao.ScreenshotDao
import com.khui13.snaptag.data.mapper.toDomain
import com.khui13.snaptag.data.mapper.toEntity
import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.repository.ScreenshotRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScreenshotRepositoryImpl @Inject constructor(
    private val screenshotDao: ScreenshotDao
) : ScreenshotRepository {

    override fun getAll(): Flow<List<Screenshot>> =
        screenshotDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getByTag(tag: String): Flow<List<Screenshot>> =
        screenshotDao.getByTag(tag).map { list -> list.map { it.toDomain() } }

    override fun getUntagged(): Flow<List<Screenshot>> =
        screenshotDao.getUntagged().map { list -> list.map { it.toDomain() } }

    override suspend fun insert(screenshot: Screenshot): Long =
        screenshotDao.insert(screenshot.toEntity())

    override suspend fun update(screenshot: Screenshot) {
        screenshotDao.update(screenshot.toEntity())
    }

    override suspend fun deleteById(id: Long) {
        screenshotDao.deleteById(id)
    }
}
