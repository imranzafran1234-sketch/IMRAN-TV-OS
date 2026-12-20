package com.imran.tvos.data.repository

import android.app.SearchManager
import android.content.ClipData
import android.content.ClipboardManager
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
 * dan menghantar mesej terus ke Apl Pembantu Digital Android TV atau aplikasi AI pilihan.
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

    /**
     * Menghantar mesej terus ke aplikasi AI pilihan pengguna menggunakan Intent Android rasmi.
     * Mesej juga disalin ke papan keratan (clipboard) supaya mudah ditampal jika perlu.
     */
    fun sendMessageToApp(context: Context, packageName: String, message: String): Boolean {
        val cleanPkg = packageName.trim()
        val cleanMsg = message.trim()
        if (cleanPkg.isBlank()) return false
        copyToClipboard(context, cleanMsg)

        val pm = context.packageManager
        val candidates = listOf(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanMsg)
                setPackage(cleanPkg)
            },
            Intent(Intent.ACTION_ASSIST).apply {
                putExtra(Intent.EXTRA_TEXT, cleanMsg)
                putExtra(SearchManager.QUERY, cleanMsg)
                setPackage(cleanPkg)
            },
            Intent(Intent.ACTION_SEARCH).apply {
                putExtra(SearchManager.QUERY, cleanMsg)
                setPackage(cleanPkg)
            },
            Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra(SearchManager.QUERY, cleanMsg)
                setPackage(cleanPkg)
            }
        )

        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(pm) != null) {
                val ok = runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
                if (ok) return true
            }
        }

        val launchFallback = pm.getLeanbackLaunchIntentForPackage(cleanPkg)
            ?: pm.getLaunchIntentForPackage(cleanPkg)
            ?: return false
        launchFallback.putExtra(Intent.EXTRA_TEXT, cleanMsg)
        launchFallback.putExtra(SearchManager.QUERY, cleanMsg)
        launchFallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchFallback)
            true
        }.getOrDefault(false)
    }

    /**
     * Menghantar mesej terus ke Apl Pembantu Digital yang ditetapkan dalam Tetapan Android TV.
     */
    fun sendMessageToAssistant(context: Context, message: String): Result<String> {
        val cleanMsg = message.trim()
        copyToClipboard(context, cleanMsg)
        val status = inspect(context)

        if (status.hasAssistant && status.packageName.isNotBlank()) {
            if (sendMessageToApp(context, status.packageName, cleanMsg)) {
                return Result.success(status.label)
            }
        }

        val pm = context.packageManager
        val genericCandidates = listOf(
            Intent(Intent.ACTION_ASSIST).apply {
                putExtra(Intent.EXTRA_TEXT, cleanMsg)
                putExtra(SearchManager.QUERY, cleanMsg)
            },
            Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra(SearchManager.QUERY, cleanMsg)
            }
        )
        for (intent in genericCandidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(pm) != null) {
                val ok = runCatching {
                    context.startActivity(intent)
                    true
                }.getOrDefault(false)
                if (ok) {
                    return Result.success(
                        if (status.hasAssistant) status.label else "Apl Pembantu Digital Android TV"
                    )
                }
            }
        }

        return Result.failure(
            IllegalStateException("Tiada Apl Pembantu Digital ditetapkan. Buka Tetapan Android TV untuk memilih aplikasi AI anda.")
        )
    }

    private fun copyToClipboard(context: Context, text: String) {
        if (text.isBlank()) return
        runCatching {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText("IMRAN AI", text))
        }
    }

    private fun resolveAppLabel(pm: PackageManager, packageName: String): String = runCatching {
        val info = pm.getApplicationInfo(packageName, 0)
        pm.getApplicationLabel(info).toString().ifBlank { packageName }
    }.getOrDefault(packageName)
}
