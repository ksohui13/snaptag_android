package com.khui13.snaptag.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.khui13.snaptag.data.local.db.converter.TagListConverter
import com.khui13.snaptag.data.local.db.dao.ScreenshotDao
import com.khui13.snaptag.data.local.db.dao.TagDao
import com.khui13.snaptag.data.local.db.entity.ScreenshotEntity
import com.khui13.snaptag.data.local.db.entity.TagEntity

/**
 * Room DB 싱글턴.
 * 배포 전 정식 Migration으로 fallbackToDestructiveMigration 교체 권장.
 */
@Database(
    entities = [ScreenshotEntity::class, TagEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(TagListConverter::class)
abstract class SnapTagDatabase : RoomDatabase() {

    abstract fun screenshotDao(): ScreenshotDao
    abstract fun tagDao(): TagDao
}
