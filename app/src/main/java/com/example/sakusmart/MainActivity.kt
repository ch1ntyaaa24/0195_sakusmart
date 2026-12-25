package com.example.sakusmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.sakusmart.ui.SakuSmartRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = (application as SakuApplication).repository
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF00695C))) {
                Surface(Modifier.fillMaxSize()) { SakuSmartRoot(repo) }
            }
        }
    }
}