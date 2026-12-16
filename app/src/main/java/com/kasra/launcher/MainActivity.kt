package com.kasra.launcher

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import com.kasra.launcher.data.AppRepository
import com.kasra.launcher.ui.screens.HomeScreen
import com.kasra.launcher.ui.theme.KasraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        setContent {
            var apps by remember { mutableStateOf(emptyList<com.kasra.launcher.model.AppInfo>()) }
            var loading by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                loading = true
                apps = AppRepository.loadLaunchableApps(applicationContext)
                loading = false
            }

            KasraTheme {
                HomeScreen(
                    apps = apps,
                    loading = loading,
                    onRefresh = {
                        loading = true
                    },
                    onLaunch = { app ->
                        try {
                            val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
                            if (launchIntent != null) {
                                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(launchIntent)
                            }
                        } catch (_: Exception) {
                        }
                    }
                )
            }
        }
    }
}
