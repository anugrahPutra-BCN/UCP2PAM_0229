package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.example.ternakku.ui.navigation.AppNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AppContainer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = AppContainer(applicationContext)
        setContent {
            TernakKUTheme {
                Surface { AppNavGraph(container) }
            }
        }
    }
}
