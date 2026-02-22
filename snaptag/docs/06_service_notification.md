# Step 5 — Service & 알림 (스크린샷 감지 + 커스텀 알림)

> **전제조건**: Step 1~4가 모두 완성된 상태에서 진행합니다.  
> 권한 이슈와 생명주기 버그가 가장 많이 발생하는 레이어입니다.  
> 이 파일의 **디버깅 가이드**를 미리 숙지하고 진행하세요.

---

## 프롬프트 (AI에게 그대로 붙여넣기)

```
아래 기획을 바탕으로 Android 14 스크린샷 감지 + ForegroundService + 커스텀 알림 코드를 작성해줘.

[앱 개요]
스크린샷 태그 관리 앱 "SnapTag".
Android 14 공식 ScreenshotDetectionApi를 사용해 스크린샷을 감지하고,
커스텀 RemoteViews 알림으로 즉시 태그를 선택할 수 있게 한다.

[요구사항]
1. ForegroundService: 스크린샷 감지 상시 실행 (Notification channel: 감지 서비스용)
2. ScreenshotDetectionApi: Activity.ScreenCaptureCallback 등록/해제 생명주기 관리
3. 커스텀 알림 (RemoteViews):
   - 스크린샷 썸네일
   - 즐겨찾기 태그 최대 3개 버튼 (원탭 저장)
   - [태그 추가] 버튼 → TagInputActivity(또는 딥링크) 이동
   - [미분류 저장] 버튼
   - 30초 후 자동 dismiss (WorkManager 1회성 작업)
4. BroadcastReceiver: 알림 내 버튼 액션 처리
5. WorkManager: 서비스 비정상 종료 시 자동 재시작
6. Hilt로 Service / Receiver에 의존성 주입 (@AndroidEntryPoint)

[주의사항]
- Android 14 이상만 지원 (minSdk 34)
- POST_NOTIFICATIONS 권한 없으면 알림 발송 불가 → 권한 체크 후 처리
- ScreenCaptureCallback은 반드시 Main Thread에서 등록
- 알림 채널은 앱 최초 실행 시 Application 클래스에서 생성

패키지 구조도 함께 제안해줘.
```

---

## 예상 파일 구조

```
service/
├── ScreenshotDetectionService.kt   # ForegroundService
├── NotificationHelper.kt           # 알림 생성/관리 유틸
├── ScreenshotActionReceiver.kt     # 알림 버튼 BroadcastReceiver
└── ServiceRestartWorker.kt         # WorkManager 재시작 Worker

di/
└── ServiceModule.kt                # Hilt @Module (Service용)

SnapTagApplication.kt               # NotificationChannel 등록
```

---

## 핵심 구현 포인트

### ScreenshotDetectionService

```kotlin
@AndroidEntryPoint
class ScreenshotDetectionService : Service() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var getFavoriteTagsUseCase: GetFavoriteTagsUseCase

    private val screenCaptureCallback = Activity.ScreenCaptureCallback {
        // ⚠️ 이 콜백은 Main Thread에서 호출됨
        onScreenshotDetected()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID_SERVICE, buildServiceNotification())
        registerScreenCaptureCallback(mainExecutor, screenCaptureCallback)
        return START_STICKY // 시스템에 의해 종료 시 자동 재시작 시도
    }

    override fun onDestroy() {
        unregisterScreenCaptureCallback(screenCaptureCallback)
        // WorkManager로 재시작 예약
        ServiceRestartWorker.enqueue(applicationContext)
        super.onDestroy()
    }

    private fun onScreenshotDetected() {
        lifecycleScope.launch {
            val favoriteTags = getFavoriteTagsUseCase().first()
            notificationHelper.showTaggingNotification(favoriteTags)
        }
    }
}
```

> ⚠️ `ScreenshotDetectionService`는 `LifecycleService`를 상속해야 `lifecycleScope` 사용 가능.  
> `lifecycle-service` 의존성 추가 필요: `androidx.lifecycle:lifecycle-service`

### 알림 구조 (NotificationHelper)

```
[알림 채널 2개]
1. CHANNEL_SERVICE   : 감지 서비스 상주 알림 (LOW importance, 숨김 가능)
2. CHANNEL_TAGGING   : 태그 선택 알림 (HIGH importance, 헤드업 표시)

[태깅 알림 RemoteViews 구성]
layout/notification_tagging.xml
├── ImageView  : 스크린샷 썸네일 (setImageURI)
├── TextView   : "새 스크린샷"
├── LinearLayout (즐겨찾기 태그 버튼 영역)
│   ├── Button: 즐겨찾기 태그1 (PendingIntent → ScreenshotActionReceiver)
│   ├── Button: 즐겨찾기 태그2
│   └── Button: 즐겨찾기 태그3
├── Button: [태그 추가] → TagInput 화면
└── Button: [미분류 저장] → 미분류 처리
```

### ScreenshotActionReceiver

```kotlin
@AndroidEntryPoint
class ScreenshotActionReceiver : BroadcastReceiver() {

    @Inject lateinit var saveScreenshotWithTagsUseCase: SaveScreenshotWithTagsUseCase

    override fun onReceive(context: Context, intent: Intent) {
        val screenshotUri = intent.getStringExtra(EXTRA_SCREENSHOT_URI) ?: return
        val tagName = intent.getStringExtra(EXTRA_TAG_NAME) // null = 미분류

        goAsync() // BroadcastReceiver에서 코루틴 사용 시 필수
        // CoroutineScope(Dispatchers.IO).launch { ... }
    }
}
```

> ⚠️ `BroadcastReceiver.goAsync()`를 반드시 사용하고, 작업 완료 후 `pendingResult.finish()` 호출

### 자동 dismiss — WorkManager

```kotlin
object NotificationDismissWorker {
    fun enqueue(context: Context, notificationId: Int, delaySeconds: Long) {
        val request = OneTimeWorkRequestBuilder<DismissWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setInputData(workDataOf("notificationId" to notificationId))
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "dismiss_$notificationId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
```

### 서비스 재시작 — WorkManager

```kotlin
class ServiceRestartWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val intent = Intent(applicationContext, ScreenshotDetectionService::class.java)
        ContextCompat.startForegroundService(applicationContext, intent)
        return Result.success()
    }
}
```

---

## Manifest 필수 선언

```xml
<!-- AndroidManifest.xml -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />

<service
    android:name=".service.ScreenshotDetectionService"
    android:foregroundServiceType="specialUse"
    android:exported="false" />

<receiver
    android:name=".service.ScreenshotActionReceiver"
    android:exported="false" />
```

---

## ⚠️ 디버깅 가이드 (권한 이슈 대응)

| 증상 | 원인 | 해결 |
|------|------|------|
| 알림이 표시되지 않음 | `POST_NOTIFICATIONS` 권한 미획득 | 런타임 권한 요청 확인 |
| 서비스가 바로 종료됨 | `startForeground()` 지연 호출 | `onStartCommand` 첫 줄에서 즉시 호출 |
| 콜백이 등록되지 않음 | Main Thread 아닌 곳에서 등록 시도 | `mainExecutor` 사용 확인 |
| BroadcastReceiver에서 크래시 | `goAsync()` 없이 코루틴 실행 | `goAsync()` + 완료 후 `finish()` 확인 |
| 재시작 Worker가 동작 안 함 | WorkManager 초기화 순서 문제 | `Application.onCreate()`에서 초기화 확인 |
| `FOREGROUND_SERVICE_TYPE` 오류 | Manifest에 `specialUse` 타입 누락 | `android:foregroundServiceType="specialUse"` 추가 |

---

## 완료 체크리스트

- [ ] `ScreenshotDetectionService` 빌드 + 기기에서 동작 확인
- [ ] `ScreenCaptureCallback` Main Thread 등록 확인
- [ ] 커스텀 알림 UI 실기기에서 렌더링 확인 (에뮬레이터 불가)
- [ ] 즐겨찾기 태그 버튼 탭 → 저장 + 알림 dismiss 동작 확인
- [ ] [미분류 저장] 버튼 동작 확인
- [ ] 30초 후 자동 dismiss 동작 확인 (WorkManager 로그 확인)
- [ ] 서비스 강제 종료 후 WorkManager 재시작 확인
- [ ] `POST_NOTIFICATIONS` 권한 없을 때 graceful 처리 확인
- [ ] 앱 삭제 후 원본 갤러리 사진 보존 확인

---

## 전체 개발 완료 후 최종 체크

- [ ] Phase 1~3 스프린트 항목 전체 완료
- [ ] 실기기(Android 14 이상) 종합 테스트
- [ ] 배터리 최적화 예외 설정 안내 추가 (설정 화면)
- [ ] ProGuard/R8 규칙 (`-keep` Room Entity, Hilt 관련) 추가
