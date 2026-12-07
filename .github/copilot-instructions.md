# GitHub Copilot Instructions — FokusCuy Android

## 1. Tech Stack & Build Environment
- **Language**: Kotlin (`2.2.10`), Jetpack Compose (Material 3, BOM `2026.02.01`), KSP (`2.2.10-2.0.2`).
- **Database**: Room SQLite (`2.7.2`), schema exported to `app/schemas/com.example.fokus_cuy.data.local.AppDatabase/2.json`.
- **Testing**: JUnit4, `kotlinx-coroutines-test`, Room in-memory + Robolectric (`4.14.1`).
- **JDK**: Use OpenJDK 27 (`JAVA_HOME=/usr/lib/jvm/java-27-openjdk`) if `JAVA_HOME` is not already configured.

### Mandatory Verification Command
Always run before claiming any task is complete:
```bash
JAVA_HOME=/usr/lib/jvm/java-27-openjdk ./gradlew compileDebugKotlin testDebugUnitTest assembleDebug
```

## 2. Architecture & Strict Conventions
- **Clean Architecture + Repository Pattern**:
  - `domain/model/*` & `domain/repository/*`: Pure Kotlin only. NEVER import `android.*` or `androidx.room.*`.
  - `data/local/*`: Room `@Entity`, `@Dao`, `AppDatabase`, and pure two-way mappers in `EntityMappers.kt`.
  - `data/repository/*`: Repository implementations using `AppDatabase`, `Clock`, and `withTransaction` where needed.
- **Manual Dependency Injection (No Hilt/Dagger)**:
  - Dependencies are wired in `FokusCuyApplication.kt` (`AppContainer` / `DefaultAppContainer`).
  - ViewModels use `ViewModelProvider.Factory` (`viewModelFactory { initializer { ... } }`) reading `FokusCuyApplication.container`.
- **Design System**:
  - Reuse tokens, modifiers, icons, and components from `com.example.fokus_cuy.core.designsystem.*` (`Vanilla`, `Sunburst`, `Espresso`, `PressableSurface`, `bounceClick`, `innerHighlight`, `entrance`) instead of duplicating colors/modifiers.
- **Database Safety**:
  - Never modify Room `@Entity` columns/indices without bumping `@Database(version = ...)` in `AppDatabase.kt` and providing an explicit `Migration`.
  - Keep SQLite queries SARGable (use epoch range comparisons instead of wrapping indexed columns in `date(...)`).
