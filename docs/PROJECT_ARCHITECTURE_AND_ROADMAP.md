# FokusCuy — Project Architecture & Roadmap

## 1. Ringkasan Aplikasi
**FokusCuy** adalah aplikasi produktivitas mahasiswa berbasis Android (Jetpack Compose + Room SQLite) dengan pendekatan *offline-first*:
- **Hari Ini (`HomeScreen`)**: Sapaan dinamis, streak harian, kalender mingguan, suntikan dopamin, progress menit fokus, tugas prioritas Q1, dan tambah tugas cepat.
- **Matriks Eisenhower (`MatriksScreen`)**: Pengelompokan tugas ke 4 kuadran (`Q1`–`Q4`), mode Grid 2x2 & Tab Kuadran, pindah kuadran, hapus, dan tambah tugas/impor PDF.
- **Sesi Fokus (`FokusScreen`)**: Timer Pomodoro (`FOKUS`, `KILAT`, `ISTIRAHAT`), pemilihan sub-tugas dari SQLite, pencatatan sesi selesai, serta **Parkir Pikiran** (*Distraction Dump*).
- **Statistik (`StatistikScreen`)**: Total jam fokus, langkah tuntas, streak konsistensi, grafik mingguan (Sen–Min), dan **Brankas Parkir Pikiran** (konversi catatan menjadi tugas di Matriks).

---

## 2. Struktur Direktori & File Utama

```text
app/src/main/java/com/example/fokus_cuy/
├── FokusCuyApplication.kt          # Manual DI Container (AppContainer) & DB bootstrap (Dispatchers.IO + runCatching)
├── MainActivity.kt                 # Single-Activity entry point memanggil AppNavHost()
├── navigation/
│   ├── AppDestination.kt           # Enum tab navigasi (TODAY, MATRIX, FOCUS, STATS)
│   └── AppNavHost.kt               # Crossfade SplashScreen -> HomeScreen
├── core/designsystem/              # Design tokens (Color, Dimens), Modifiers (bounceClick, entrance), Components, Icons
├── domain/
│   ├── StreakCalculator.kt         # Kalkulator streak hari fokus berturut-turut
│   ├── model/                      # Pure Kotlin models: Task, Subtask, FocusSession, DistractionNote, User, Enums
│   └── repository/                 # Contracts: TaskRepository, FocusSessionRepository, DistractionRepository, UserRepository
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt          # Room Database v2 (exportSchema = true)
│   │   ├── entity/                 # UserEntity, TaskEntity, SubtaskEntity, FocusSessionEntity, DistractionNoteEntity
│   │   ├── entity/relation/        # TaskWithSubtasks (@Relation)
│   │   ├── dao/                    # UserDao, TaskDao, SubtaskDao, FocusSessionDao, DistractionNoteDao
│   │   └── mapper/EntityMappers.kt # Pure 2-way mappers Entity <-> Domain
│   ├── repository/                 # Implementasi 4 Repository + batch subtask sync
│   └── seed/DebugDatabaseSeeder.kt # Seeder otomatis data awal pada build debug
├── feature/
│   ├── splash/                     # SplashScreen & SplashViewModel
│   ├── home/                       # HomeScreen, HomeViewModel, HomeUiState, & components (termasuk AddTaskBottomSheet)
│   ├── fokus/FokusViewModel.kt     # ViewModel penghubung FokusScreen.kt ke SQLite
│   ├── statistik/StatistikViewModel.kt # ViewModel penghubung StatistikScreen.kt ke SQLite
│   └── auth/LoginBottomSheet.kt    # BottomSheet Login Akun Mahasiswa (Offline-First)
├── ui/matriks/
│   ├── MatriksScreen.kt            # Halaman Matriks Eisenhower + BottomSheets (Compass, Profile, ImportPdf)
│   └── MatriksViewModel.kt         # ViewModel penghubung MatriksScreen ke SQLite
├── FokusScreen.kt                  # UI Timer Fokus & Parkir Pikiran + FokusContent wrapper
└── StatistikScreen.kt              # UI Statistik & Brankas Parkir Pikiran + StatistikContent wrapper
```

---

## 3. Skema Database (Room SQLite v2)
Lokasi schema JSON: `app/schemas/com.example.fokus_cuy.data.local.AppDatabase/2.json`

| Tabel | Relasi Utama | Keterangan |
| :--- | :--- | :--- |
| `users` | PK `id` | Profil pengguna (`GUEST`, `EMAIL`, `GOOGLE_CAMPUS`), target menit harian, preferensi sound FX. |
| `tasks` | FK `user_id -> users.id` (CASCADE) | Tugas utama dengan `quadrant` (`Q1`–`Q4`), `scheduled_date`, `source`, dan soft-delete (`deleted_at`). |
| `subtasks` | FK `task_id -> tasks.id` (CASCADE) | Checklist langkah sub-tugas beserta `pomodoro_estimate` (1..4). |
| `focus_sessions` | FK `user_id`, `task_id`, `subtask_id` | Riwayat sesi timer (`POMODORO`, `TWO_MINUTE`, `BREAK`) dan status (`RUNNING`, `COMPLETED`, dll.). |
| `distraction_notes` | FK `user_id`, `session_id` | Catatan **Parkir Pikiran** yang dapat di-resolve atau dikonversi ke `tasks`. |

---

## 4. Roadmap Pengembangan Berikutnya (Backlog)
1. **Google Sign-In Nyata (Credential Manager)**:
   - Tambahkan `androidx.credentials` + `googleid`.
   - Konfigurasikan `GOOGLE_WEB_CLIENT_ID` di `local.properties` dan daftarkan SHA-1 debug/release di Google Cloud Console.
   - Hubungkan hasil `GoogleIdTokenCredential` ke `UserRepository.upsertUser(...)` di `LoginBottomSheet.kt`.
2. **Integrasi EdLink (SEVIMA)**:
   - Membutuhkan `client_id`, `client_secret`, dan `redirect_uri` resmi dari kemitraan SEVIMA/IT kampus (OAuth 2.0 / SSO).
3. **Pomodoro Background Service & Ambient Sound**:
   - Tambahkan `ForegroundService` agar timer tetap berjalan saat layar mati/pindah aplikasi, serta pemutar audio untuk tombol Sound FX.
4. **AI PDF Task Breakdown Nyata**:
   - Hubungkan `ImportPdfBottomSheet` di `MatriksScreen.kt` dengan PDF text extractor + LLM API untuk memecah silabus/tugas PDF menjadi daftar `Subtask` otomatis.
