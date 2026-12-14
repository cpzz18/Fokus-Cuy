package com.example.fokus_cuy.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Q1Accent
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import com.example.fokus_cuy.data.remote.AppUpdateInfo

@Composable
fun UpdateAvailableDialog(
    updateInfo: AppUpdateInfo,
    isDownloading: Boolean,
    downloadProgress: Int,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onInstallClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        containerColor = Vanilla,
        title = {
            Text(
                text = "Pembaruan Tersedia (${updateInfo.versionName})",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = Espresso
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = updateInfo.releaseNotes.ifBlank {
                        "Versi terbaru FokusCuy sudah siap dipasang tanpa menghapus data tugasmu."
                    },
                    fontSize = 13.sp,
                    color = Umber
                )

                if (isDownloading) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { (downloadProgress / 100f).coerceIn(0f, 1f) },
                        color = Marigold,
                        trackColor = WarmBorder,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mengunduh APK... $downloadProgress%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Espresso
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage,
                        fontSize = 12.sp,
                        color = Q1Accent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isDownloading,
                onClick = onInstallClick
            ) {
                Text(
                    text = if (isDownloading) "Mengunduh..." else "Unduh & Pasang",
                    fontWeight = FontWeight.Bold,
                    color = Marigold
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isDownloading,
                onClick = onDismiss
            ) {
                Text("Nanti", color = Umber)
            }
        }
    )
}
