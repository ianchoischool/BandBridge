package com.ianchoi.bandbridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ianchoi.bandbridge.data.AppContainer
import com.ianchoi.bandbridge.ui.BandBridgeApp
import com.ianchoi.bandbridge.ui.app.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContainer.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = viewModel()
            BandBridgeApp(appViewModel = appViewModel)
        }
    }
}

