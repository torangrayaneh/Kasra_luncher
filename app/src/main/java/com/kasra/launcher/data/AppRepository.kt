package com.kasra.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.Drawable
import androidx.core.graphics.drawable.DrawableCompat
import com.kasra.launcher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

object AppRepository {
    suspend fun loadLaunchableApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        try {
            packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
                .asSequence()
                .filter { it.activityInfo.packageName != context.packageName }
                .distinctBy { it.activityInfo.packageName }
                .mapNotNull { resolved ->
                    try {
                        val packageName = resolved.activityInfo.packageName
                        val label = resolved.loadLabel(packageManager)?.toString()
                            ?.takeIf { it.isNotBlank() } ?: packageName
                        val drawable = resolved.loadIcon(packageManager)
                        AppInfo(packageName, label, drawableToBitmap(drawable))
                    } catch (_: Exception) {
                        null
                    }
                }
                .sortedBy { it.label.lowercase(Locale.getDefault()) }
                .toList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun drawableToBitmap(source: Drawable): Bitmap {
        val size = 144
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val drawable = DrawableCompat.wrap(source.mutate())
        val oldBounds = Rect(drawable.bounds)
        try {
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
        } catch (_: Exception) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.LTGRAY
            }
            canvas.drawCircle(size / 2f, size / 2f, size / 2.4f, paint)
        } finally {
            drawable.bounds = oldBounds
        }
        return bitmap
    }
}
