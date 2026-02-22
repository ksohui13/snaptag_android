package com.khui13.snaptag.di

import android.content.Context
import androidx.room.Room
import com.khui13.snaptag.data.local.db.SnapTagDatabase
import com.khui13.snaptag.data.local.db.dao.ScreenshotDao
import com.khui13.snaptag.data.local.db.dao.TagDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): SnapTagDatabase =
        Room.databaseBuilder(context, SnapTagDatabase::class.java, "snaptag.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideScreenshotDao(db: SnapTagDatabase): ScreenshotDao =
        db.screenshotDao()

    @Provides
    fun provideTagDao(db: SnapTagDatabase): TagDao =
        db.tagDao()
}
