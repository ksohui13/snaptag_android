package com.khui13.snaptag.domain.repository

import com.khui13.snaptag.domain.model.Screenshot
import kotlinx.coroutines.flow.Flow

/**
 * 스크린샷 데이터 소스 추상화.
 */
interface ScreenshotRepository {

    fun getAll(): Flow<List<Screenshot>>
    fun getByTag(tag: String): Flow<List<Screenshot>>
    fun getUntagged(): Flow<List<Screenshot>>
    suspend fun insert(screenshot: Screenshot): Long
    suspend fun update(screenshot: Screenshot)
    suspend fun deleteById(id: Long)
}
