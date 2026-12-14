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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.fokus_cuy.core.designsystem.component.PressableSurface
import com.example.fokus_cuy.core.designsystem.theme.Custard
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Q1Accent
import com.example.fokus_cuy.core.designsystem.theme.Q1Bg
import com.example.fokus_cuy.core.designsystem.theme.Q1Border
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import com.example.fokus_cuy.core.designsystem.theme.WarmWhite
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.User

/**
 * BottomSheet Login Akun Mahasiswa (Offline-First / Demo Safe).
 * Menyimpan identitas akun lokal ke Room SQLite tanpa ketergantungan jaringan saat presentasi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginBottomSheet(
    currentUser: User?,
    onDismissRequest: () -> Unit,
    onLoginSuccess: (name: String, email: String, campus: String, provider: AuthProvider, avatarUrl: String?) -> Unit,
    onLogout: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isGuest = currentUser == null || currentUser.authProvider == AuthProvider.GUEST

    var nameInput by remember(currentUser) {
        mutableStateOf(if (isGuest) "" else currentUser?.name.orEmpty())
    }
    var emailInput by remember(currentUser) {
        mutableStateOf(currentUser?.email.orEmpty())
    }
    var campusInput by remember(currentUser) {
        mutableStateOf(currentUser?.campus.orEmpty())
    }
    var showValidationError by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var googleErrorMessage by remember { mutableStateOf<String?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }
    val isGoogleAccount = !isGuest && currentUser?.authProvider == AuthProvider.GOOGLE_CAMPUS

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
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isGuest) "Masuk Akun Mahasiswa" else "Akun Mahasiswa Aktif",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Espresso
                )
                Surface(
                    color = Custard,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, YellowBorder)
                ) {
                    Text(
                        text = if (isGuest) "MODE TAMU" else currentUser?.authProvider?.name ?: "AKTIF",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
                Text(
                text = if (isGuest) {
                    "Simpan profil mahasiswa secara lokal di perangkat."
                } else {
                    "Masuk sebagai ${currentUser?.name}."
                },
                fontSize = 12.5.sp,
                color = Umber
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isGuest) {
                PressableSurface(
                    onClick = {
                        if (!isGoogleLoading) {
                            isGoogleLoading = true
                            googleErrorMessage = null
                            coroutineScope.launch {
                                val result = GoogleAuthHelper.signIn(context)
                                isGoogleLoading = false
                                result.onSuccess { profile ->
                                    onLoginSuccess(
                                        profile.name,
                                        profile.email,
                                        campusInput.ifBlank { "Akun Google" },
                                        AuthProvider.GOOGLE_CAMPUS,
                                        profile.avatarUrl
                                    )
                                    onDismissRequest()
                                }.onFailure { err ->
                                    googleErrorMessage = err.message
                                }
                            }
                        }
                    },
                    color = WarmWhite,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, WarmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        if (isGoogleLoading) {
                            CircularProgressIndicator(
                                color = Marigold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Menghubungkan ke Google...",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Espresso
                            )
                        } else {
                            Text(
                                text = "Masuk dengan Akun Google",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Espresso
                            )
                        }
                    }
                }

                if (googleErrorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = googleErrorMessage.orEmpty(),
                        fontSize = 11.5.sp,
                        color = Q1Accent,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(color = WarmBorder, modifier = Modifier.weight(1f))
                    Text(
                        text = "  atau isi profil lokal  ",
                        fontSize = 11.sp,
                        color = Umber
                    )
                    HorizontalDivider(color = WarmBorder, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = {
                    nameInput = it
                    showValidationError = false
                },
                label = { Text("Nama Lengkap") },
                placeholder = { Text("Contoh: Chand Pratama") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Espresso,
                    unfocusedTextColor = Espresso,
                    focusedLabelColor = Espresso,
                    unfocusedLabelColor = Umber,
                    focusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    unfocusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    cursorColor = Marigold,
                    focusedBorderColor = Marigold,
                    unfocusedBorderColor = WarmBorder,
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = emailInput,
                onValueChange = { emailInput = it },
                enabled = !isGoogleAccount,
                label = { Text(if (isGoogleAccount) "Email Google (terkunci)" else "Email Kampus") },
                placeholder = { Text("nama@mahasiswa.ac.id") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Espresso,
                    unfocusedTextColor = Espresso,
                    focusedLabelColor = Espresso,
                    unfocusedLabelColor = Umber,
                    focusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    unfocusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    cursorColor = Marigold,
                    focusedBorderColor = Marigold,
                    unfocusedBorderColor = WarmBorder,
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = campusInput,
                onValueChange = { campusInput = it },
                label = { Text("Asal Kampus / Fakultas") },
                placeholder = { Text("Contoh: Teknik Informatika") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Espresso,
                    unfocusedTextColor = Espresso,
                    focusedLabelColor = Espresso,
                    unfocusedLabelColor = Umber,
                    focusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    unfocusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    cursorColor = Marigold,
                    focusedBorderColor = Marigold,
                    unfocusedBorderColor = WarmBorder,
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (showValidationError) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Nama lengkap wajib diisi minimal 1 karakter.",
                    fontSize = 12.sp,
                    color = Q1Accent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            PressableSurface(
                onClick = {
                    if (nameInput.isBlank()) {
                        showValidationError = true
                    } else {
                        val targetProvider = if (isGuest) AuthProvider.EMAIL else (currentUser?.authProvider ?: AuthProvider.EMAIL)
                        val targetAvatar = if (isGuest) null else currentUser?.avatarUrl
                        onLoginSuccess(
                            nameInput,
                            emailInput,
                            campusInput,
                            targetProvider,
                            targetAvatar
                        )
                        onDismissRequest()
                    }
                },
                color = Sunburst,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, YellowBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 13.dp)
                ) {
                    Text(
                        text = if (isGuest) "Masuk & Simpan Profil" else "Perbarui Profil",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isGuest) {
                PressableSurface(
                    onClick = {
                        onLoginSuccess(
                            nameInput.ifBlank { "Mahasiswa Fokus" },
                            emailInput.ifBlank { "mahasiswa@kampus.ac.id" },
                            campusInput.ifBlank { "FokusCuy University" },
                            AuthProvider.GOOGLE_CAMPUS,
                            null
                        )
                        onDismissRequest()
                    },
                    color = WarmWhite,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, WarmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "Masuk Cepat (Mode Demo Offline)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Espresso
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PressableSurface(
                        onClick = {
                            if (!isLoggingOut) showLogoutConfirm = true
                        },
                        color = Q1Bg,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Q1Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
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

                    PressableSurface(
                        onClick = onDismissRequest,
                        color = Color.Transparent,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.width(96.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Text(
                                text = "Tutup",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Umber
                            )
                        }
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
