package com.example.readoir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.readoir.ui.theme.ReadoirTheme
import com.example.readoir.uicontroller.ReadoirApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReadoirTheme {
                ReadoirApp()
            }
        }
    }
}
