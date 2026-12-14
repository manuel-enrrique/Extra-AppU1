package com.example.minequest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.minequest.ui.screens.MineQuestScreen
import com.example.minequest.ui.theme.MineQuestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MineQuestTheme {
                MineQuestScreen()
            }
        }
    }
}
