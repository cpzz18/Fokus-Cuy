package com.example.fokus_cuy.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * Memicu sinkronisasi tanggal/jam sistem setiap kali halaman kembali aktif (ON_RESUME)
 * agar status "Hari Ini", streak, dan grafik mingguan tetap akurat setelah lewat tengah malam.
 */
@Composable
fun SyncDateOnResumeEffect(onSync: () -> Unit) {
    // lifecycle-runtime-ktx 2.6.1 belum memisahkan lifecycle-runtime-compose
    @Suppress("DEPRECATION")
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnSync by rememberUpdatedState(onSync)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentOnSync()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
