# Step 1 — DB 설계 (Room Entity / DAO / Database)

> **바이브코딩 순서**: 이 파일을 가장 먼저 구현합니다.  
> 모든 비즈니스 로직의 기반이 되는 데이터 계층을 먼저 확정해야  
> 이후 Repository → ViewModel → UI 작업 시 흔들림이 없습니다.

---

## 프롬프트 (AI에게 그대로 붙여넣기)

```
아래 기획을 바탕으로 Android 14 + Kotlin + Room DB 코드를 작성해줘.

[앱 개요]
스크린샷에 태그를 붙여 관리하는 앱 "SnapTag".
원본 사진은 갤러리(MediaStore)에 그대로 두고,
Room DB에는 URI + 태그 정보만 저장한다.

[요구사항]
1. Entity 2개: Screenshot, Tag
2. 태그는 Screenshot에 최대 3개 연결 (Many-to-Many 또는 TypeConverter 중 최적 방식 선택)
3. DAO는 Flow 기반 쿼리 포함
4. TypeConverter는 별도 클래스로 분리
5. Database 클래스는 싱글턴 (Hilt로 제공)
6. Migration 전략을 고려한 버전 관리 주석 포함

[스키마]
Screenshot: id(Long PK), mediaStoreUri(String), filePath(String),
            capturedAt(Long), createdAt(Long), tags(List<String> 최대 3개)

Tag: id(Long PK), name(String Unique), color(String HEX),
     usageCount(Int), isFavorite(Boolean), createdAt(Long)

[기술 스택]
- Kotlin Coroutines + Flow
- Room 2.6+
- Hilt DI
- Clean Architecture (data 레이어 패키지 구조 포함)

패키지 구조도 함께 제안해줘.
```

---

## 예상 파일 구조

```
data/
└── local/
    ├── db/
    │   ├── SnapTagDatabase.kt        # RoomDatabase, 싱글턴
    │   ├── converter/
    │   │   └── TagListConverter.kt   # List<String> ↔ JSON TypeConverter
    │   ├── entity/
    │   │   ├── ScreenshotEntity.kt
    │   │   └── TagEntity.kt
    │   └── dao/
    │       ├── ScreenshotDao.kt
    │       └── TagDao.kt
    └── di/
        └── DatabaseModule.kt         # Hilt @Module
```

---

## 핵심 구현 포인트

### ScreenshotEntity
- `tags` 컬럼은 `TypeConverter`로 `List<String>` ↔ JSON 변환
- `capturedAt` vs `createdAt` 구분 필수 (감지 시각 vs DB 등록 시각)
- `mediaStoreUri`에 `UNIQUE` 제약 권장 (중복 감지 방지)

### TagEntity
- `name`은 `UNIQUE` + `COLLATE NOCASE` (대소문자 무시)
- `usageCount`는 `ScreenshotDao`에서 스크린샷 저장/삭제 시 트리거 대신 직접 UPDATE

### DAO 설계 기준

| DAO | 주요 쿼리 |
|-----|-----------|
| `ScreenshotDao` | `getAll(): Flow<List<ScreenshotEntity>>` |
| | `getByTag(tag: String): Flow<List<ScreenshotEntity>>` |
| | `getUntagged(): Flow<List<ScreenshotEntity>>` |
| | `insert / update / delete` |
| `TagDao` | `getAllTags(): Flow<List<TagEntity>>` |
| | `getFavoriteTags(): Flow<List<TagEntity>>` (최대 3개) |
| | `incrementUsageCount(tagName: String)` |
| | `insert / update / delete` |

### DatabaseModule (Hilt)
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SnapTagDatabase =
        Room.databaseBuilder(context, SnapTagDatabase::class.java, "snaptag.db")
            .fallbackToDestructiveMigrationFrom() // 개발 중, 배포 전 정식 Migration으로 교체
            .build()

    @Provides fun provideScreenshotDao(db: SnapTagDatabase) = db.screenshotDao()
    @Provides fun provideTagDao(db: SnapTagDatabase) = db.tagDao()
}
```

---

## 완료 체크리스트

- [ ] `ScreenshotEntity` 작성 및 컴파일 확인
- [ ] `TagEntity` 작성 및 컴파일 확인
- [ ] `TagListConverter` 단위 테스트 (직렬화/역직렬화)
- [ ] `ScreenshotDao` Flow 쿼리 동작 확인
- [ ] `TagDao` Flow 쿼리 동작 확인
- [ ] Hilt `DatabaseModule` 연결 후 앱 빌드 성공
- [ ] DB 버전 `version = 1` 명시

---

## 다음 단계

→ **[Step 2] Repository & UseCase** 로 이동
