package com.example.barberpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.firebase.FirebaseApp
import com.example.barberpro.navigation.AppNavGraph
import com.example.barberpro.ui.theme.BarberProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Penting: initialize Firebase (harus ada google-services.json di /app)
        FirebaseApp.initializeApp(this)

        setContent {
            BarberProTheme {
                AppNavGraph()
            }
        }
    }
}
