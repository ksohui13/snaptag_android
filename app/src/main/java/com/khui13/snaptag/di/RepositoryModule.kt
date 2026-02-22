package com.khui13.snaptag.di

import com.khui13.snaptag.data.repository.ScreenshotRepositoryImpl
import com.khui13.snaptag.data.repository.TagRepositoryImpl
import com.khui13.snaptag.domain.repository.ScreenshotRepository
import com.khui13.snaptag.domain.repository.TagRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindScreenshotRepository(
        impl: ScreenshotRepositoryImpl
    ): ScreenshotRepository

    @Binds
    @Singleton
    abstract fun bindTagRepository(
        impl: TagRepositoryImpl
    ): TagRepository
}
