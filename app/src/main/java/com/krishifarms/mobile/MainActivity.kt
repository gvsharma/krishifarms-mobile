package com.krishifarms.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.krishifarms.mobile.core.navigation.KrishiFarmsNavHost
import com.krishifarms.mobile.core.ui.theme.KrishiFarmsTheme
import com.krishifarms.mobile.feature.auth.presentation.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KrishiFarmsTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    KrishiFarmsNavHost(authViewModel = authViewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        authViewModel.refreshProfileOnResume()
    }
}
