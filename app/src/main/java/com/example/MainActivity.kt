package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.sidekit.app.MainActivity as SidekitMainActivity

/**
 * Compatibility alias redirecting to SidekitMainActivity.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(this, SidekitMainActivity::class.java))
        finish()
    }
}
