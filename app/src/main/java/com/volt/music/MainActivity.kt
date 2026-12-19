package com.volt.music

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.volt.music.playback.VoltPlaybackService
import com.volt.music.ui.VoltRootApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var openNowPlayingTrigger by mutableStateOf(false)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#080808")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#080808"))
        )

        requestNotificationPermissionIfNeeded()

        if (intent?.getBooleanExtra(VoltPlaybackService.EXTRA_OPEN_NOW_PLAYING, false) == true) {
            openNowPlayingTrigger = true
        }

        setContent {
            VoltRootApp(
                openNowPlayingFromNotification = openNowPlayingTrigger,
                onConsumedNowPlayingTrigger = { openNowPlayingTrigger = false }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(VoltPlaybackService.EXTRA_OPEN_NOW_PLAYING, false)) {
            openNowPlayingTrigger = true
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
