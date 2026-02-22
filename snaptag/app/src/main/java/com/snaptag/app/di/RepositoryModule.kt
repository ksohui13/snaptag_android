package com.snaptag.app.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Repository 바인딩 Hilt 모듈.
 * Phase 1 step 4에서 아래 형태로 @Binds 추가 예정.
 *
 * @Binds abstract fun bindScreenshotRepository(impl: ScreenshotRepositoryImpl): ScreenshotRepository
 * @Binds abstract fun bindTagRepository(impl: TagRepositoryImpl): TagRepository
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    // Repository 구현체 추가 후 abstract class로 전환하고 @Binds 메서드 추가 예정
}
