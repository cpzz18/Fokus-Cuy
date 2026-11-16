package com.example.fokus_cuy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
<<<<<<< Updated upstream
import com.example.fokus_cuy.navigation.AppNavHost
=======
import androidx.activity.viewModels
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import com.example.fokus_cuy.data.local.AppDatabase
import com.example.fokus_cuy.data.repository.TaskRepositoryImpl
import com.example.fokus_cuy.ui.tasks.TaskViewModel
>>>>>>> Stashed changes
import com.example.fokus_cuy.ui.theme.FokusCuyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FokusCuyTheme {
<<<<<<< Updated upstream
                AppNavHost()
=======
                AppEntry(viewModel = viewModel) // Memanggil UI baru Anda
                // TaskScreen(viewModel = viewModel) // Kode UI lama teman Anda di-comment dulu
>>>>>>> Stashed changes
            }
        }
    }
}
<<<<<<< Updated upstream
=======

@Composable
fun AppEntry(viewModel: TaskViewModel) {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000) // Tampilkan splash screen selama 2 detik
        showSplash = false
    }

    if (showSplash) {
        SplashScreen() // Memanggil dari file SplashScreen.kt
    } else {
        HomeScreen(viewModel = viewModel)   // Memanggil dari file HomeScreen.kt
    }
}
>>>>>>> Stashed changes
