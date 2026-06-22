# 📖 KMP Book Reader

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=for-the-badge&logo=kotlin" />
  <img src="https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql" />
  <img src="https://img.shields.io/badge/MinIO-S3_Storage-C72E29?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker" />
</p>

<p align="center">
A modern <strong>Kotlin Multiplatform Book Reader</strong> supporting Android and Desktop with offline reading, cloud synchronization, secure authentication, and scalable object storage.
</p>

---

# ✨ Features

- 📚 Read EPUB and PDF books
- 📱 Android & Desktop support from a shared codebase
- ☁ Cloud synchronization of reading progress
- 🔐 JWT Authentication with Refresh Tokens
- 💾 Offline reading using SQLDelight
- 📂 Secure MinIO object storage
- ⚡ Fast Ktor networking
- 🎨 Modern Compose Multiplatform UI
- 🧩 Dependency Injection using Koin
- 🐳 One-command backend setup using Docker Compose

---

# 📸 Screenshots

> Add screenshots inside a `screenshots/` folder.

| Login | Library |
|-------|----------|
| ![](screenshots/login.png) | ![](screenshots/library.png) |

| Reader | Desktop |
|---------|----------|
| ![](screenshots/reader.png) | ![](screenshots/desktop.png) |

---

# 🎥 Demo

Add a GIF inside the `demo/` folder.

```md
![](demo/demo.gif)
```

---

# 🏗 Architecture

```
                  Android / Desktop
            Compose Multiplatform UI
                     │
         ┌───────────┴───────────┐
         │                       │
     ViewModels             Repositories
         │                       │
     SQLDelight            Ktor Client
         │                       │
         └───────────┬───────────┘
                     │
                REST API (JWT)
                     │
             Spring Boot Backend
                     │
      ┌──────────────┴──────────────┐
      │                             │
 PostgreSQL                    MinIO Storage
(Book Metadata)          (Books, Covers, PDFs)
```

---

# 🚀 Tech Stack

| Category | Technology |
|-----------|------------|
| Language | Kotlin |
| UI | Compose Multiplatform |
| Backend | Spring Boot |
| Networking | Ktor |
| Database | PostgreSQL |
| Local Cache | SQLDelight |
| Object Storage | MinIO |
| Dependency Injection | Koin |
| Navigation | Voyager |
| Authentication | JWT |
| EPUB Parsing | Jsoup |
| PDF Rendering | PdfRenderer (Android), PDFBox (Desktop) |
| Build Tool | Gradle Kotlin DSL |
| Containers | Docker Compose |

---

# 📂 Project Structure

```
kmp-book-reader/
│
├── backend/
│   ├── auth/
│   ├── book/
│   ├── config/
│   ├── progress/
│   └── user/
│
├── composeApp/
│   ├── commonMain/
│   ├── androidMain/
│   └── desktopMain/
│
├── docker-compose.yml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

# 🔄 Application Flow

```
User
 │
 ▼
Login
 │
 ▼
JWT Authentication
 │
 ▼
Library
 │
 ▼
Download Book
 │
 ▼
Store Locally
 │
 ▼
Read Offline
 │
 ▼
Update Progress
 │
 ▼
Sync Progress to Server
```

---

# 🔐 Authentication Flow

```
User
 │
 ▼
Login
 │
 ▼
Spring Boot Backend
 │
 ├── Validate Credentials
 ├── Generate JWT
 └── Generate Refresh Token
 │
 ▼
Client

↓

Every API Request

↓

Expired?

├── Yes → Refresh Token
└── No  → Continue
```

---

# ☁ Storage Strategy

```
Book Upload
      │
      ▼
    MinIO
      │
Presigned URL
      │
      ▼
 Android/Desktop
```

Only metadata is stored inside PostgreSQL.

### Benefits

- Smaller database
- Faster backups
- Better scalability
- Secure temporary download URLs

---

# 💾 Offline Support

```
Server
   │
Download
   │
Local File
   │
SQLDelight

• File Path
• Metadata
• Reading Progress

↓

Offline Reading
```

Once internet becomes available:

```
Progress

↓

Sync API

↓

PostgreSQL
```

---

# ⚙ Prerequisites

- JDK 17+
- Docker Desktop
- Android Studio
- IntelliJ IDEA

---

# 🚀 Quick Start

## 1. Clone Repository

```bash
git clone https://github.com/aditya-dumbre/kmp-book-reader.git

cd kmp-book-reader
```

---

## 2. Configure Environment

```bash
cp .env.example .env
```

Example:

```env
JWT_SECRET=your-secret

POSTGRES_USER=postgres
POSTGRES_PASSWORD=password

MINIO_ROOT_USER=minio
MINIO_ROOT_PASSWORD=minio123
```

---

## 3. Start Backend Services

```bash
docker compose up -d
```

Starts:

- PostgreSQL
- MinIO
- Bucket initialization container

---

## 4. Start Spring Boot

```bash
./gradlew :backend:bootRun
```

Backend runs at

```
http://localhost:8080
```

---

## 5. Run Desktop

```bash
./gradlew :composeApp:run
```

---

## 6. Run Android

```bash
./gradlew installDebug
```

Android Emulator should use

```
http://10.0.2.2:8080
```

instead of

```
localhost
```

For physical devices, replace it with your computer's local IP address.

---

# 📡 REST API

| Endpoint | Method | Description |
|-----------|----------|-------------|
| `/auth/register` | POST | Register user |
| `/auth/login` | POST | Login |
| `/books` | GET | Fetch library |
| `/books/upload` | POST | Upload book |
| `/books/{id}` | GET | Download book |
| `/progress/sync` | POST | Sync reading progress |

---

# 🎯 Design Decisions

| Decision | Choice | Reason |
|------------|----------|---------|
| Storage | MinIO | Avoid storing files in PostgreSQL |
| Database | PostgreSQL | Production-ready |
| Local Cache | SQLDelight | Offline support |
| Networking | Ktor | Shared client for KMP |
| Dependency Injection | Koin | Native Kotlin Multiplatform support |
| Navigation | Voyager | Lightweight and Compose-friendly |
| Authentication | JWT | Stateless authentication |

---

# ⚠ Known Limitations

- EPUB CSS rendering not supported
- No SVG support
- No MathML
- No DRM support
- Last-write-wins sync strategy
- Desktop blur is simulated
- Android PdfRenderer doesn't support text selection

---

# 🚧 Roadmap

- [ ] Bookmarks
- [ ] Highlights
- [ ] Notes
- [ ] Search inside EPUB
- [ ] OPDS Catalog Support
- [ ] Reading Statistics
- [ ] Multiple Themes
- [ ] Audiobook Support
- [ ] Conflict Resolution
- [ ] FileKit Migration
- [ ] CI/CD Pipeline

---

# 🤝 Contributing

Contributions are welcome.

1. Fork the repository
2. Create a new branch

```bash
git checkout -b feature/my-feature
```

3. Commit changes

```bash
git commit -m "Add new feature"
```

4. Push

```bash
git push origin feature/my-feature
```

5. Open a Pull Request

---

# 📄 License

This project is licensed under the MIT License.

---

# 👨‍💻 Author

**Aditya Dumbre**

GitHub: https://github.com/aditya-dumbre

---

<p align="center">
⭐ If you found this project useful, consider giving it a star!
</p>
