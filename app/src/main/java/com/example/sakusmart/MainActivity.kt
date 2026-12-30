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
import com.example.sakusmart.data.KebijakanKunci
import com.example.sakusmart.data.Repository
import com.example.sakusmart.ui.SakuSmartRoot

class MainActivity : ComponentActivity() {
    private lateinit var repo: Repository
    private var waktuBerhenti = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = (application as SakuApplication).repository
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF00695C))) {
                Surface(Modifier.fillMaxSize()) { SakuSmartRoot(repo) }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        waktuBerhenti = System.currentTimeMillis()
    }

    override fun onStart() {
        super.onStart()
        if (KebijakanKunci.perluKunci(waktuBerhenti, System.currentTimeMillis())) {
            repo.kunciOtomatis.value = true
        }
    }
}