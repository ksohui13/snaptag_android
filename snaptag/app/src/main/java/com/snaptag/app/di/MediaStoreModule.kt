package com.snaptag.app.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * MediaStore DataSource Hilt 모듈.
 * Phase 2에서 MediaStoreDataSource 제공 예정.
 * - 갤러리 썸네일 로드, 갤러리 사진 삭제
 */
@Module
@InstallIn(SingletonComponent::class)
object MediaStoreModule {
    // @Provides fun provideMediaStoreDataSource(...) 예정
}
