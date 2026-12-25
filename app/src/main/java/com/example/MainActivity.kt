package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.navigation.AppNavigation
import com.example.ui.theme.LiquidAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        // STEP 2: Enable Edge-to-Edge window insets
        enableEdgeToEdge()

        // STEP 3: Initialize UI
        setContent {
            LiquidAiTheme {
                AppNavigation()
            }
        }
    }
}
