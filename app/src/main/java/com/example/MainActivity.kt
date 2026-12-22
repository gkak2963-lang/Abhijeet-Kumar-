package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.KidSparkApp
import com.example.ui.MainViewModel
import com.example.ui.theme.KidSparkTheme

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE any UI, ViewModel, or Firebase access
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge display
        enableEdgeToEdge()

        // STEP 3: Render KidSpark Compose UI
        setContent {
            val prefs by mainViewModel.userPrefs.collectAsStateWithLifecycle()
            KidSparkTheme(darkTheme = prefs.isDarkTheme) {
                KidSparkApp(viewModel = mainViewModel)
            }
        }
    }
}
