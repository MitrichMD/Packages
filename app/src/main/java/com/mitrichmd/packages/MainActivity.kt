package com.mitrichmd.packages

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mitrichmd.packages.screens.MainScreen
import com.mitrichmd.packages.ui.theme.PackagesTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PackagesTheme() {
                MainScreen()
            }
        }
    }
}






