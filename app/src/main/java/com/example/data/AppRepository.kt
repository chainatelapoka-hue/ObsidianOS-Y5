package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(context: Context) {
    private val appContext = context.applicationContext
    private val pm: PackageManager = appContext.packageManager
    private val selfPackage = appContext.packageName

    // Bounded 64-icon cache strictly downsampled to 96x96px (~36KB each, ~2.3MB max) for 2GB RAM safety
    private val iconCache = LruCache<String, ImageBitmap>(64)

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveList: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        resolveList
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != selfPackage }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                InstalledApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    category = categorizePackage(pkg, label)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    suspend fun loadAppIcon(app: InstalledApp): ImageBitmap? = withContext(Dispatchers.IO) {
        iconCache.get(app.packageName)?.let { return@withContext it }

        val drawable: Drawable = runCatching {
            val component = ComponentName(app.packageName, app.activityName)
            pm.getActivityIcon(component)
        }.getOrElse {
            runCatching { pm.getApplicationIcon(app.packageName) }.getOrNull() ?: return@withContext null
        }

        val bitmap = drawableToSmallBitmap(drawable, ICON_PX)
        val imageBitmap = bitmap.asImageBitmap()
        iconCache.put(app.packageName, imageBitmap)
        imageBitmap
    }

    fun clearIconCache() {
        iconCache.evictAll()
    }

    fun launchApp(app: InstalledApp): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchDialer(): Boolean = startSafeIntent(Intent(Intent.ACTION_DIAL))

    fun launchMessages(): Boolean = startSafeIntent(
        Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MESSAGING)
        }
    ) || startSafeIntent(Intent(Intent.ACTION_VIEW, Uri.parse("sms:")))

    fun launchCamera(): Boolean = startSafeIntent(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

    fun openSystemSettings(action: String): Boolean = startSafeIntent(Intent(action))

    fun openDefaultLauncherSettings(): Boolean {
        return openSystemSettings(Settings.ACTION_HOME_SETTINGS) ||
            openSystemSettings(Settings.ACTION_SETTINGS)
    }

    private fun startSafeIntent(intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(pm) != null) {
                appContext.startActivity(intent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    private fun drawableToSmallBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap
    }

    private fun categorizePackage(pkg: String, label: String): AppCategory {
        val key = "$pkg ${label.lowercase()}"
        return when {
            key.contains("dialer") || key.contains("phone") || key.contains("mms") ||
                key.contains("message") || key.contains("whatsapp") || key.contains("telegram") ||
                key.contains("mail") || key.contains("gmail") || key.contains("contacts") ||
                key.contains("messenger") -> AppCategory.COMMUNICATION

            key.contains("camera") || key.contains("gallery") || key.contains("photos") ||
                key.contains("music") || key.contains("video") || key.contains("youtube") ||
                key.contains("spotify") || key.contains("media") -> AppCategory.MEDIA

            key.contains("settings") || key.contains("clock") || key.contains("calc") ||
                key.contains("calendar") || key.contains("files") || key.contains("browser") ||
                key.contains("chrome") || key.contains("maps") -> AppCategory.UTILITIES

            else -> AppCategory.OTHER
        }
    }

    companion object {
        private const val ICON_PX = 96
    }
}
