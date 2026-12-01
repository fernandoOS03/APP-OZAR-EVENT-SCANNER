package com.example.ozareventscanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ozareventscanner.ui.navigation.AppNavigation
import com.example.ozareventscanner.ui.theme.OzarEventScannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            OzarEventScannerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color    = MaterialTheme.colorScheme.background
                ) {
                    // ── Flujo completo de 4 pantallas ─────────────────────────
                    AppNavigation()
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        (application as? OzarApplication)?.sessionManager?.registrarActividad()
    }
}