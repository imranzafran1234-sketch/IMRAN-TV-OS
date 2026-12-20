package com.imran.tvos.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import com.imran.tvos.data.model.TvApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repositori yang mengesan aplikasi terpasang pada Android TV Box Tanix TX6
 * secara selamat melalui PackageManager rasmi tanpa akses root.
 */
class InstalledAppsRepository(private val context: Context) {

    suspend fun loadInstalledApps(): Result<List<TvApp>> = withContext(Dispatchers.IO) {
        try {
            val pm = context.packageManager
            val appMap = linkedMapOf<String, TvApp>()

            // 1. Imbas aplikasi Android TV (Leanback)
            val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
            }
            queryActivities(pm, leanbackIntent).forEach { info ->
                val pkg = info.activityInfo?.packageName ?: return@forEach
                if (pkg == context.packageName) return@forEach
                appMap[pkg] = TvApp(
                    packageName = pkg,
                    label = info.loadLabel(pm).toString().ifBlank { pkg },
                    icon = runCatching { info.loadIcon(pm) }.getOrNull(),
                    isLeanback = true
                )
            }

            // 2. Imbas aplikasi Android standard (Launcher)
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            queryActivities(pm, launcherIntent).forEach { info ->
                val pkg = info.activityInfo?.packageName ?: return@forEach
                if (pkg == context.packageName || appMap.containsKey(pkg)) return@forEach
                appMap[pkg] = TvApp(
                    packageName = pkg,
                    label = info.loadLabel(pm).toString().ifBlank { pkg },
                    icon = runCatching { info.loadIcon(pm) }.getOrNull(),
                    isLeanback = false
                )
            }

            Result.success(appMap.values.sortedBy { it.label.lowercase() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchApp(packageName: String): Result<Unit> {
        return try {
            val pm = context.packageManager
            val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)
                ?: return Result.failure(IllegalStateException("Aplikasi tidak boleh dilancarkan: $packageName"))

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("DEPRECATION")
    private fun queryActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            pm.queryIntentActivities(intent, 0)
        }
    }
}
