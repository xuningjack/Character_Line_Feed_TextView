package com.example.mtextview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mtextview.ui.CharacterLineFeedScreen
import com.example.mtextview.ui.theme.CharacterLineFeedTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CharacterLineFeedTheme {
                CharacterLineFeedScreen()
            }
        }
    }
}
