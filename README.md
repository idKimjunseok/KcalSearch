# KcalSearch

> AI 기반 음식 분석으로 칼로리·영양소를 손쉽게 기록하는 Android 앱

**포트폴리오:** [https://idkimjunseok.github.io/kcalsearch-portfolio/](https://idkimjunseok.github.io/kcalsearch-portfolio/)

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-API_23+-3DDC84?logo=android&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-BOM_2026.03-4285F4?logo=jetpackcompose&logoColor=white)
![Hilt](https://img.shields.io/badge/DI-Hilt-A4C639)
![Architecture](https://img.shields.io/badge/Architecture-Clean_+_MultiModule-blue)

---

## 개요

KcalSearch는 사진 촬영·갤러리 이미지·텍스트 검색으로 음식의 칼로리와 영양소를 분석해 주는 다이어트 보조 앱입니다.
Gemini · Claude AI 모델이 이미지/텍스트를 분석해 끼니별 기록을 자동으로 채워 주고, 사용자 프로필 기반의
권장 칼로리를 통계 그래프에 표시합니다.

## 주요 기능

| 영역 | 기능 |
|---|---|
| **분석** | 측정 버튼 → 옵션 시트(사진촬영 / 갤러리 / 텍스트 검색) → Gemini·Claude 동시 분석 결과 비교 후 선택 저장 |
| **기록** | 끼니별(아침/점심/저녁/간식) 식단 자동 분류, 분석에 사용한 음식 이미지 보관, 날짜별 영양소 합산 |
| **통계** | 주/월/3개월/년 단위 칼로리 그래프, 권장 칼로리 대비 점선 표시 |
| **프로필** | 나이·성별·키·몸무게 기반 자동 권장 칼로리 산출(저장 시 서버 호출, 계산 완료까지 대기 후 화면 복귀) |
| **홈** | 오늘의 섭취/잔여 칼로리, 영양소 분포 도넛 차트, 주간 식단 한눈에 보기 |
| **피드백** | 더보기 → 피드백, 30자 이상 입력 시 보내기 버튼 활성화, 서버 API(`POST /v1/feedback`) 호출로 전송 |

## 기술 스택

| 영역 | 라이브러리 |
|---|---|
| **언어** | Kotlin 2.3.20 |
| **UI** | Jetpack Compose (Material 3), Compose Navigation |
| **비동기** | Kotlin Coroutines, Flow (StateFlow/SharedFlow) |
| **DI** | Dagger Hilt |
| **네트워크** | Retrofit, OkHttp, Gson |
| **로컬 DB** | Room + KSP |
| **이미지** | Coil |
| **카메라** | CameraX (in-app 촬영·미리보기) |
| **AI** | Gemini SDK, Claude(Anthropic) API |
| **테스트** | JUnit4, MockK, Turbine, Truth |

## 아키텍처

Clean Architecture + Multi-Module 구조입니다. 의존성은 단방향(`ui → domain ← data`)이며,
`domain` 모듈은 순수 Kotlin으로 유지됩니다(Android 프레임워크 의존 없음).

```
┌────────────────────────────────────────────────────────────────┐
│                            :app                                │
│                  (Application, Activity, Hilt)                 │
└──────────────┬─────────────────────────────────┬───────────────┘
               │                                 │
               ▼                                 ▼
       ┌──────────────┐                  ┌──────────────┐
       │ :kcalSearch- │                  │ :kcalSearch- │
       │      ui      │                  │     data     │
       │  (Compose)   │                  │ (Repository) │
       └──────┬───────┘                  └───────┬──────┘
              │                                  │
              │        ┌──────────────────┐      │
              └───────►│ :kcalSearch-     │◄─────┘
                       │     domain       │
                       │  (UseCase/Model) │
                       └──────────────────┘
                                ▲
                                │
                       ┌──────────────────┐
                       │ :kcalSearch-     │
                       │    database      │  (Room)
                       └──────────────────┘

       ┌─────────────────────────────────────────┐
       │       :kcalSearch-resources             │  (strings, drawables, colors, themes)
       │  ← UI/app 모두 의존 (leaf 모듈, 빌드 격리)│
       └─────────────────────────────────────────┘
```

### 모듈 구성

| 모듈 | 역할 |
|---|---|
| `app` | Application 진입점, Activity, Hilt 컴포넌트 조립 |
| `kcalSearch-ui` | Compose 화면, ViewModel, UI 상태 |
| `kcalSearch-domain` | 도메인 모델, Repository 인터페이스, UseCase **(순수 Kotlin)** |
| `kcalSearch-data` | Repository 구현, Retrofit API, DTO/Mapper |
| `kcalSearch-database` | Room Entity·DAO·Database, 마이그레이션 |
| `kcalSearch-resources` | strings·drawable·color·mipmap·themes (수정 시 UI 모듈 미재컴파일) |
| `camera` | 카메라 캡처 모듈 |
| `retrofit` / `api-call-adapter` / `gson` / `common-error` | 네트워크 인프라 |

### 데이터 흐름 (예: 음식 분석)

```
사용자 → 측정 버튼 탭
            └─► MeasureOptionsSheet (BottomSheet)
                    ├─► 사진촬영  → CameraCaptureView (CameraX) → URI 획득
                    ├─► 갤러리    → 시스템 갤러리 picker       → URI 획득
                    └─► 텍스트 검색 ─────────────────────────────────────────┐
                                                                          │
                         URI / textMode=true                              │
                              └───────────────────────────────────────────┘
                                        │
                                        ▼
                              MeasureScreen (initialUri / initialTextMode)
                                        │
                                        ▼
                              MeasureViewModel → AnalyzeFoodUseCase (domain)
                                                      └─► NutritionRepository (domain interface)
                                                              └─► NutritionRepositoryImpl (data)
                                                                      └─► KcalSearchApi (Retrofit)
                                                                              └─► AI 백엔드
                                                                      ◄── DTO → toDomain() → CalorieResult
                              StateFlow<UiState> ◄──────────────────────────────────────────────────┘
화면 갱신 ◄────────────────────┘
```

## 시작하기

### 사전 요구사항

- **JDK 17**
- **Android Studio Ladybug+** (Compose BOM 2026.03 호환)
- `local.properties`에 다음 키 설정
  - `apiKey=...` (Gemini AI API 키)
  - `mcpApiKey=...` (MCP 서버 `X-API-Key` 인증 키)
  - 릴리즈 서명용 (release 빌드 시에만 필요): `releaseStoreFile`, `releaseStorePassword`, `releaseKeyAlias`, `releaseKeyPassword`

### 빌드 & 실행

```bash
# 클론
git clone <repo-url>
cd KcalSearch

# 디버그 빌드
./gradlew :app:assembleDebug

# 직접 실행 (연결된 기기/에뮬레이터)
./gradlew :app:installDebug
```

### 단위 테스트

```bash
./gradlew test
./gradlew :kcalSearch-data:test  # 특정 모듈
```

### 릴리즈 빌드

```bash
./gradlew :app:bundleRelease
```

- **서명**: `local.properties`의 키스토어 정보로 `release` `signingConfig` 자동 적용
- **난독화/축소**: R8 minify + resource shrinking 활성화. 아래 세 가지 ProGuard 규칙이 핵심:
  - `kcalSearch-data/consumer-rules.pro` — DTO 클래스 보존, `@SerializedName` 필드만 선택적으로 유지해 JSON 역직렬화가 깨지지 않도록 함
  - `retrofit/consumer-rules.pro` — ① Gson이 내부 필드를 리플렉션으로 접근하는 `skipDeserializeNull()` 동작 보존(`-keepclassmembers class com.google.gson.Gson`) ② Retrofit suspend 함수의 `Continuation<T>` 제네릭 시그니처 보존(`-keepattributes Signature`, `-keep class kotlin.coroutines.Continuation`) — 없으면 첫 API 호출 시 `Class cannot be cast to ParameterizedType` 런타임 크래시 발생
- **출력 파일명**: APK/AAB 빌드 결과물은 `KcalSearch_{variant}_{versionName}({versionCode})_{MM_dd_HH:mm}` 형식으로 자동 명명 (`app/build.gradle.kts` `applicationVariants` / `sign*Bundle` 태스크 후처리)
- **네트워크 보안**: 릴리즈 빌드는 `network_security_config.xml`에서 cleartext 트래픽을 차단.
  에뮬레이터/로컬 기기용 예외는 `app/src/debug/res/xml/`에만 존재
- **HTTP 로깅**: `HttpLoggingInterceptor`는 debug 빌드에서만 활성화(`BuildConfig.DEBUG` 기반 `@HttpLoggingEnabled` 한정자로 주입). release 빌드에서는 `Level.NONE`으로 헤더·바디 노출 없음
- **크래시 리포팅**: Firebase Crashlytics 연동. release 빌드에서 Timber 경고/에러 로그를
  Crashlytics에 비fatal 이슈로 전달(`CrashlyticsTree`), R8 매핑 파일은 빌드 시 자동 업로드
- **개인정보처리방침**: [`docs/privacy-policy.html`](./docs/privacy-policy.html) (Play Store 등록용)

## 프로젝트 컨벤션

핵심 규칙은 [`CLAUDE.md`](./CLAUDE.md)에 정리되어 있습니다. 요약:

- **금지**: `!!` (not-null assertion), `LiveData`, `GlobalScope`, `findViewById`, XML 레이아웃, 와일드카드 import
- **필수**: Trailing comma, 100자 이내 줄 길이, `kotlinx.collections.immutable.ImmutableList`, `derivedStateOf`/`remember`로 성능 최적화
- **Compose**: 모든 Composable은 `modifier: Modifier = Modifier`를 첫 optional 인자로 가지며, State Hoisting 패턴 준수
- **Coroutine/Flow**: 4가지 점검(메모리 블로트 / 생명주기 / Context 누수 / 모듈 의존성)을 선제적으로 통과시킬 것

### 코드 스타일

- `.editorconfig`에 ktlint 호환 설정 — 4 spaces indent, max 100 chars
- Compose Composable 함수는 PascalCase 예외 적용 (`ktlint_function_naming_ignore_when_annotated_with`)

## 디자인 시스템

- **컬러 토큰**: `kcalSearch-ui/theme/KcalColors.kt` (시맨틱 네이밍: `AccentGreen`, `MacroProtein`, `Warning` 등)
- **문자열**: `kcalSearch-resources/res/values/strings.xml`(영어, 기본/폴백) · `values-ko/strings.xml`(한국어) — 추가 언어는 `values-*/`만 더하면 대응
- **네트워크 로케일**: 모든 요청에 `Accept-Language` 헤더(디바이스 로케일 기반)를 자동 첨부해 서버 응답 언어 결정

## 라이선스

이 저장소는 개인/학습 목적으로 공개되어 있습니다.
