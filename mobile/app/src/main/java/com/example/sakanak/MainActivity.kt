package com.example.sakanak

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.fcm.SakanakFirebaseMessagingService
import com.example.sakanak.core.navigation.NavGraph
import com.example.sakanak.ui.theme.SakanakTheme

class MainActivity : ComponentActivity() {

    private var notificationPayload by mutableStateOf<Map<String, String>>(emptyMap())

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationPayload = extractNotificationPayload(intent)
        NetworkModule.initialize(applicationContext)
        SakanakFirebaseMessagingService.createNotificationChannel(applicationContext)
        checkNotificationPermission()
        enableEdgeToEdge()
        setContent {
            val userPreferencesRepository = remember { UserPreferencesRepository(applicationContext) }
            val isArabic by userPreferencesRepository.isArabic.collectAsStateWithLifecycle(initialValue = false)
            SakanakTheme(isArabic = isArabic) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavGraph(
                        modifier = Modifier.padding(innerPadding),
                        initialNotificationPayload = notificationPayload
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        notificationPayload = extractNotificationPayload(intent)
    }

    private fun extractNotificationPayload(intent: Intent?): Map<String, String> {
        val extras = intent?.extras ?: return emptyMap()
        return extras.keySet().mapNotNull { key ->
            extras.getString(key)?.let { value -> key to value }
        }.toMap()
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
