package com.example.fokus_cuy.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.fokus_cuy.BuildConfig
import com.example.fokus_cuy.core.designsystem.component.PressableSurface
import com.example.fokus_cuy.core.designsystem.theme.Custard
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Q1Accent
import com.example.fokus_cuy.core.designsystem.theme.Q1Border
import com.example.fokus_cuy.core.designsystem.theme.Q3Accent
import com.example.fokus_cuy.core.designsystem.theme.Q3Bg
import com.example.fokus_cuy.core.designsystem.theme.Q3Border
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import com.example.fokus_cuy.core.designsystem.theme.WarmWhite
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.User
import java.util.Locale

/**
 * BottomSheet Profil Pengguna Terpadu untuk seluruh tab (Hari Ini, Matriks, Fokus, Statistik).
 * Menampilkan data identitas asli, status akun, streak, dan total fokus minggu ini dari Room DB.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountProfileBottomSheet(
    currentUser: User?,
    streakDays: Int,
    weeklyFocusMinutes: Int,
    onDismissRequest: () -> Unit,
    onOpenLogin: () -> Unit,
    onLogout: () -> Unit,
    onCheckUpdate: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }
    val isGuest = currentUser == null || currentUser.authProvider == AuthProvider.GUEST
    val displayName = currentUser?.name?.takeIf { it.isNotBlank() } ?: "Sobat Fokus"
    val initials = buildUserInitials(displayName)
    val displayEmail = currentUser?.email?.takeIf { it.isNotBlank() } ?: "Mode Tamu (Offline)"
    val displayCampus = currentUser?.campus?.takeIf { it.isNotBlank() }
        ?: if (isGuest) "Masuk untuk simpan profil & sinkronisasi" else "Kampus / Fakultas belum diisi"
    val weeklyFocusLabel = formatWeeklyFocus(weeklyFocusMinutes)

    val badgeText = when (currentUser?.authProvider) {
        AuthProvider.GOOGLE_CAMPUS -> "Akun Google"
        AuthProvider.EMAIL -> "Mahasiswa"
        AuthProvider.GUEST, null -> "Mode Tamu"
    }
    val badgeBg = if (isGuest) Custard else Q3Bg
    val badgeBorder = if (isGuest) YellowBorder else Q3Border
    val badgeColor = if (isGuest) Espresso else Q3Accent

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Vanilla,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profil Pengguna",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Espresso
                )
                PressableSurface(
                    onClick = onDismissRequest,
                    color = WarmWhite,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, WarmBorder),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "✕",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Umber
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Kartu Identitas Akun Aktif
            Surface(
                color = WarmWhite,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, WarmBorder),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Sunburst,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, YellowBorder),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Espresso
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Espresso
                            )
                            Surface(
                                color = badgeBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, badgeBorder)
                            ) {
                                Text(
                                    text = badgeText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "✉ $displayEmail",
                            fontSize = 12.sp,
                            color = Umber
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "🎓 $displayCampus",
                            fontSize = 12.sp,
                            color = Umber
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2 Kartu Statistik Asli dari DB
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    emoji = "🔥",
                    value = "$streakDays Hari",
                    label = "STREAK BERTURUT",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    emoji = "⏱",
                    value = weeklyFocusLabel,
                    label = "FOKUS MINGGU INI",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PressableSurface(
                onClick = {
                    onDismissRequest()
                    onOpenLogin()
                },
                color = if (isGuest) Sunburst else WarmWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, if (isGuest) YellowBorder else WarmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 13.dp)
                ) {
                    Text(
                        text = if (isGuest) "Masuk / Daftar Akun Mahasiswa" else "Edit Profil / Ganti Akun",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                }
            }

            if (!isGuest) {
                Spacer(modifier = Modifier.height(10.dp))

                PressableSurface(
                    onClick = {
                        if (!isLoggingOut) showLogoutConfirm = true
                    },
                    color = WarmWhite,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Q1Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "Keluar ke Mode Tamu",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Q1Accent
                        )
                    }
                }
            }

            if (onCheckUpdate != null) {
                Spacer(modifier = Modifier.height(10.dp))

                PressableSurface(
                    onClick = {
                        onDismissRequest()
                        onCheckUpdate()
                    },
                    color = WarmWhite,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, WarmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 11.dp)
                    ) {
                        Text(
                            text = "Cek Pembaruan Aplikasi (v${BuildConfig.VERSION_NAME})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Umber
                        )
                    }
                }
            }
        }
    }

    if (showLogoutConfirm) {
        LogoutConfirmDialog(
            isLoggingOut = isLoggingOut,
            onDismiss = { showLogoutConfirm = false },
            onConfirm = {
                isLoggingOut = true
                coroutineScope.launch {
                    GoogleAuthHelper.signOut(context)
                    onLogout()
                    isLoggingOut = false
                    showLogoutConfirm = false
                    onDismissRequest()
                }
            }
        )
    }
}

@Composable
internal fun LogoutConfirmDialog(
    isLoggingOut: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoggingOut) onDismiss() },
        containerColor = Vanilla,
        title = {
            Text(
                text = "Keluar ke Mode Tamu?",
                fontWeight = FontWeight.Bold,
                color = Espresso
            )
        },
        text = {
            Text(
                text = "Data tugas, sesi fokus, dan statistik akun ini tetap tersimpan aman di perangkat.",
                color = Umber
            )
        },
        confirmButton = {
            TextButton(
                enabled = !isLoggingOut,
                onClick = onConfirm
            ) {
                Text(
                    text = if (isLoggingOut) "Keluar..." else "Keluar",
                    fontWeight = FontWeight.Bold,
                    color = Q1Accent
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isLoggingOut,
                onClick = onDismiss
            ) {
                Text("Batal", color = Umber)
            }
        }
    )
}

@Composable
private fun ProfileStatCard(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WarmWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, WarmBorder),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Custard,
                shape = CircleShape,
                border = BorderStroke(1.dp, Color(0x40FFAA00)),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = emoji, fontSize = 15.sp)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = value,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Espresso
                )
                Text(
                    text = label,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Umber,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}

private fun buildUserInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "S"
        parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
        else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.getDefault())
    }
}

private fun formatWeeklyFocus(minutes: Int): String {
    val safeMinutes = minutes.coerceAtLeast(0)
    return if (safeMinutes < 60) {
        "$safeMinutes Menit"
    } else {
        String.format(Locale.US, "%.1f Jam", safeMinutes / 60f)
    }
}
