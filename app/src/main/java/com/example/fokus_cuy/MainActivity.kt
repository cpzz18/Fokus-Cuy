package com.example.fokus_cuy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fokus_cuy.navigation.AppNavHost
import com.example.fokus_cuy.core.designsystem.theme.FokusCuyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FokusCuyTheme {
                AppNavHost()
            }
        }
    }
}
