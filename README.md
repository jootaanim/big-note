# 초간단 큰글씨메모장 (Simple Big Note)

눈이 편한 큰 글씨로 적는 안드로이드 메모장 — **v1.0.1** (`com.jootaanim.bignote`)

- **큰 글씨 실시간 조절(18~44sp)**: 편집 화면 위쪽 `가-` / `가+` 버튼으로 보던 메모가 그 자리에서 바로 커지고 작아집니다(2sp 단계, 18~44sp). 보기 편한 크기를 설정의 ‘기본 글자 크기’로 저장합니다.
- **큰 카드 목록**: 검색(제목·본문) · 상단 고정(핀) 필터 · 컬러 라벨 5종(파랑·노랑·초록·빨강·보라) · 카드마다 복사/공유/삭제.
- **편집기**: 큰 제목·본문 입력, 적는 즉시 자동 저장(입력이 0.5초 멈추면 저장), 음성 받아쓰기(`RecognizerIntent`, 기기 음성 인식), 소리 내어 읽기(TTS, 10개 언어), 체크리스트 모드(일반 메모 ↔ 할 일 목록 변환, 큰 체크박스, 항목 추가), 고정(핀), 컬러 라벨 5종, 복사·공유·삭제.
- **설정**: 기본 글자 크기(`가-`/`가+` + 미리보기), 테마 3종(라이트 · 다크 · 고대비 노랑), 줄 간격 3단계(좁게·보통·넓게), 앱 언어(시스템 기본 + 10개 언어), 문의하기 · 앱 정보, 개인정보처리방침.
- **문의하기 · 앱 정보**: 헤더 오른쪽 ⓘ 버튼과 설정 → 운영자 `psdus`, 이메일 `psdus0331@gmail.com` 열기/복사, `contact.html` · `privacy-policy.html` 링크.
- **접근성**: 모든 버튼 터치 영역 52dp 이상, 고대비 색.
- **광고**: 하단 Google AdMob 배너(릴리스: 실제 ID, 디버그: Google 공식 테스트 ID). 비겹침 3단 레이아웃(본문 weight=1 / 배너 슬롯 / 하단 3탭 바).
- **광고 제거 인앱 결제(v1.0.1)**: 설정 탭 맨 위의 **광고 제거** 카드에서 1회성 비소모성 상품 `remove_ads`(기본 표시가 ₩2,900, Play 연결 시 `formattedPrice` 실시간 사용)를 Google Play Billing(`billing-ktx:8.3.0`)으로 구매합니다. **구매 복원** 버튼과 앱 시작·복귀 시 `queryPurchasesAsync(INAPP)` 자동 복원을 지원하며, 승인되지 않은 구매는 `acknowledgePurchase`로 즉시 승인합니다. 구매가 확인되면 하단 배너 슬롯을 즉시 숨기고(높이 0) 기존 `AdView`를 `destroy`하며 재로드를 막고(`SharedPreferences("billing_prefs")` 캐시로 오프라인·재시작 뒤에도 유지), **`광고 제거 완료 ✓`** 배지를 보여 줍니다. 환불·취소로 구매 내역이 사라진 것이 확인되면 광고를 다시 표시합니다. Play 스토어가 없는 에뮬레이터·Robolectric에서는 크래시 없이 친절한 안내 문구로 대체합니다. 결제 UI는 `res/values/bools.xml`의 `billing_enabled`(스토어용 `true`, 광고 없는 개인용 빌드는 `false`)로 분리합니다.
- **저장**: 메모와 설정은 기기 안 SharedPreferences 에만 저장. 회원가입·로그인·서버 없음.
- **개인정보**: 하단 배너 광고는 Google AdMob이 게재(광고 ID 사용). 광고 제거 인앱 결제 `remove_ads`(기본 표시가 ₩2,900)의 결제·영수증·환불은 Google Play가 처리하며, 앱은 구매 여부·구매 토큰만 기기 내부 `SharedPreferences`에 저장합니다.

## 10개 언어

| 코드 | 앱 이름 |
|---|---|
| `en` (기본) | Simple Big Note |
| `ko` | 초간단 큰글씨메모장 |
| `ja` | シンプル大文字メモ帳 |
| `zh-TW` | 簡易大字記事本 |
| `es` | Bloc de Notas Grande Simple |
| `pt-BR` | Bloco de Notas Grande |
| `de` | Einfacher Großtext-Notizblock |
| `fr` | Grand Bloc-Notes Simple |
| `id` (`values-in`) | Catatan Huruf Besar Sederhana |
| `vi` | Ghi Chú Chữ Lớn Đơn Giản |

그 외 언어 기기에서는 영어로 자동 폴백됩니다.

## 구조

```
app/src/main/java/com/jootaanim/bignote/
  MainActivity.kt      루트 3단 레이아웃, 탭, 자동 저장, 받아쓰기, TTS, 복사/공유/삭제, 배너, 언어
  NotesScreen.kt       메모 탭 (검색 · 필터 칩 · 큰 카드 목록)
  EditorScreen.kt      새 메모 탭 (가-/가+, 받아쓰기·읽기·체크리스트·고정, 컬러 라벨, 체크리스트 편집)
  SettingsScreen.kt    설정 탭 (기본 글자 크기 · 테마 3종 · 줄 간격 · 언어 · 정보)
  InfoDialog.kt        문의하기 · 앱 정보 다이얼로그
  MemoLogic.kt         글자 크기 단계 · 체크리스트 변환 · 검색/필터/정렬 · 제목/미리보기 · 읽기 문장
  MemoStore.kt         메모 저장소 (SharedPreferences JSON)
  AdFreeStore.kt       광고 제거(remove_ads) 구매 상태 SharedPreferences 캐시
  BillingManager.kt    Google Play Billing 8.3.0 — 구매·복원·승인·실시간 가격 (Play 미연결/테스트 크래시 0건)
  Theme.kt             테마 3종 팔레트 + 컬러 라벨 5종
  SettingsStore.kt     SharedPreferences 설정 저장
  Formats.kt / AppClock.kt / Ui.kt   로케일 포맷 · 시각 공급자 · UI 도우미
app/src/test/          Robolectric API 35 단위·UI·렌더 테스트
tools/                 문자열 10개 언어 생성 · 아이콘 · 피처 그래픽 · 스토어 문구 생성기
docs/                  GitHub Pages (index.html · contact.html · privacy-policy.html)
```

## 빌드 · 테스트

```bash
. /workspace/tools/env.sh
cd /workspace/tmp/big-note

# 단위·Robolectric 테스트 (debug + release)
./gradlew testDebugUnitTest testReleaseUnitTest --no-daemon --offline

# 서명 릴리스 빌드 (키·비밀번호는 저장소 밖에서 주입)
RELEASE_SIGNING_PROPERTIES=<keystore.properties 경로> ./gradlew assembleRelease bundleRelease --no-daemon --offline
```

- JDK 17, Android SDK(compileSdk 36, minSdk 26, targetSdk 36), AGP 8.10.1, Kotlin 2.1.21.
- 고정 업로드 키스토어·비밀번호는 저장소에 커밋하지 않습니다(`.gitignore`: `*.jks`, `keystore.properties` 등).

## 개인정보 · 문의

- 모든 메모와 설정은 기기 내부에만 저장됩니다. 회원가입·로그인·계정이 없습니다.
- 문의하기: https://jootaanim.github.io/big-note/contact.html
- 개인정보처리방침: https://jootaanim.github.io/big-note/privacy-policy.html
- 운영자 `psdus` · psdus0331@gmail.com

## 릴리스 정보

- AdMob 앱 ID: `ca-app-pub-4656291081553950~6274073651`
- 배너 `banner_main`: `ca-app-pub-4656291081553950/4529747140`
- 인앱 상품: `remove_ads`(비소모성 1회성, 기본 표시가 ₩2,900) · 권한 `com.android.vending.BILLING`
- 스크린샷 렌더: `ScreenshotRenderTest` 가 `downloads/big-note-store-v1.0.0/screenshots/` 에 `01_notes_light.png` · `02_editor_light.png` · `03_checklist_dark.png` · `04_settings_light.png`, `downloads/big-note-store-v1.0.1/` 에 `remove_ads.png` · `ad_removed.png` (1080×1920)를 저장합니다. (`SCREENSHOT_OUT_DIR` 로 위치 변경, `/workspace/downloads` 가 없는 CI 에서는 `app/build/` 아래에 저장)
