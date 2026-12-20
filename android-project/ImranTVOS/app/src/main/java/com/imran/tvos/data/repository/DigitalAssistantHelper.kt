package com.imran.tvos.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings

data class DigitalAssistantStatus(
    val componentName: String,
    val packageName: String,
    val label: String,
    val hasAssistant: Boolean
)

/**
 * Pembantu selamat (read-only + Intent rasmi Android) untuk mengesan, membuka,
 * dan melancarkan Apl Pembantu Digital yang dipilih dalam Tetapan Android TV.
 */
object DigitalAssistantHelper {

    fun inspect(context: Context): DigitalAssistantStatus {
        val raw = runCatching {
            Settings.Secure.getString(context.contentResolver, "assistant")
                ?.takeIf { it.isNotBlank() }
                ?: Settings.Secure.getString(context.contentResolver, "voice_interaction_service")
        }.getOrNull().orEmpty().trim()

        if (raw.isBlank()) {
            return DigitalAssistantStatus(
                componentName = "",
                packageName = "",
                label = "Tiada ditetapkan",
                hasAssistant = false
            )
        }

        val parsedPackage = ComponentName.unflattenFromString(raw)?.packageName
            ?: raw.substringBefore("/").trim()

        if (parsedPackage.isBlank()) {
            return DigitalAssistantStatus(
                componentName = raw,
                packageName = "",
                label = "Tiada ditetapkan",
                hasAssistant = false
            )
        }

        val label = resolveAppLabel(context.packageManager, parsedPackage)
        return DigitalAssistantStatus(
            componentName = raw,
            packageName = parsedPackage,
            label = label,
            hasAssistant = true
        )
    }

    fun openDigitalAssistantSettings(context: Context): Boolean {
        val candidates = listOf(
            Settings.ACTION_VOICE_INPUT_SETTINGS,
            Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in candidates) {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                return runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
            }
        }
        return false
    }

    fun launchDigitalAssistant(context: Context): Boolean {
        val pm = context.packageManager
        val assistIntent = Intent(Intent.ACTION_ASSIST).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (assistIntent.resolveActivity(pm) != null) {
            val launched = runCatching {
                context.startActivity(assistIntent)
                true
            }.getOrDefault(false)
            if (launched) return true
        }

        val status = inspect(context)
        if (!status.hasAssistant || status.packageName.isBlank()) return false

        val fallbackIntent = pm.getLeanbackLaunchIntentForPackage(status.packageName)
            ?: pm.getLaunchIntentForPackage(status.packageName)
            ?: return false

        fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(fallbackIntent)
            true
        }.getOrDefault(false)
    }

    private fun resolveAppLabel(pm: PackageManager, packageName: String): String = runCatching {
        val info = pm.getApplicationInfo(packageName, 0)
        pm.getApplicationLabel(info).toString().ifBlank { packageName }
    }.getOrDefault(packageName)
}
