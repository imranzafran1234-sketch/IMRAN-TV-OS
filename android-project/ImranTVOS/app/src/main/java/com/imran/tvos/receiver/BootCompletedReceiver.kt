package com.imran.tvos.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.imran.tvos.MainActivity
import com.imran.tvos.data.repository.BootExperienceInspector

/**
 * Penerima siaran boot (tanpa root / Magisk) untuk memaksa IMRAN SMART TV
 * dibuka secara automatik selepas Tanix TX6 Android 9 dihidupkan —
 * sama ada ada internet (online) atau tiada internet (offline).
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val isBootEvent = action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON" ||
            action == "android.intent.action.REBOOT"

        if (!isBootEvent) return

        val bootPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val forceBootEnabled = bootPrefs.getBoolean(KEY_FORCE_BOOT_LAUNCH, true)
        val isDefaultHome = BootExperienceInspector.resolveCurrentHomePackage(context) == context.packageName

        if (!forceBootEnabled && !isDefaultHome) return

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            this.action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_HOME)
            addCategory(Intent.CATEGORY_DEFAULT)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            )
        }

        runCatching {
            context.startActivity(launchIntent)
        }
    }

    companion object {
        const val PREFS_NAME = "imran_boot_prefs"
        const val KEY_FORCE_BOOT_LAUNCH = "force_boot_launch"
    }
}
