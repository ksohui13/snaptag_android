package com.snaptag.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.snaptag.app.data.local.db.converter.TagListConverter
import com.snaptag.app.data.local.db.dao.ScreenshotDao
import com.snaptag.app.data.local.db.dao.TagDao
import com.snaptag.app.data.local.db.entity.ScreenshotEntity
import com.snaptag.app.data.local.db.entity.TagEntity

/**
 * SnapTag Room Database.
 * Hilt SingletonComponent로 제공 (DatabaseModule).
 *
 * Migration: 배포 전 정식 Migration 전략으로 교체.
 * 현재는 fallbackToDestructiveMigration() 사용 (개발용).
 */
@Database(
    entities = [
        ScreenshotEntity::class,
        TagEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(TagListConverter::class)
abstract class SnapTagDatabase : RoomDatabase() {

    abstract fun screenshotDao(): ScreenshotDao
    abstract fun tagDao(): TagDao
}
