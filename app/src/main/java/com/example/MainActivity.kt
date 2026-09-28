package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AchieverApp
import com.example.ui.AchieverViewModel
import com.example.ui.theme.AchieverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AchieverViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()

            AchieverTheme(themeMode = themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AchieverApp(viewModel = viewModel)
                }
            }
        }
    }
}
