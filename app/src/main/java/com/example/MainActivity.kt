package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.AppLanguage
import com.example.ui.HomigoApp
import com.example.ui.MainViewModel
import com.example.ui.auth.Phase2AuthViewModel
import com.example.ui.theme.HomigoCareTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            val mainViewModel: MainViewModel = viewModel()
            val authViewModel: Phase2AuthViewModel = viewModel()
            val language by mainViewModel.languageFlow.collectAsStateWithLifecycle()

            HomigoCareTheme(
                isUrdu = language == AppLanguage.URDU,
            ) {
                HomigoApp(
                    widthSizeClass = windowSizeClass.widthSizeClass,
                    viewModel = mainViewModel,
                    authViewModel = authViewModel,
                )
            }
        }
    }
}
