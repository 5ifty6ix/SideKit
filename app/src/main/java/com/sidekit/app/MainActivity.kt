package com.sidekit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.sidekit.app.data.CalibrationDataStore
import com.sidekit.app.navigation.SidekitNavHost
import com.sidekit.app.ui.theme.SidekitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val dataStore = remember { CalibrationDataStore.getInstance(applicationContext) }
            val themeMode by dataStore.themeModeFlow.collectAsState(initial = CalibrationDataStore.THEME_SYSTEM)

            SidekitTheme(themeMode = themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SidekitNavHost()
                }
            }
        }
    }
}
