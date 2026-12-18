package com.zeyad.saati

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {

    private lateinit var app: AppState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        app = AppState(applicationContext)
        Reminders.ensureChannel(applicationContext)
        setContent {
            SaatiRoot(app)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::app.isInitialized) app.load()
    }
}
