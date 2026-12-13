# FokusCuy (Android App)

Aplikasi produktivitas mahasiswa untuk perencanaan tugas harian, prioritisasi Matriks Eisenhower (Q1–Q4), pemecahan tugas/PDF berbasis AI Gemini, sesi fokus (Pomodoro & Aturan 2 Menit + Parkir Pikiran), serta analitik mingguan yang dibangun dengan **Kotlin**, **Jetpack Compose (Material 3)**, dan **Room SQLite** (*Offline-First* & *Multi-Account Isolated*).

---

## Fitur Utama

1. **Hari Ini (`HomeScreen`)**
   - Kalender mingguan interaktif + navigasi riwayat minggu (`‹` / `›`), *DatePicker* bulan & tahun, tombol kembali ke **Hari Ini**, serta pembatasan rentang riwayat sesuai bulan pertama kali akun terdaftar (`User.createdAt`).
   - Sinkronisasi otomatis pergantian hari/jam dan status tanggal aktif (`Hari Ini` / `Riwayat` / `Terjadwal`).
   - Kartu motivasi harian (*Suntikan Dopamin*), bar progres langkah kerja, dan kartu **Fokus Utama**.
   - Tombol `+` untuk menambah tugas manual multi-langkah maupun memecah modul PDF melalui **Google Gemini AI**.
2. **Matriks (`MatriksScreen`)**
   - Tampilan **Grid 2×2** dan **Tab Kuadran** (Q1–Q4), pindah kuadran, centang selesai, hapus, dan tombol **Mulai Fokus (`▶`)** yang langsung membuka tab Fokus pada tugas terpilih.
3. **Sesi Fokus (`FokusScreen`)**
   - Pemilih langkah kerja aktif per akun, mode **Fokus (25m)**, **Kilat (2m)**, dan **Istirahat (5m)**, serta **Parkir Pikiran** untuk mencatat distraksi tanpa memutus timer.
4. **Statistik (`StatistikScreen`)**
   - Ringkasan fokus periode, langkah tuntas, streak harian, **Grafik Jam Fokus** dengan navigasi riwayat minggu/bulan/tahun, dan **Brankas Parkir Pikiran** (konversi catatan menjadi tugas atau hapus).
5. **Akun Terpadu & Isolasi Data Multi-Akun**
   - Mendukung **Mode Tamu (Offline)**, **Google Sign-In (Credential Manager)**, dan profil mahasiswa lokal.
   - Seluruh tugas, jadwal, sesi fokus, streak, grafik statistik, dan catatan parkir pikiran terisolasi per akun di Room SQLite.
   - Profil akun terpadu (`AccountProfileBottomSheet`) dan bantuan interaktif (`FaqBottomSheet`) konsisten di seluruh 4 tab.

---

## Tech Stack & Spesifikasi

- **Bahasa**: Kotlin `2.2.10`
- **UI Toolkit**: Jetpack Compose + Material 3 (Compose BOM `2026.02.01`)
- **Database Lokal**: SQLite via Android Jetpack Room `2.7.2` (`fokus_cuy.db`, `version = 3`, WAL mode, migrasi eksplisit `MIGRATION_2_3`, KSP code generation)
- **AI Breakdown**: Google Gemini API (`gemini-3.5-flash-lite`) via `HttpURLConnection` dengan header `x-goog-api-key` dan *bounded stream* PDF maks. 4 MB
- **Autentikasi**: Android Credential Manager + Google Identity (`androidx.credentials`, `googleid`)
- **Asynchronous**: Kotlin Coroutines `1.10.1` & Reactive `Flow` / `StateFlow`
- **Build System**: Gradle `9.6.0` + Android Gradle Plugin `9.4.1`
- **SDK**: Min SDK `24` (Android 7.0) | Target SDK `37`

---

## Prasyarat Sistem

1. **Android Studio** versi terbaru (Meerkat / Narwhal atau lebih baru).
2. **JDK**: Java 17 / Java 21+ (terkonfigurasi di `Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK`).
3. **Android SDK Platform 34–37** dan Android Build Tools melalui SDK Manager.

---

## Langkah Setup Proyek

### 1. Clone Repositori
```bash
git clone <URL_REPOSITORY>
cd FokusCuy
git checkout dev
```

### 2. Konfigurasi `local.properties`
Tambahkan SDK path dan kredensial opsional pada file `local.properties` di root proyek (file ini diabaikan oleh Git):
```properties
sdk.dir=/home/<username>/Android/Sdk

# Opsional: untuk login Google Sign-In
GOOGLE_WEB_CLIENT_ID=<your-web-client-id>.apps.googleusercontent.com

# Opsional: untuk fitur Pecah Tugas & PDF dengan Gemini AI
GEMINI_API_KEY=<your-gemini-api-key>
```
> Jika `GOOGLE_WEB_CLIENT_ID` atau `GEMINI_API_KEY` belum diisi, aplikasi tetap berjalan normal menggunakan Mode Tamu / profil lokal dan input tugas manual.

### 3. Sync & Jalankan
- Di Android Studio: klik **Sync Project with Gradle Files**, pilih target emulator/perangkat, lalu tekan **Run** (`Shift + F10`).
- Lewat terminal (CLI):
  ```bash
  # Kompilasi Kotlin & generate Room schema/DAO
  ./gradlew compileDebugKotlin

  # Jalankan unit test & integrasi Room (Robolectric)
  ./gradlew testDebugUnitTest

  # Build APK Debug
  ./gradlew assembleDebug

  # Cek kompilasi Release
  ./gradlew compileReleaseKotlin
  ```
  Output APK debug berada di `app/build/outputs/apk/debug/app-debug.apk`.

---

## Struktur Arsitektur

```text
app/src/main/java/com/example/fokus_cuy/
├── FokusCuyApplication.kt           # Manual DI container (AppContainer) & bootstrap guest seed
├── MainActivity.kt                  # Entry point activity
├── FokusScreen.kt                   # Tab Sesi Fokus & timer Pomodoro/Kilat/Istirahat
├── StatistikScreen.kt               # Tab Statistik, grafik mingguan historis, & Brankas Pikiran
├── navigation/
│   └── AppDestination.kt            # Definisi 4 tab utama (TODAY, MATRIX, FOCUS, STATS)
├── core/designsystem/               # Tema Sunlight, modifier, FokusTopBar, FaqBottomSheet, BoundedDatePickerDialog
├── domain/                          # Model domain murni, StreakCalculator, & kontrak repository
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt           # Room DB v3 (WAL, MIGRATION_2_3)
│   │   ├── dao/                     # UserDao, TaskDao, SubtaskDao, FocusSessionDao, DistractionNoteDao
│   │   ├── entity/                  # Tabel SQLite + composite index equality-first
│   │   └── mapper/                  # Pemetaan Entity <-> Domain
│   ├── remote/
│   │   ├── GeminiTaskBreakdownService.kt  # Integrasi Gemini API (header key & bounded PDF stream)
│   │   └── AiBreakdownParser.kt     # Parser JSON subtask & estimasi sesi
│   ├── repository/                  # Implementasi repository Room & transaksi idempotent
│   └── seed/
│       └── DebugDatabaseSeeder.kt   # Seeder demo khusus Mode Tamu pada build debug
├── feature/
│   ├── auth/                        # GoogleAuthHelper, AccountProfileBottomSheet, LoginBottomSheet
│   ├── home/                        # HomeScreen, HomeViewModel, HomeUiState, & komponen Hari Ini
│   ├── fokus/                       # FokusViewModel & FokusUiState
│   └── statistik/                   # StatistikViewModel & StatistikUiState
└── ui/matriks/                      # MatriksScreen, MatriksViewModel, & ImportPdfBottomSheet
```

---

## Database & Skema (`fokus_cuy.db`)

- **Versi aktif**: `3` (skema JSON tersimpan di `app/schemas/com.example.fokus_cuy.data.local.AppDatabase/3.json`).
- **Tabel**: `users`, `tasks`, `subtasks`, `focus_sessions`, dan `distraction_notes`.
- **Optimasi & Keamanan**:
  - Mode *Write-Ahead Logging* (`WRITE_AHEAD_LOGGING`) dan migrasi eksplisit `MIGRATION_2_3` tanpa kehilangan data pengguna.
  - Indeks komposit *equality-first* (`user_id`, `deleted_at`, kolom filter/sort) untuk daftar tugas, filter tanggal/kuadran, subtask, sesi fokus, dan pengguna aktif.
  - `android:allowBackup="false"` di `AndroidManifest.xml` untuk mencegah eksposur database lokal melalui backup tidak terenkripsi.
