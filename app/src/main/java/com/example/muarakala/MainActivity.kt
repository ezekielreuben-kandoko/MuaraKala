package com.example.muarakala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.muarakala.navigation.AppNavHost
import com.example.muarakala.ui.theme.MuaraKalaTheme
import com.example.muarakala.ui.theme.ObsidianBlack

/**
 * Edge-to-edge entry activity hosting [MuaraKalaTheme] and [AppNavHost].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MuaraKalaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ObsidianBlack
                ) {
                    AppNavHost()
                }
            }
        }
    }
}
