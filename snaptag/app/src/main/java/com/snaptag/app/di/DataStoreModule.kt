package com.snaptag.app.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * DataStore Hilt 모듈.
 * Phase 2(알림 & 설정)에서 AppPreferencesDataStore 제공 예정.
 * - 자동감지 ON/OFF, 알림 시간, 즐겨찾기 태그 ID 등
 */
@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    // @Provides fun provideAppPreferencesDataStore(...) 예정
}
