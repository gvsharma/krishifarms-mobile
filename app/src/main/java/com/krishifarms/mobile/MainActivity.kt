package com.krishifarms.mobile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.krishifarms.mobile.core.navigation.KrishiFarmsNavHost
import com.krishifarms.mobile.core.notifications.PendingDeepLinkStore
import com.krishifarms.mobile.core.notifications.PushNotificationHelper
import com.krishifarms.mobile.core.ui.theme.KrishiFarmsTheme
import com.krishifarms.mobile.feature.auth.presentation.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var pendingDeepLinkStore: PendingDeepLinkStore

    private val requestNotificationsPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* no-op — notifications are optional */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        maybeRequestNotificationPermission()
        captureDeepLinkFromIntent(intent)
        setContent {
            KrishiFarmsTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    KrishiFarmsNavHost(authViewModel = authViewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureDeepLinkFromIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        authViewModel.refreshProfileOnResume()
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestNotificationsPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun captureDeepLinkFromIntent(intent: android.content.Intent?) {
        val type = intent?.getStringExtra(PushNotificationHelper.EXTRA_TYPE) ?: return
        pendingDeepLinkStore.set(
            com.krishifarms.mobile.core.notifications.PendingDeepLink(
                type = type,
                id = intent.getStringExtra(PushNotificationHelper.EXTRA_ID),
                farmerId = intent.getStringExtra(PushNotificationHelper.EXTRA_FARMER_ID),
                status = intent.getStringExtra(PushNotificationHelper.EXTRA_STATUS),
            ),
        )
    }
}
