# MobileTermProject

모바일 프로그래밍 **텀 프로젝트**용 Android 앱 — **여행 기록**

- 언어: Kotlin
- IDE: Android Studio
- 패키지: `com.example.mobiletermproject`
- minSdk: 26

## 실행

Android Studio에서 프로젝트를 연 뒤 Run(▶)으로 실행합니다.

## 잡다한 파일 보관

과제 PDF, 개발 일정 등은 `misc/` 폴더 (`.gitignore` 처리)

## 주요 기능

- SQLite CRUD (SQLiteOpenHelper 직접 구현)
- RecyclerView 목록 / 상세 / 추가·수정 Activity
- Fragment 2개 (기록 목록, 앱 정보) + BottomNavigation
- 옵션 메뉴 / 컨텍스트 메뉴 / AlertDialog
- 갤러리·카메라 Intent

## APK 빌드

`Build > Build Bundle(s) / APK(s) > Build APK(s)`

출력: `app/build/outputs/apk/debug/app-debug.apk`
