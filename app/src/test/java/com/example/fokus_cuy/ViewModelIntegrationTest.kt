package com.example.fokus_cuy

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.fokus_cuy.data.local.AppDatabase
import com.example.fokus_cuy.data.repository.DistractionRepositoryImpl
import com.example.fokus_cuy.data.repository.FocusSessionRepositoryImpl
import com.example.fokus_cuy.data.repository.TaskRepositoryImpl
import com.example.fokus_cuy.data.repository.UserRepositoryImpl
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.FocusMode
import com.example.fokus_cuy.domain.model.FocusSession
import com.example.fokus_cuy.domain.model.FocusStatus
import com.example.fokus_cuy.domain.model.Quadrant
import com.example.fokus_cuy.domain.model.User
import com.example.fokus_cuy.feature.fokus.FokusMode
import com.example.fokus_cuy.feature.fokus.FokusViewModel
import com.example.fokus_cuy.feature.home.HomeViewModel
import com.example.fokus_cuy.feature.statistik.StatistikViewModel
import com.example.fokus_cuy.feature.matriks.MatriksViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ViewModelIntegrationTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val fixedClock = Clock.fixed(
        Instant.parse("2026-12-10T08:00:00Z"),
        ZoneId.of("Asia/Jakarta")
    )

    private lateinit var database: AppDatabase
    private lateinit var taskRepo: TaskRepositoryImpl
    private lateinit var sessionRepo: FocusSessionRepositoryImpl
    private lateinit var distractionRepo: DistractionRepositoryImpl
    private lateinit var userRepo: UserRepositoryImpl

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .setTransactionExecutor { it.run() }
            .setQueryExecutor { it.run() }
            .build()

        taskRepo = TaskRepositoryImpl(database, fixedClock)
        sessionRepo = FocusSessionRepositoryImpl(database, fixedClock)
        distractionRepo = DistractionRepositoryImpl(database, fixedClock)
        userRepo = UserRepositoryImpl(database, fixedClock)
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `HomeViewModel creates task and reflects in uiState`() = runTest(testDispatcher) {
        userRepo.ensureLocalGuestUser()
        val vm = HomeViewModel(taskRepo, sessionRepo, userRepo, fixedClock)

        vm.createTask("Skripsi Bab 3", Quadrant.Q1, listOf("Tulis metodologi" to 2))

        val state = withTimeout(5_000) {
            vm.uiState.first { it.hasMainTask && it.mainTaskTitle == "Skripsi Bab 3" }
        }
        assertTrue(state.hasMainTask)
        assertEquals("Tulis metodologi", state.mainTaskNextStep)
    }

    @Test
    fun `MatriksViewModel saves, moves quadrant, deletes task, and manages login`() = runTest(testDispatcher) {
        userRepo.ensureLocalGuestUser()
        val vm = MatriksViewModel(taskRepo, distractionRepo, sessionRepo, userRepo, fixedClock)

        vm.saveNewTask("Basis Data", Quadrant.Q2, listOf("Buat ERD" to 2))
        var state = withTimeout(5_000) {
            vm.uiState.first { !it.isLoading && it.tasks.size == 1 }
        }
        assertEquals(Quadrant.Q2, state.tasks.first().quadrant)

        vm.moveTaskQuadrant(state.tasks.first(), Quadrant.Q1)
        state = withTimeout(5_000) {
            vm.uiState.first { it.tasks.firstOrNull()?.quadrant == Quadrant.Q1 }
        }
        assertEquals(Quadrant.Q1, state.tasks.first().quadrant)

        vm.loginStudent("Chand", "chand@kampus.ac.id", "Informatika", AuthProvider.GOOGLE_CAMPUS)
        state = withTimeout(5_000) {
            vm.uiState.first { it.currentUser?.name == "Chand" && it.tasks.isEmpty() }
        }
        assertEquals(AuthProvider.GOOGLE_CAMPUS, state.currentUser?.authProvider)
        assertTrue("Data mode tamu tidak boleh terbawa ke akun baru", state.tasks.isEmpty())

        vm.saveNewTask("Tugas Khusus Chand", Quadrant.Q1, listOf("Langkah A" to 1))
        state = withTimeout(5_000) {
            vm.uiState.first { it.tasks.size == 1 && it.tasks.first().title == "Tugas Khusus Chand" }
        }

        vm.logoutToGuest()
        state = withTimeout(5_000) {
            vm.uiState.first { it.currentUser?.authProvider == AuthProvider.GUEST && it.tasks.firstOrNull()?.title == "Basis Data" }
        }
        assertEquals("Sobat Fokus", state.currentUser?.name)
        assertEquals(1, state.tasks.size)
        assertEquals("Basis Data", state.tasks.first().title)

        vm.deleteTask(state.tasks.first())
        state = withTimeout(5_000) {
            vm.uiState.first { it.tasks.isEmpty() }
        }
        assertTrue(state.tasks.isEmpty())
    }

    @Test
    fun `FokusViewModel and StatistikViewModel sync sessions and parked thoughts end-to-end`() = runTest(testDispatcher) {
        userRepo.ensureLocalGuestUser()
        val matriksVm = MatriksViewModel(taskRepo, distractionRepo, sessionRepo, userRepo, fixedClock)
        val fokusVm = FokusViewModel(taskRepo, sessionRepo, distractionRepo, userRepo, fixedClock)
        val statsVm = StatistikViewModel(taskRepo, sessionRepo, distractionRepo, userRepo, fixedClock)

        val initialStats = statsVm.uiState.first()
        assertEquals(0.0, initialStats.totalFocusHours, 0.01)
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0), initialStats.weeklyMinutes)

        matriksVm.saveNewTask("Tugas Akhir", Quadrant.Q1, listOf("Implementasi DAO" to 1))
        val fokusState = withTimeout(5_000) {
            fokusVm.uiState.first { it.taskGroups.isNotEmpty() }
        }

        fokusVm.recordSessionCompleted(
            FokusMode.FOKUS,
            1800,
            fokusState.initialSelectedStepId,
            markStepDone = true
        )
        fokusVm.saveParkedThought("Beli kopi nanti sore")

        val stats = withTimeout(5_000) {
            statsVm.uiState.first { it.totalFocusHours >= 0.5 && it.parkedNotes.size == 1 && it.completedStepsCount == 1 }
        }
        assertEquals(0.5, stats.totalFocusHours, 0.01)
        assertEquals(1, stats.completedStepsCount)
        assertEquals(1, stats.streakDays)

        statsVm.convertNoteToTask(stats.parkedNotes.first().id, "Q4")
        val updatedStats = withTimeout(5_000) {
            statsVm.uiState.first { it.parkedNotes.isEmpty() }
        }
        assertTrue(updatedStats.parkedNotes.isEmpty())

        val updatedMatriks = withTimeout(5_000) {
            matriksVm.uiState.first { it.tasks.size == 2 }
        }
        assertEquals(2, updatedMatriks.tasks.size)
    }

    @Test
    fun `tasks, charts, streak, and parked notes remain completely isolated per account`() = runTest(testDispatcher) {
        userRepo.ensureLocalGuestUser()
        val homeVm = HomeViewModel(taskRepo, sessionRepo, userRepo, fixedClock)
        val matriksVm = MatriksViewModel(taskRepo, distractionRepo, sessionRepo, userRepo, fixedClock)
        val fokusVm = FokusViewModel(taskRepo, sessionRepo, distractionRepo, userRepo, fixedClock)
        val statsVm = StatistikViewModel(taskRepo, sessionRepo, distractionRepo, userRepo, fixedClock)

        // 1. Akun A login & membuat data spesifik (tugas, sesi fokus 30m, parkir pikiran)
        homeVm.loginStudent("Akun A", "akuna@kampus.ac.id", "Teknik Informatika", AuthProvider.GOOGLE_CAMPUS)
        withTimeout(5_000) {
            homeVm.uiState.first { it.currentUser?.email == "akuna@kampus.ac.id" }
        }
        homeVm.createTask("Tugas Eksklusif Akun A", Quadrant.Q1, listOf("Langkah Akun A" to 2))
        val fokusA = withTimeout(5_000) {
            fokusVm.uiState.first { it.taskGroups.any { g -> g.title == "Tugas Eksklusif Akun A" } }
        }
        fokusVm.recordSessionCompleted(
            mode = FokusMode.FOKUS,
            durationSec = 1800,
            selectedStepId = fokusA.initialSelectedStepId,
            markStepDone = true
        )
        fokusVm.saveParkedThought("Catatan rahasia Akun A")

        val statsA = withTimeout(5_000) {
            statsVm.uiState.first {
                it.currentUser?.email == "akuna@kampus.ac.id" &&
                    it.weeklyTotalMinutes == 30 &&
                    it.completedStepsCount == 1 &&
                    it.parkedNotes.size == 1
            }
        }
        assertEquals(listOf(0, 0, 0, 30, 0, 0, 0), statsA.weeklyMinutes) // Kamis 2026-12-10
        assertEquals(1, statsA.streakDays)

        // 2. Ganti ke Akun B: seluruh tugas, grafik, langkah, streak, & catatan harus kosong (0)
        homeVm.loginStudent("Akun B", "akunb@kampus.ac.id", "Sistem Informasi", AuthProvider.GOOGLE_CAMPUS)
        val homeB = withTimeout(5_000) {
            homeVm.uiState.first { it.currentUser?.email == "akunb@kampus.ac.id" && !it.hasMainTask }
        }
        assertEquals(0, homeB.weeklyFocusMinutes)
        val matriksB = withTimeout(5_000) {
            matriksVm.uiState.first { it.currentUser?.email == "akunb@kampus.ac.id" && it.tasks.isEmpty() }
        }
        assertTrue(matriksB.tasks.isEmpty())
        val fokusB = withTimeout(5_000) {
            fokusVm.uiState.first { it.currentUser?.email == "akunb@kampus.ac.id" && it.taskGroups.isEmpty() }
        }
        assertTrue(fokusB.taskGroups.isEmpty())
        val statsB = withTimeout(5_000) {
            statsVm.uiState.first { it.currentUser?.email == "akunb@kampus.ac.id" && it.weeklyTotalMinutes == 0 }
        }
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0), statsB.weeklyMinutes)
        assertEquals(0, statsB.completedStepsCount)
        assertEquals(0, statsB.streakDays)
        assertTrue(statsB.parkedNotes.isEmpty())

        // 3. Akun B mencatat tugas & sesi 60 menit: data Akun A tidak terpengaruh
        homeVm.createTask("Tugas Eksklusif Akun B", Quadrant.Q2, listOf("Langkah Akun B" to 1))
        val fokusBWithTask = withTimeout(5_000) {
            fokusVm.uiState.first { it.taskGroups.any { g -> g.title == "Tugas Eksklusif Akun B" } }
        }
        fokusVm.recordSessionCompleted(
            mode = FokusMode.FOKUS,
            durationSec = 3600,
            selectedStepId = fokusBWithTask.initialSelectedStepId,
            markStepDone = false
        )
        val statsBUpdated = withTimeout(5_000) {
            statsVm.uiState.first { it.weeklyTotalMinutes == 60 }
        }
        assertEquals(listOf(0, 0, 0, 60, 0, 0, 0), statsBUpdated.weeklyMinutes)

        // 4. Kembali login Akun A: data Akun A utuh kembali dan terpisah dari Akun B
        homeVm.loginStudent("Akun A", "akuna@kampus.ac.id", "Teknik Informatika", AuthProvider.GOOGLE_CAMPUS)
        val statsARestored = withTimeout(5_000) {
            statsVm.uiState.first { it.currentUser?.email == "akuna@kampus.ac.id" && it.weeklyTotalMinutes == 30 }
        }
        assertEquals(listOf(0, 0, 0, 30, 0, 0, 0), statsARestored.weeklyMinutes)
        assertEquals(1, statsARestored.parkedNotes.size)
        assertEquals("Catatan rahasia Akun A", statsARestored.parkedNotes.first().content)
    }

    @Test
    fun `StatistikViewModel navigates previous weeks and enforces user registration month bounds`() = runTest(testDispatcher) {
        val novJoinMillis = LocalDate.of(2026, 11, 5)
            .atStartOfDay(ZoneId.of("Asia/Jakarta"))
            .toInstant()
            .toEpochMilli()
        val user = User(
            id = "user_hist",
            name = "Nadia",
            email = "nadia@kampus.ac.id",
            authProvider = AuthProvider.GOOGLE_CAMPUS,
            createdAt = novJoinMillis
        )
        userRepo.upsertUser(user)

        // Seed 45m focus session in November 2026 (2026-11-18, Wednesday -> index 2)
        val nov18Start = LocalDate.of(2026, 11, 18)
            .atTime(10, 0)
            .atZone(ZoneId.of("Asia/Jakarta"))
            .toInstant()
            .toEpochMilli()
        sessionRepo.startSession(
            FocusSession(
                id = "sess_nov18",
                userId = "user_hist",
                mode = FocusMode.POMODORO,
                plannedDurationSec = 2700,
                actualDurationSec = 2700,
                status = FocusStatus.COMPLETED,
                startedAt = nov18Start,
                endedAt = nov18Start + 2700_000L,
                createdAt = nov18Start
            )
        )

        val statsVm = StatistikViewModel(taskRepo, sessionRepo, distractionRepo, userRepo, fixedClock)
        val currentWeekState = withTimeout(5_000) {
            statsVm.uiState.first { it.currentUser?.id == "user_hist" && it.isViewingCurrentWeek }
        }
        assertEquals("2026-11-01", currentWeekState.minDate)
        assertEquals(0, currentWeekState.weeklyTotalMinutes)
        assertTrue(currentWeekState.canShiftPrevWeek)
        assertFalse(currentWeekState.canShiftNextWeek)

        // Jump to 2026-11-18 via DatePicker -> November session appears in Wednesday (index 2)
        statsVm.selectDate(LocalDate.of(2026, 11, 18))
        val novState = withTimeout(5_000) {
            statsVm.uiState.first { !it.isViewingCurrentWeek && it.weeklyTotalMinutes == 45 }
        }
        assertEquals(listOf(0, 0, 45, 0, 0, 0, 0), novState.weeklyMinutes)
        assertEquals(2, novState.todayIndex) // Highlights most productive day when viewing history
        assertTrue(novState.canShiftNextWeek)

        // Attempting to pick October 2026 clamps to 2026-11-01 (week 2026-10-26..2026-11-01)
        statsVm.selectDate(LocalDate.of(2026, 10, 10))
        val clampedState = withTimeout(5_000) {
            statsVm.uiState.first { it.selectedDate == "2026-11-01" }
        }
        assertFalse(clampedState.canShiftPrevWeek)

        // Jump back to current week
        statsVm.jumpToCurrentWeek()
        val backHome = withTimeout(5_000) {
            statsVm.uiState.first { it.isViewingCurrentWeek }
        }
        assertEquals(0, backHome.weeklyTotalMinutes)

        // Navigating to history week then logging out resets StatistikViewModel back to current week
        statsVm.selectDate(LocalDate.of(2026, 11, 18))
        withTimeout(5_000) {
            statsVm.uiState.first { !it.isViewingCurrentWeek }
        }
        statsVm.logoutToGuest()
        val guestWeekState = withTimeout(5_000) {
            statsVm.uiState.first { it.currentUser?.authProvider == AuthProvider.GUEST && it.isViewingCurrentWeek }
        }
        assertTrue(guestWeekState.isViewingCurrentWeek)
    }
}
