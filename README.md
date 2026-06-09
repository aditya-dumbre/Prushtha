# 📖 KMP Book Reader

A Kotlin Multiplatform book reading application with Android and Desktop support, Compose Multiplatform UI, Spring Boot backend, PostgreSQL database, and MinIO file storage.

## Quick Start

### Prerequisites
- JDK 17+
- Docker Desktop
- Android Studio (for Android builds) or IntelliJ IDEA

### 1. Configure environment

```bash
cp .env.example .env
# Edit .env with your chosen secrets
```

### 2. Start backend services

```bash
docker compose up -d
```

This starts:
- **PostgreSQL** on `localhost:5432`
- **MinIO** on `localhost:9000` (API) and `localhost:9001` (Console UI)
- **minio-setup** container — creates the `books` bucket automatically

### 3. Start the Spring Boot backend

```bash
./gradlew :backend:bootRun
```

Backend runs at `http://localhost:8080`.

### 4. Run the Desktop app

```bash
./gradlew :composeApp:run
```

### 5. Run on Android (emulator or device)

```bash
./gradlew installDebug
```

> **Note**: The Android app uses `http://10.0.2.2:8080` (emulator loopback) to reach the backend. Change this in `MainActivity.kt` for real device testing.

---

## Architecture

```
┌──────────────────────────────────────────────────┐
│         Compose Multiplatform Client             │
│  Voyager Navigator → Screens → ViewModels        │
│  Koin DI  ←→  Repositories                       │
│  Ktor (Auth 401-refresh-retry) ←→ Backend API    │
│  SQLDelight (offline cache, file paths only)     │
│  EpubParser (Jsoup) + PdfRenderer (expect/actual)│
└────────────────┬─────────────────────────────────┘
                 │ REST + JWT
┌────────────────▼────────────────────────────────┐
│              Spring Boot Backend                │
│  AuthController (JWT, refresh)                  │
│  BookController (CRUD + MinIO upload/download)  │
│  SyncController (last-write-wins progress sync) │
│  PostgreSQL (metadata) + MinIO (file storage)   │
└─────────────────────────────────────────────────┘
```

## Key Design Decisions

| Decision | Choice | Reason |
|---|---|---|
| File storage | MinIO (S3) | No BYTEA bloat; presigned URLs |
| JWT secret | `${JWT_SECRET}` env var | Never in source |
| EPUB parsing | Jsoup (scoped) | Bounded scope; no from-scratch CSS engine |
| Database (dev) | Postgres only | No H2 compat issues |
| Local cache | File path in SQLDelight | DB stays small |
| Online detection | `expect/actual` | Platform-specific APIs, shared interface |
| DI | Koin | Full KMP support |
| Navigation | Voyager 1.0.0 (stable) | Simple API, Koin integration |

## Known Limitations (v1)

1. **EPUB**: No CSS, SVG, MathML, or RTL. Plain text + bold/italic/headings only.
2. **Desktop glassmorphism**: Simulated with semi-transparent overlay (Compose MP Skia doesn't support backdrop blur).
3. **PDF on Android**: No text selection (PdfRenderer API limitation).
4. **Sync conflict**: Last-write-wins. Simultaneous offline edits on two devices — earlier timestamp's progress is silently overwritten. No conflict UI in v1.
5. **No DRM support**.
6. **Desktop cache path**: `TODO(v2)` to use FileKit when stable.

## Project Structure

```
kmp-book-reader/
├── docker-compose.yml
├── .env.example              ← copy to .env and fill in secrets
├── .gitignore
├── gradle/libs.versions.toml
├── settings.gradle.kts
├── build.gradle.kts
├── backend/                  ← Spring Boot
│   └── src/main/kotlin/com/bookreader/backend/
│       ├── auth/             JWT + AuthController
│       ├── book/             BookController + MinIO integration
│       ├── config/           SecurityConfig, MinioConfig
│       ├── progress/         SyncController
│       └── user/             UserEntity
└── composeApp/               ← KMP Client
    └── src/
        ├── commonMain/       Shared UI, ViewModels, Repos, EPUB parser
        ├── androidMain/      ConnectivityManager, EncryptedSharedPrefs, PDF renderer
        └── desktopMain/      InetAddress, java.prefs, PDFBox renderer
```
