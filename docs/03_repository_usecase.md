# Step 2 — Repository & UseCase (비즈니스 로직 분리)

> **전제조건**: Step 1의 Room DB(Entity / DAO / DatabaseModule)가 완성된 상태에서 진행합니다.  
> Repository는 데이터 소스를 추상화하고, UseCase는 단일 비즈니스 행위를 캡슐화합니다.

---

## 프롬프트 (AI에게 그대로 붙여넣기)

```
아래 기획을 바탕으로 Android Clean Architecture의 Repository + UseCase 레이어를 작성해줘.

[앱 개요]
스크린샷 태그 관리 앱 "SnapTag".
Room DB(ScreenshotDao, TagDao)는 이미 완성되어 있음.

[요구사항]
1. domain 레이어에 Repository interface 정의
2. data 레이어에 RepositoryImpl 구현 (DAO 주입)
3. UseCase는 각 기능별로 단일 책임 원칙에 따라 분리
4. 반환 타입은 Flow 또는 suspend fun + Result<T> 래핑
5. Hilt로 Repository 바인딩 (RepositoryModule)
6. 에러 처리: 커스텀 sealed class DomainException 사용

[핵심 UseCase 목록]
- SaveScreenshotWithTagsUseCase   // 스크린샷 저장 + 태그 usageCount 증가
- GetScreenshotsByTagUseCase      // 태그별 스크린샷 목록 조회 (Flow)
- GetUntaggedScreenshotsUseCase   // 미분류 스크린샷 조회 (Flow)
- DeleteScreenshotUseCase         // DB + MediaStore 동시 삭제
- GetAllTagsUseCase               // 전체 태그 목록 (Flow)
- GetFavoriteTagsUseCase          // 즐겨찾기 태그 3개 조회 (Flow)
- SaveTagUseCase                  // 태그 신규 저장
- DeleteTagUseCase                // 태그 삭제 → 연결 스크린샷 미분류 처리
- UpdateFavoriteTagUseCase        // 즐겨찾기 태그 ON/OFF

[기술 스택]
- Kotlin Coroutines + Flow
- Hilt DI
- Clean Architecture (domain / data 레이어 분리)
- MediaStore API (DeleteScreenshotUseCase에서 갤러리 동시 삭제)

패키지 구조도 함께 제안해줘.
```

---

## 예상 파일 구조

```
domain/
├── model/
│   ├── Screenshot.kt              # UI/Domain 모델 (Entity와 분리)
│   └── Tag.kt
├── repository/
│   ├── ScreenshotRepository.kt    # interface
│   └── TagRepository.kt           # interface
└── usecase/
    ├── screenshot/
    │   ├── SaveScreenshotWithTagsUseCase.kt
    │   ├── GetScreenshotsByTagUseCase.kt
    │   ├── GetUntaggedScreenshotsUseCase.kt
    │   └── DeleteScreenshotUseCase.kt
    └── tag/
        ├── GetAllTagsUseCase.kt
        ├── GetFavoriteTagsUseCase.kt
        ├── SaveTagUseCase.kt
        ├── DeleteTagUseCase.kt
        └── UpdateFavoriteTagUseCase.kt

data/
├── repository/
│   ├── ScreenshotRepositoryImpl.kt
│   └── TagRepositoryImpl.kt
├── mapper/
│   ├── ScreenshotMapper.kt        # Entity ↔ Domain Model 변환
│   └── TagMapper.kt
└── di/
    └── RepositoryModule.kt        # Hilt @Binds
```

---

## 핵심 설계 포인트

### Domain Model vs Entity 분리 이유
Room Entity는 DB 구조에 종속됩니다. UI와 비즈니스 로직은 순수한 Domain Model만 알면 됩니다.  
Mapper를 통해 양방향 변환을 처리하면 DB 스키마가 바뀌어도 UI 코드를 수정할 필요가 없습니다.

### Result<T> 래핑 패턴
```kotlin
// domain/util/Result.kt
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: DomainException) : Result<Nothing>()
}

sealed class DomainException(message: String) : Exception(message) {
    class DatabaseException(msg: String) : DomainException(msg)
    class MediaStoreException(msg: String) : DomainException(msg)
    class TagLimitExceededException : DomainException("태그는 최대 3개까지 선택 가능해요")
}
```

### DeleteScreenshotUseCase — MediaStore 연동
```kotlin
// 삭제 순서 중요: DB 삭제 전 MediaStore 먼저 삭제 시도
// MediaStore 실패 시 DB도 롤백되어야 일관성 유지
suspend fun invoke(screenshot: Screenshot): Result<Unit> {
    return try {
        mediaStoreHelper.delete(screenshot.mediaStoreUri) // 1. 갤러리 삭제
        screenshotRepository.delete(screenshot.id)         // 2. DB 삭제
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(DomainException.MediaStoreException(e.message ?: "삭제 실패"))
    }
}
```

### DeleteTagUseCase — 연결 스크린샷 미분류 처리
태그 삭제 시 해당 태그를 가진 스크린샷의 `tags` 리스트에서 해당 태그만 제거합니다.  
스크린샷 자체는 삭제하지 않습니다.

### RepositoryModule (Hilt Binds)
```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindScreenshotRepository(
        impl: ScreenshotRepositoryImpl
    ): ScreenshotRepository

    @Binds abstract fun bindTagRepository(
        impl: TagRepositoryImpl
    ): TagRepository
}
```

---

## 완료 체크리스트

- [ ] Domain Model (`Screenshot`, `Tag`) 정의 완료
- [ ] Repository interface 2개 작성
- [ ] RepositoryImpl 2개 구현 + Mapper 연결
- [ ] UseCase 9개 작성 (단위 테스트 가능한 순수 클래스)
- [ ] `DomainException` sealed class 정의
- [ ] Hilt `RepositoryModule` 연결 후 빌드 성공
- [ ] UseCase 단위 테스트 최소 3개 작성

---

## 다음 단계

→ **[Step 3] ViewModel** 로 이동
