package com.sidekit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sidekit.app.navigation.SidekitNavHost
import com.sidekit.app.ui.theme.SidekitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SidekitTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SidekitNavHost()
                }
            }
        }
    }
}
