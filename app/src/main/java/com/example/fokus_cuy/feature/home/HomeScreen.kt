package com.example.fokus_cuy.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fokus_cuy.core.designsystem.component.PillBadge
import com.example.fokus_cuy.core.designsystem.modifier.bounceClick
import com.example.fokus_cuy.core.designsystem.modifier.entrance
import com.example.fokus_cuy.core.designsystem.theme.Dimens
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Q1Accent
import com.example.fokus_cuy.core.designsystem.theme.Q1Bg
import com.example.fokus_cuy.core.designsystem.theme.Q1Border
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import com.example.fokus_cuy.feature.fokus.FokusContent
import com.example.fokus_cuy.feature.statistik.StatistikContent
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.fokus_cuy.core.designsystem.component.FaqBottomSheet
import com.example.fokus_cuy.core.designsystem.component.SyncDateOnResumeEffect
import com.example.fokus_cuy.core.designsystem.component.UpdateAvailableDialog
import com.example.fokus_cuy.data.remote.AppUpdateInfo
import com.example.fokus_cuy.data.remote.AppUpdateManager
import kotlinx.coroutines.launch
import com.example.fokus_cuy.feature.auth.AccountProfileBottomSheet
import com.example.fokus_cuy.feature.auth.LoginBottomSheet
import com.example.fokus_cuy.feature.home.component.BottomNavBar
import com.example.fokus_cuy.feature.home.component.DopamineQuoteCard
import com.example.fokus_cuy.feature.home.component.FocusProgressCard
import com.example.fokus_cuy.feature.home.component.HomeHeader
import com.example.fokus_cuy.feature.home.component.MainTaskCard
import com.example.fokus_cuy.feature.home.component.NewTaskFab
import com.example.fokus_cuy.feature.home.component.WeekCalendarCard
import com.example.fokus_cuy.navigation.AppDestination
import com.example.fokus_cuy.feature.matriks.ImportPdfBottomSheet
import com.example.fokus_cuy.feature.matriks.MatriksScreen
import com.example.fokus_cuy.feature.matriks.toDomainQuadrant

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentDestination by remember { mutableStateOf(AppDestination.TODAY) }
    var showAddTaskSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showLoginSheet by remember { mutableStateOf(false) }
    var showFaqSheet by remember { mutableStateOf(false) }
    var preferredFocusTaskId by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0) }
    var updateError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    SyncDateOnResumeEffect(onSync = viewModel::syncCurrentDateTime)
    LaunchedEffect(Unit) {
        AppUpdateManager.checkForUpdate().onSuccess { info ->
            if (info != null) availableUpdate = info
        }
        while (true) {
            kotlinx.coroutines.delay(60_000L)
            viewModel.syncCurrentDateTime()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Vanilla, // Latar belakang kanvas utama #FFFDF2 (Section 2.1)
        bottomBar = {
            BottomNavBar(
                selectedDestination = currentDestination,
                onDestinationSelected = { currentDestination = it }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentDestination == AppDestination.TODAY,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.85f, animationSpec = tween(220)),
                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.85f, animationSpec = tween(150))
            ) {
                NewTaskFab(onClick = { showAddTaskSheet = true })
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentDestination,
            animationSpec = tween(220),
            label = "tabContent"
        ) { destination ->
            when (destination) {
                AppDestination.TODAY -> TodayContent(
                    uiState = uiState,
                    onDaySelected = viewModel::selectDay,
                    onShiftWeek = viewModel::shiftWeek,
                    onDatePicked = viewModel::selectDate,
                    onJumpToToday = viewModel::jumpToToday,
                    onNextQuote = viewModel::nextQuote,
                    onToggleMainTask = viewModel::toggleMainTask,
                    onAddTaskClick = { showAddTaskSheet = true },
                    onStartFocus = {
                        preferredFocusTaskId = uiState.mainTaskId
                        currentDestination = AppDestination.FOCUS
                    },
                    onOpenLogin = { showProfileSheet = true },
                    onOpenFaq = { showFaqSheet = true },
                    modifier = Modifier.padding(innerPadding)
                )
                AppDestination.MATRIX -> MatriksScreen(
                    onStartFocusTask = { task ->
                        preferredFocusTaskId = task.id
                        currentDestination = AppDestination.FOCUS
                    },
                    onOpenProfile = { showProfileSheet = true },
                    onOpenFaq = { showFaqSheet = true },
                    modifier = Modifier.padding(innerPadding)
                )
                AppDestination.FOCUS -> FokusContent(
                    preferredTaskId = preferredFocusTaskId,
                    onNavigateToStats = { currentDestination = AppDestination.STATS },
                    onOpenProfile = { showProfileSheet = true },
                    onOpenFaq = { showFaqSheet = true },
                    modifier = Modifier.padding(innerPadding)
                )
                AppDestination.STATS -> StatistikContent(
                    onOpenProfile = { showProfileSheet = true },
                    onOpenFaq = { showFaqSheet = true },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showAddTaskSheet) {
        ImportPdfBottomSheet(
            onDismissRequest = { showAddTaskSheet = false },
            onSaveTask = { title, quadrant, subtasks, source ->
                viewModel.createTask(
                    title = title,
                    quadrant = quadrant.toDomainQuadrant(),
                    subtasks = subtasks,
                    source = source
                )
                showAddTaskSheet = false
            }
        )
    }

    if (showProfileSheet) {
        AccountProfileBottomSheet(
            currentUser = uiState.currentUser,
            streakDays = uiState.streakDays,
            weeklyFocusMinutes = uiState.weeklyFocusMinutes,
            onDismissRequest = { showProfileSheet = false },
            onOpenLogin = { showLoginSheet = true },
            onLogout = {
                preferredFocusTaskId = null
                viewModel.logoutToGuest()
            },
            onCheckUpdate = {
                coroutineScope.launch {
                    AppUpdateManager.checkForUpdate()
                        .onSuccess { info ->
                            if (info != null) {
                                updateError = null
                                availableUpdate = info
                            } else {
                                Toast.makeText(context, "Aplikasi sudah versi terbaru.", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .onFailure {
                            Toast.makeText(context, "Gagal mengecek pembaruan. Periksa koneksi internet.", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        )
    }

    if (showLoginSheet) {
        LoginBottomSheet(
            currentUser = uiState.currentUser,
            onDismissRequest = { showLoginSheet = false },
            onLoginSuccess = { name, email, campus, provider, avatar ->
                preferredFocusTaskId = null
                viewModel.loginStudent(name, email, campus, provider, avatar)
            },
            onLogout = {
                preferredFocusTaskId = null
                viewModel.logoutToGuest()
            }
        )
    }

    if (showFaqSheet) {
        FaqBottomSheet(
            onDismissRequest = { showFaqSheet = false }
        )
    }

    val pendingUpdate = availableUpdate
    if (pendingUpdate != null) {
        UpdateAvailableDialog(
            updateInfo = pendingUpdate,
            isDownloading = isDownloadingUpdate,
            downloadProgress = downloadProgress,
            errorMessage = updateError,
            onDismiss = { availableUpdate = null },
            onInstallClick = {
                isDownloadingUpdate = true
                downloadProgress = 0
                updateError = null
                coroutineScope.launch {
                    AppUpdateManager.downloadAndInstall(context, pendingUpdate) { pct ->
                        downloadProgress = pct
                    }.onSuccess {
                        isDownloadingUpdate = false
                        availableUpdate = null
                    }.onFailure { err ->
                        isDownloadingUpdate = false
                        updateError = err.message ?: "Gagal mengunduh pembaruan."
                    }
                }
            }
        )
    }
}

@Composable
fun TodayContent(
    uiState: HomeUiState,
    onDaySelected: (Int) -> Unit,
    onNextQuote: () -> Unit,
    onToggleMainTask: () -> Unit,
    onShiftWeek: (Long) -> Unit = {},
    onDatePicked: (LocalDate) -> Unit = {},
    onJumpToToday: () -> Unit = {},
    onAddTaskClick: () -> Unit = {},
    onStartFocus: () -> Unit = {},
    onOpenLogin: () -> Unit = {},
    onOpenFaq: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // 1. Header & Sapaan Dinamis
        HomeHeader(
            greetingTitle = uiState.greetingTitle,
            streakDays = uiState.streakDays,
            userName = uiState.userName,
            onAvatarClick = onOpenLogin,
            onCompassClick = onOpenFaq
        )

        HorizontalDivider(
            color = WarmBorder,
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenHorizontalPadding)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // 2. Kalender Mingguan
            WeekCalendarCard(
                weekDays = uiState.weekDays,
                selectedDayIndex = uiState.selectedDayIndex,
                onDaySelected = onDaySelected,
                monthYearLabel = uiState.selectedMonthYearLabel,
                selectedDateIso = uiState.selectedDate,
                todayDateIso = uiState.todayDate,
                dateStatusLabel = uiState.selectedDateStatusLabel,
                minDateIso = uiState.minDate,
                canShiftPrevWeek = uiState.canShiftPrevWeek,
                isViewingToday = uiState.isViewingToday,
                onShiftWeek = onShiftWeek,
                onDatePicked = onDatePicked,
                onJumpToToday = onJumpToToday
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Suntikan Dopamin
            DopamineQuoteCard(
                quote = uiState.currentQuote,
                quoteIndex = uiState.quoteIndex,
                onNextQuote = onNextQuote
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Progres Fokus (Momentum Bar Adaptif)
            val progressTitle = if (uiState.isViewingToday) {
                "Progres Fokus Hari Ini"
            } else {
                "Progres ${uiState.selectedDateShortLabel}"
            }
            FocusProgressCard(
                progressValue = uiState.progress,
                completedSteps = uiState.completedSteps,
                totalSteps = uiState.totalSteps,
                motivationText = uiState.progressMotivationText,
                title = progressTitle
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 5. Section Header Fokus Utama
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(4),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (uiState.isViewingToday) {
                            "Fokus Utama Hari Ini"
                        } else {
                            "Fokus Utama ${uiState.selectedDateShortLabel}"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    PillBadge(
                        text = "Prioritas Q1",
                        bg = Q1Bg,
                        borderColor = Q1Border,
                        textColor = Q1Accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Kartu Tugas Utama (Kuadran 1)
            MainTaskCard(
                isChecked = uiState.isMainTaskChecked,
                title = uiState.mainTaskTitle,
                nextStep = uiState.mainTaskNextStep,
                onToggleCheck = {
                    if (uiState.hasMainTask) onToggleMainTask() else onAddTaskClick()
                },
                onPlayClick = onStartFocus,
                hasTask = uiState.hasMainTask,
                completedSteps = uiState.mainTaskCompletedSteps,
                totalSteps = uiState.mainTaskTotalSteps,
                pomodoroCount = uiState.mainTaskPomodoroCount,
                quadrant = uiState.mainTaskQuadrant,
                source = uiState.mainTaskSource
            )

            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}
