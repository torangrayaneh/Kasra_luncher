package com.kasra.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kasra.launcher.model.AppInfo

@Composable
fun IOSDock(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val preferredPackages = listOf(
        "com.google.android.dialer",
        "com.android.dialer",
        "com.android.contacts",
        "com.google.android.apps.messaging",
        "com.android.mms",
        "com.android.camera",
        "com.miui.camera",
        "com.android.chrome",
        "com.google.android.apps.chrome"
    )
    val preferred = preferredPackages.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
        .distinctBy { it.packageName }
    val pinned = (preferred + apps.filterNot { app -> preferred.any { it.packageName == app.packageName } })
        .take(4)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.copy(alpha = 0.22f))
            .padding(horizontal = 9.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        pinned.forEach { app ->
            IOSAppIcon(
                app = app,
                showLabel = false,
                onClick = { onLaunch(app) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
