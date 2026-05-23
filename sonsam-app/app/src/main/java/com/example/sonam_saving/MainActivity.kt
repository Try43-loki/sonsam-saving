package com.example.sonam_saving

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sonam_saving.navigation.AppNavigation
import com.example.sonam_saving.ui.theme.SonamSavingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SonamSavingTheme {
                AppNavigation()
            }
        }
    }
}