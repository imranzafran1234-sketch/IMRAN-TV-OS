package com.imran.tvos.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import java.io.File

data class BootExperienceStatus(
    val isDefaultHomeLauncher: Boolean,
    val currentHomePackage: String,
    val bootLogoStatus: String,
    val bootLogoModifiable: Boolean,
    val bootAnimationStatus: String,
    val bootAnimationModifiable: Boolean,
    val safeStrategySummary: String
)

/**
 * Pemeriksa baca-sahaja (read-only) untuk pengalaman permulaan Tanix TX6 Android 9.
 * PENTING: Kelas ini TIDAK PERNAH mengubah partition sistem, boot logo,
 * boot animation atau mem-flash firmware bagi mengelakkan risiko bootloop.
 */
object BootExperienceInspector {

    private val bootLogoCandidates = listOf(
        "/dev/block/by-name/logo",
        "/dev/block/by-name/bootlogo",
        "/dev/block/by-name/bootloader",
        "/bootloader/bootlogo.bmp"
    )

    private val bootAnimationCandidates = listOf(
        "/system/media/bootanimation.zip",
        "/product/media/bootanimation.zip",
        "/oem/media/bootanimation.zip"
    )

    fun inspect(context: Context): BootExperienceStatus {
        val homePkg = resolveCurrentHomePackage(context)
        val isDefaultHome = homePkg == context.packageName

        val logoFile = bootLogoCandidates.map { File(it) }.firstOrNull { it.exists() }
        val logoWritable = logoFile?.let { runCatching { it.canWrite() }.getOrDefault(false) } ?: false
        val logoStatus = when {
            logoWritable -> "Partition logo boleh ditulis (ubah secara manual sahaja, bukan automatik)"
            logoFile != null -> "Dilindungi oleh firmware (${logoFile.name}) — kekalkan logo asal TX6"
            else -> "Tidak didedahkan kepada aplikasi biasa — kekalkan logo asal TX6"
        }

        val animFile = bootAnimationCandidates.map { File(it) }.firstOrNull { it.exists() }
        val animWritable = animFile?.let { runCatching { it.canWrite() }.getOrDefault(false) } ?: false
        val animStatus = when {
            animWritable -> "Fail ${animFile?.name} boleh ditulis (penggantian manual sahaja dengan risiko bootloop)"
            animFile != null -> "Dilindungi read-only (${animFile.path}) — tidak boleh diubah oleh aplikasi biasa"
            else -> "Tidak dapat diakses oleh aplikasi biasa — guna animasi dalam aplikasi"
        }

        val strategy = if (isDefaultHome) {
            "Mod Selamat Aktif: Logo asal TX6 dikekalkan → IMRAN SMART TV dilancarkan automatik sebagai Home Launcher → Animasi Sinematik IMRAN SMART TV dimainkan."
        } else {
            "Tetapkan IMRAN SMART TV sebagai Home Launcher utama supaya dilancarkan automatik selepas Android 9 selesai boot tanpa mengubah firmware."
        }

        return BootExperienceStatus(
            isDefaultHomeLauncher = isDefaultHome,
            currentHomePackage = homePkg.ifBlank { "Tidak diketahui" },
            bootLogoStatus = logoStatus,
            bootLogoModifiable = logoWritable,
            bootAnimationStatus = animStatus,
            bootAnimationModifiable = animWritable,
            safeStrategySummary = strategy
        )
    }

    fun resolveCurrentHomePackage(context: Context): String {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val info = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            info?.activityInfo?.packageName.orEmpty()
        }.getOrDefault("")
    }

    /**
     * Membuka halaman rasmi Android untuk memilih Home Launcher lalai (tiada root diperlukan).
     */
    fun openHomeLauncherSettings(context: Context): Result<Unit> = runCatching {
        val candidates = listOf(
            Settings.ACTION_HOME_SETTINGS,
            Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        val pm = context.packageManager
        val target = candidates
            .map { action -> Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) } }
            .firstOrNull { it.resolveActivity(pm) != null }
            ?: Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        context.startActivity(target)
    }

    /**
     * Mencetuskan dialog pemilih Home Launcher Android jika tiada lalai dikunci.
     */
    fun openHomeChooser(context: Context): Result<Unit> = runCatching {
        val chooser = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addCategory(Intent.CATEGORY_DEFAULT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
