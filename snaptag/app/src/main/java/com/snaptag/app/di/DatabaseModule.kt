package com.snaptag.app.di

import android.content.Context
import androidx.room.Room
import com.snaptag.app.data.local.db.SnapTagDatabase
import com.snaptag.app.data.local.db.dao.ScreenshotDao
import com.snaptag.app.data.local.db.dao.TagDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Room DB Hilt 모듈.
 * DB 싱글턴 및 DAO 제공.
 *
 * Migration: 배포 전 정식 Migration 전략으로 .fallbackToDestructiveMigrationFrom() 교체.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): SnapTagDatabase =
        Room.databaseBuilder(
            context,
            SnapTagDatabase::class.java,
            "snaptag.db"
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideScreenshotDao(db: SnapTagDatabase): ScreenshotDao =
        db.screenshotDao()

    @Provides
    fun provideTagDao(db: SnapTagDatabase): TagDao =
        db.tagDao()
}
