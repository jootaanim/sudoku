# 초간단 스도쿠 (Simple Sudoku)

머리 쓰는 시간의 가장 편한 습관 — **클래식 9×9 스도쿠**를 깔끔한 화면에서 매일 풀 수 있는 안드로이드 앱입니다.
쉬움·보통·어려움·전문가 4가지 난이도, 답이 정확히 하나뿐인(유일해 보장) 새 퍼즐 생성, 메모(연필) 모드·실행 취소·힌트, 실수 3회 제한 옵션, 자동 저장 이어하기, 난이도별 기록·통계를 담았습니다.

- 패키지명: `com.jootaanim.sudoku`
- 버전: `1.0.1` (versionCode 2) — Google Play 인앱 결제 ‘광고 제거’(`remove_ads`, ₩2,900, Billing 8.3.0) 추가
- 최소 지원: Android 8.0 (API 26) / targetSdk 36
- 언어: 한국어·영어·일본어·중국어 번체·스페인어·포르투갈어(브라질)·독일어·프랑스어·인도네시아어·베트남어 (10개 언어 + 영어 폴백)
- 광고: 하단 **Google AdMob 배너** (앱 ID `ca-app-pub-4656291081553950~2031576314` · `banner_main` `ca-app-pub-4656291081553950/3747982661` / 디버그 빌드는 Google 공식 테스트 ID). 설정의 **광고 제거**(1회성 비소모성 인앱 상품 `remove_ads`, 기본 표시가 ₩2,900, `com.android.billingclient:billing-ktx:8.3.0`)를 구매하면 배너가 즉시 사라지고 `SharedPreferences` 캐시로 오프라인·재시작에도 유지됩니다.
- 저장: 진행 중인 판·기록·설정은 **기기 내부(SharedPreferences)에만 저장** — 계정·로그인·서버 없음

## 주요 기능

### 1) 9×9 클래식 스도쿠 엔진 · 4가지 난이도
- 쉬움(숫자 42개) · 보통(33개) · 어려움(28개) · 전문가(24개)
- 무작위 완성 격자를 만든 뒤 해가 하나뿐일 때만 칸을 비워 **항상 유일해**인 퍼즐만 출제
- 난이도를 고를 때마다 새 퍼즐을 생성(비트마스크 + 최소 후보 수 백트래킹 해 카운터)
- 난이도 카드에 힌트 숫자 수와 느낌 안내, 하단에 전체 완성 수·최고 연승 표시

### 2) 풀기 편한 보드 (`SudokuBoardView`)
- 3×3 굵은 경계 + 얇은 칸 선, 정사각형 보드
- 선택한 칸의 행·열·3×3 박스 하이라이트, 같은 숫자 강조(설정에서 끄기 가능)
- 주어진 숫자는 검정(볼드), 내가 채운 숫자는 파랑으로 구분
- 틀린 숫자·중복 충돌은 빨간색 표시(실수 표시 설정과 연동)
- 메모(연필) 모드: 한 칸에 후보 숫자를 3×3 작은 글씨로 표시
- 숫자 패드 1~9: 9개를 모두 맞게 채운 숫자는 자동으로 흐려짐(비활성)

### 3) 게임 도구와 규칙
- **메모(연필) 모드**: 후보 숫자 토글, 정답 숫자를 넣으면 같은 행·열·박스의 메모에서 그 숫자 자동 제거, 메모가 있는 칸은 지우기로 비움
- **실행 취소(Undo)**: 최대 200수까지 스냅샷(값·메모·실수·힌트 수)으로 복원
- **지우기**: 내가 넣은 숫자·메모 비우기(주어진 숫자는 잠김)
- **힌트**: 선택한 빈 칸(또는 틀린 칸)에 정답을 채움, 힌트 사용 횟수 기록, 되돌리기 가능
- **실수 카운터**: 실수 표시 켜짐일 때 틀린 숫자 입력마다 +1, 실수 3회 제한 옵션 켜짐이면 3번째에 판 종료 → ‘이 퍼즐 다시 하기’ / ‘새 퍼즐’
- **타이머**: 1초마다 갱신, 앱을 떠나면 자동 일시정지, ‘계속하기’로 재개
- **진행 상태 자동 저장**: 이동할 때마다·5초마다 저장 → 앱을 껐다 켜도 풀던 판을 이어서 풀기

### 4) 완성 · 기록 · 통계 (기록 탭)
- 완성 시: 축하 다이얼로그(난이도·시간·실수·힌트, 최고 기록 갱신 표시) → 기록 자동 갱신
- 난이도별: 완성 횟수 · 최고 기록 · 평균 시간 · 연승 · 최고 연승
- 최근 완성 기록 20판(난이도 칩 · 시간 · 실수·힌트 · 시각)
- 요약: 완성한 퍼즐 총계 · 최고 연승
- 실수 3회 제한에 걸리면 그 난이도의 연승이 끊김

### 5) 설정 탭
- **화면**: 테마(시스템 · 라이트 · 다크)
- **게임**: 실수 표시 · 실수 3회 제한 · 같은 숫자 강조 · 진동 (각 스위치 + 설명)
- **언어**: 시스템 기본 + 10개 언어
- **문의하기 · 앱 정보**: 운영자 `psdus`, `psdus0331@gmail.com` 열기/복사, 문의 페이지, 개인정보처리방침, 버전, 로컬 저장·AdMob 고지
- **광고 제거(인앱 결제)**: 광고 제거 · ₩2,900 버튼(Play 연결 시 실시간 가격) · 구매 복원 · 결제 안내 · 상태 문구, 구매 후 ‘광고 제거 완료 ✓’ 배지
- **데이터**: 기록 초기화(확인 다이얼로그)

### 6) 문의하기 (헤더 우측 ⓘ)
- 모든 탭 헤더 오른쪽 위 ⓘ 버튼 → 문의하기 다이얼로그
- 운영자 `psdus` · 이메일 `psdus0331@gmail.com` (메일 보내기 / 이메일 복사)
- `문의 페이지` → `https://jootaanim.github.io/sudoku/contact.html`
- `개인정보처리방침` → `https://jootaanim.github.io/sudoku/privacy-policy.html`

## 화면·레이아웃 구조 (광고 비겹침 3단)
```
root_column (세로 LinearLayout)
├─ page_host   (weight = 1, FrameLayout)   ← ScrollView 본문 (게임 / 기록 / 설정)
├─ banner_slot (wrap, 기본 GONE)            ← AdMob 적응형 배너. 로드 성공 시에만 VISIBLE, 실패 시 GONE
└─ tab_bar     (56dp, 고정)                 ← 게임 / 기록 / 설정
```
배너가 떠 있으면 본문이 그만큼 줄어들고, 닫혀 있으면(GONE) 높이 0이라 빈 공간이 없습니다. 어떤 상태에서도 배너·탭바가 본문을 가리지 않습니다(테스트로 단언).

## 소스 구조
```
app/src/main/java/com/jootaanim/sudoku/
  MainActivity.kt        진입 Activity, 3단 레이아웃, 탭 상태, 타이머, 게임 동작, 테마·언어, 문의, AdMob, 3단 비겹침
  GameScreen.kt          난이도 선택 화면 · 게임 화면(상태 카드·보드·도구·숫자 패드·일시정지 오버레이)
  StatsScreen.kt         기록 탭(요약·난이도별 카드·최근 기록) + 공용 카드 조각
  SettingsScreen.kt      설정 탭(테마·스위치 4종·언어·문의/정보·기록 초기화)
  SudokuBoardView.kt     9×9 보드 커스텀 뷰(하이라이트·굵은 경계·메모·터치)
  SudokuEngine.kt        생성기(유일해 보장)·해 카운터·충돌·후보·힌트 대상
  SudokuLogic.kt         GameLogic(입력·메모·지우기·실행취소·힌트·제한) · StatsLogic(기록 갱신)
  SudokuModels.kt        Difficulty · Puzzle · GameState · GameSettings · GameStats
  SudokuStore.kt         SharedPreferences JSON 저장/불러오기(판·기록·설정·언어)
  Formats.kt             AppLocale(리소스 로케일) · 시간·날짜 표기
  AppClock.kt            주입 가능한 현재 시각 공급자
  Ui.kt                  공용 스타일 · 난이도 색 · FlowLayout
tools/
  gen_strings.py         문자열 리소스 10개 언어 생성기
  gen_assets.py          런처 아이콘(적응형·모노크롬·512) 생성기
  gen_feature.py         피처 그래픽(1024×500) 생성기
  playstore_listings_10lang.py  Play 스토어 등록 문구 10개 언어 생성·검증
docs/                    GitHub Pages (index.html · contact.html · privacy-policy.html · icon-512.png)
```

## 빌드·테스트
```bash
. /workspace/tools/env.sh
export GRADLE_USER_HOME=/workspace/tools/gradle-home
cd /workspace/tmp/sudoku
./gradlew testDebugUnitTest testReleaseUnitTest --no-daemon --offline --max-workers=2 \
  -Dorg.gradle.jvmargs='-Xmx1024m -Dfile.encoding=UTF-8'
# 서명 릴리스 (고정 업로드 키 — 저장소에 커밋하지 않음)
RELEASE_SIGNING_PROPERTIES=/workspace/downloads/sudoku-keystore/keystore.properties \
  ./gradlew assembleRelease bundleRelease --no-daemon --offline --max-workers=2 \
  -Dorg.gradle.jvmargs='-Xmx1024m -Dfile.encoding=UTF-8'
```

## 테스트 (Robolectric API 35, debug + release)
- `SudokuEngineTest` — 유일해·해 카운터·충돌·후보·4난이도 생성(유일해·힌트 수 범위)·힌트 대상
- `GameLogicTest` — 입력·실수·3회 제한·메모·지우기·실행 취소·힌트·완성·다시 하기 / 기록·연승·최근 목록
- `SudokuStoreTest` — 설정·기록·판 JSON 왕복, 망가진 데이터 안전 처리, 언어 태그
- `MainActivityTest` — 난이도 화면·게임 입력·실수·게임오버·메모·실행취소·힌트·타이머·일시정지·자동 일시정지/복원·완성 기록·새 게임 확인·설정 스위치·테마·언어·기록 초기화·문의하기·배너 3단 비겹침
- `BoardRenderTest` — 네이티브 그래픽 픽셀로 하이라이트·틀린 숫자·메모·3×3 굵은 경계·사용자 숫자 색 검증
- `BrandingAndLocaleTest` — 10개 언어 앱 이름·리소스 키 일치·금지 브랜드명 0건·locales_config·언어 전환 화면
- `BillingTest` — 광고 제거(remove_ads, ₩2,900) 캐시·설정 카드·구매 즉시 배너 숨김·복원·환불·10개 언어·Billing 8.3.0 검증
- `ScreenshotRenderTest` — 1080×1920 광고 없는 스크린샷 4장 렌더(`01_play_light`, `02_play_notes`, `03_stats`, `04_settings`) + 인앱 결제 스크린샷 2장(`remove_ads`, `ad_removed`)

## 비밀 정보
- 고정 업로드 서명 키와 비밀번호는 `/workspace/downloads/sudoku-keystore/`에만 보관하고 저장소에 커밋하지 않습니다.
- AdMob 앱 ID는 `app/build.gradle.kts`의 `manifestPlaceholders["admobAppId"]`, 배너 단위 ID는 `tools/gen_strings.py`(→ `values/strings.xml`의 `admob_banner_unit_id`)에 있습니다.
