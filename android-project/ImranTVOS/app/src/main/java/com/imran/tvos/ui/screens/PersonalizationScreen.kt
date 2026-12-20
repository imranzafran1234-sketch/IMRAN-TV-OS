package com.imran.tvos.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.R
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.CardScale
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.data.model.InterfaceStyle
import com.imran.tvos.data.model.LayoutMode
import com.imran.tvos.data.model.PanelSize
import com.imran.tvos.data.model.PersonalizationSettings
import com.imran.tvos.data.model.SavedThemeProfile
import com.imran.tvos.data.model.ScreensaverMode
import com.imran.tvos.ui.components.SmartTvHeader
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette
import com.imran.tvos.ui.theme.parseHexColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class StudioSection(val label: String) {
    THEME("1. Theme Studio"),
    WALLPAPER("2. Wallpaper Studio"),
    COLOR("3. Color Customizer"),
    STYLE("4. Interface Style"),
    ANIMATION("5. Animation Studio"),
    LAYOUT("6. Layout Customizer"),
    PROFILES("7. Profile Themes"),
    PREVIEW("8. Live Preview"),
    RESET("9. Reset Appearance"),
    AMBIENT("10. Ambient Lighting"),
    SCREENSAVER("11. Screensaver Studio"),
    WIDGETS("12. Widget Customizer"),
    STARTUP("13. Startup Appearance"),
    VISUALIZER("14. Visualizer Effects"),
    USERS("15. User Profiles"),
    AI_WALLPAPER("16. AI Wallpaper"),
    SCHEDULER("17. Auto Scheduler"),
    BACKUP("18. Backup & Restore")
}

private val CORE_THEMES = listOf(
    ImranThemePreset.CYBER,
    ImranThemePreset.NEON_PURPLE,
    ImranThemePreset.MIDNIGHT,
    ImranThemePreset.AURORA,
    ImranThemePreset.CYBER_BLUE
)

private val COLOR_SWATCHES = listOf("#38BDF8", "#22D3EE", "#A855F7", "#C084FC", "#818CF8", "#34D399", "#FBBF24", "#E2E8F0")

/**
 * IMRAN PERSONALIZATION — Identiti visual tetap berupa ruang tamu premium dengan TV neon.
 * Menyediakan kesemua 18 studio yang disimpan terus ke Android DataStore.
 */
@Composable
fun PersonalizationScreen(
    settings: AppSettings,
    profiles: List<SavedThemeProfile>,
    onApplyTheme: (ImranThemePreset, PersonalizationSettings) -> Unit,
    onUpdateAnimation: (AnimationLevel) -> Unit,
    onUpdateCardScale: (CardScale) -> Unit,
    onSaveProfile: (String, ImranThemePreset, PersonalizationSettings) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onResetAll: () -> Unit,
    onExportJson: (ImranThemePreset, PersonalizationSettings) -> String,
    onImportJson: (String) -> Unit,
    onReplayBoot: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current

    var activeStudio by remember { mutableStateOf(StudioSection.THEME) }
    var draftTheme by remember(settings.themePreset) { mutableStateOf(settings.themePreset) }
    var draft by remember(settings.personalization) { mutableStateOf(settings.personalization) }
    var profileNameInput by remember { mutableStateOf("") }
    var backupText by remember { mutableStateOf("") }
    var statusNote by remember { mutableStateOf<String?>(null) }
    var showPreviewModal by remember { mutableStateOf(false) }
    var showScreensaverPreview by remember { mutableStateOf(false) }

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            draft = draft.copy(customWallpaperUri = uri.toString(), wallpaperId = "custom")
            statusNote = "Wallpaper galeri dipilih. Tekan Apply Theme untuk simpan."
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper dalaman aktif (default: Gunung Bintang Ungu tepat milik pengguna)
        val bgResId = if (draft.wallpaperId == "luxury-room") {
            R.drawable.imran_personalization_room
        } else {
            R.drawable.imran_mountain_stars_bg
        }
        Image(
            painter = painterResource(id = bgResId),
            contentDescription = "Wallpaper IMRAN SMART TV",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Lapisan ringan supaya gambar gunung & bintang kekal jelas dan tajam
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x4002040E),
                            Color(0x18040614),
                            Color(0x6602040E)
                        )
                    )
                )
        )

        if (draft.ambientLighting) {
            val ambientAlpha = (draft.ambientIntensity / 100f) * 0.28f
            val primaryColor = parseHexColor(draft.primaryColorHex, palette.accentBlue)
            val glowColor = parseHexColor(draft.glowColorHex, palette.accentViolet)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = ambientAlpha),
                                Color.Transparent,
                                glowColor.copy(alpha = ambientAlpha)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp, vertical = 20.dp)
        ) {
            SmartTvHeader(
                sectionLabel = "IMRAN PERSONALIZATION",
                subtitle = "18 Studio Penyesuaian · Glassmorphism · Disimpan pada DataStore",
                animationLevel = settings.animationLevel,
                playSound = settings.navigationSoundsEnabled,
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Panel Kiri (Menu 18 Studio) + Panel Kanan (Pilihan Studio)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Menu Navigasi Kiri (Glassmorphism)
                Box(
                    modifier = Modifier
                        .width(268.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xB5081020))
                        .border(1.dp, Color(0x3894A3B8), RoundedCornerShape(22.dp))
                        .padding(12.dp)
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(StudioSection.entries) { section ->
                            val selected = activeStudio == section
                            TvFocusCard(
                                onClick = {
                                    activeStudio = section
                                    statusNote = null
                                },
                                animationLevel = settings.animationLevel,
                                playSound = settings.navigationSoundsEnabled,
                                cornerRadius = 12.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = section.label,
                                    color = if (selected) palette.accent else palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Panel Kanan (Pilihan Aktif)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xB8081020))
                        .border(1.dp, Color(0x3894A3B8), RoundedCornerShape(22.dp))
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = activeStudio.label,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        statusNote?.let { note ->
                            Text(text = note, color = palette.accent, fontSize = 13.sp)
                        }

                        when (activeStudio) {
                            StudioSection.THEME -> {
                                Text("Pilih salah satu tema futuristik rasmi:", color = palette.textSecondary, fontSize = 13.sp)
                                CORE_THEMES.forEach { preset ->
                                    val selected = draftTheme == preset
                                    TvFocusCard(
                                        onClick = {
                                            draftTheme = preset
                                            draft = draft.copy(
                                                primaryColorHex = preset.primaryHex,
                                                accentColorHex = preset.accentHex,
                                                glowColorHex = preset.glowHex
                                            )
                                        },
                                        animationLevel = settings.animationLevel,
                                        playSound = settings.navigationSoundsEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(
                                                                    parseHexColor(preset.primaryHex, palette.accentBlue),
                                                                    parseHexColor(preset.glowHex, palette.accentViolet)
                                                                )
                                                            )
                                                        )
                                                )
                                                Column {
                                                    Text(preset.displayName, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                                    Text("${preset.primaryHex} · ${preset.accentHex}", color = palette.textSecondary, fontSize = 11.sp)
                                                }
                                            }
                                            Text(
                                                text = if (selected) "✓ Dipilih" else "Pilih",
                                                color = if (selected) palette.accent else palette.textSecondary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }

                            StudioSection.WALLPAPER -> {
                                Text("Pilih wallpaper terbina dalam atau daripada galeri peranti:", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    listOf(
                                        "mountain-stars" to "Gunung Bintang",
                                        "cyber-navy" to "Cyber Navy",
                                        "luxury-room" to "Ruang TV Premium"
                                    ).forEach { (id, label) ->
                                        OptionChip(label, draft.wallpaperId == id, settings) {
                                            draft = draft.copy(wallpaperId = id, customWallpaperUri = "")
                                        }
                                    }
                                }
                                TvFocusCard(
                                    onClick = { wallpaperPicker.launch("image/*") },
                                    animationLevel = settings.animationLevel,
                                    playSound = settings.navigationSoundsEnabled
                                ) {
                                    Text("Pilih Wallpaper Daripada Galeri", color = palette.accent, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
                                }
                                ToggleRow("Wallpaper Animasi (jika peranti mampu)", draft.animatedWallpaper, settings) {
                                    draft = draft.copy(animatedWallpaper = !draft.animatedWallpaper)
                                }
                            }

                            StudioSection.COLOR -> {
                                ColorRow("Warna Utama", draft.primaryColorHex, settings) { draft = draft.copy(primaryColorHex = it) }
                                ColorRow("Warna Aksen", draft.accentColorHex, settings) { draft = draft.copy(accentColorHex = it) }
                                ColorRow("Warna Glow", draft.glowColorHex, settings) { draft = draft.copy(glowColorHex = it) }
                            }

                            StudioSection.STYLE -> {
                                InterfaceStyle.entries.forEach { style ->
                                    OptionChip(style.displayName, draft.interfaceStyle == style, settings, Modifier.fillMaxWidth()) {
                                        draft = draft.copy(interfaceStyle = style)
                                    }
                                }
                            }

                            StudioSection.ANIMATION -> {
                                Text("Tahap Animasi GPU Mali-T720:", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AnimationLevel.entries.forEach { lvl ->
                                        OptionChip(lvl.displayName, settings.animationLevel == lvl, settings) {
                                            onUpdateAnimation(lvl)
                                        }
                                    }
                                }
                                ToggleRow("Transisi Halaman", draft.pageTransitions, settings) {
                                    draft = draft.copy(pageTransitions = !draft.pageTransitions)
                                }
                                ToggleRow("Efek Cahaya Neon (Glow)", draft.glowEffects, settings) {
                                    draft = draft.copy(glowEffects = !draft.glowEffects)
                                }
                            }

                            StudioSection.LAYOUT -> {
                                Text("Saiz Kad / Ikon:", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CardScale.entries.forEach { sc ->
                                        OptionChip(sc.displayName, settings.cardScale == sc, settings) { onUpdateCardScale(sc) }
                                    }
                                }
                                Text("Susunan Kad:", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    LayoutMode.entries.forEach { mode ->
                                        OptionChip(mode.displayName, draft.layoutMode == mode, settings) { draft = draft.copy(layoutMode = mode) }
                                    }
                                }
                                Text("Saiz Panel:", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PanelSize.entries.forEach { ps ->
                                        OptionChip(ps.displayName, draft.panelSize == ps, settings) { draft = draft.copy(panelSize = ps) }
                                    }
                                }
                            }

                            StudioSection.PROFILES, StudioSection.USERS -> {
                                Text("Simpan & tukar profil tema berasingan dalam DataStore:", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = profileNameInput,
                                        onValueChange = { profileNameInput = it },
                                        placeholder = { Text("Nama profil (cth: Malam Keluarga)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TvFocusCard(
                                        onClick = {
                                            if (profileNameInput.isNotBlank()) {
                                                onSaveProfile(profileNameInput, draftTheme, draft)
                                                statusNote = "Profil '${profileNameInput.trim()}' disimpan."
                                                profileNameInput = ""
                                            }
                                        },
                                        animationLevel = settings.animationLevel,
                                        playSound = settings.navigationSoundsEnabled
                                    ) {
                                        Text("Simpan", color = palette.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
                                    }
                                }
                                if (profiles.isEmpty()) {
                                    Text("Belum ada profil tersimpan.", color = palette.textSecondary, fontSize = 13.sp)
                                } else {
                                    profiles.forEach { profile ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TvFocusCard(
                                                onClick = {
                                                    draftTheme = profile.themePreset
                                                    draft = profile.personalization
                                                    onApplyTheme(profile.themePreset, profile.personalization)
                                                    statusNote = "Profil '${profile.name}' diaktifkan."
                                                },
                                                animationLevel = settings.animationLevel,
                                                playSound = settings.navigationSoundsEnabled,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text(profile.name, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                                                    Text("${profile.themePreset.displayName} · ${profile.updatedAt}", color = palette.textSecondary, fontSize = 11.sp)
                                                }
                                            }
                                            TvFocusCard(
                                                onClick = { onDeleteProfile(profile.id) },
                                                animationLevel = settings.animationLevel,
                                                playSound = settings.navigationSoundsEnabled
                                            ) {
                                                Text("Padam", color = Color(0xFFFCA5A5), modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            StudioSection.PREVIEW -> {
                                Text("Pratonton perubahan sebelum menekan Apply Theme:", color = palette.textSecondary, fontSize = 13.sp)
                                TvFocusCard(
                                    onClick = { showPreviewModal = true },
                                    animationLevel = settings.animationLevel,
                                    playSound = settings.navigationSoundsEnabled
                                ) {
                                    Text("Buka Live Preview", color = palette.accent, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp))
                                }
                            }

                            StudioSection.RESET -> {
                                Text("Kembalikan semua penampilan ke tetapan asal Cyber Navy.", color = palette.textSecondary, fontSize = 13.sp)
                                TvFocusCard(
                                    onClick = {
                                        draftTheme = ImranThemePreset.CYBER
                                        draft = PersonalizationSettings()
                                        onResetAll()
                                        statusNote = "Penampilan dikembalikan kepada tetapan asal."
                                    },
                                    animationLevel = settings.animationLevel,
                                    playSound = settings.navigationSoundsEnabled
                                ) {
                                    Text("Reset Semua Penampilan", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp))
                                }
                            }

                            StudioSection.AMBIENT -> {
                                ToggleRow("Aktifkan Ambient Lighting", draft.ambientLighting, settings) {
                                    draft = draft.copy(ambientLighting = !draft.ambientLighting)
                                }
                                Text("Keamatan Cahaya: ${draft.ambientIntensity}%", color = palette.textPrimary, fontSize = 14.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    listOf(25, 50, 68, 85, 100).forEach { lvl ->
                                        OptionChip("$lvl%", draft.ambientIntensity == lvl, settings) {
                                            draft = draft.copy(ambientIntensity = lvl)
                                        }
                                    }
                                }
                            }

                            StudioSection.SCREENSAVER -> {
                                ScreensaverMode.entries.forEach { mode ->
                                    OptionChip(mode.displayName, draft.screensaverMode == mode, settings, Modifier.fillMaxWidth()) {
                                        draft = draft.copy(screensaverMode = mode)
                                    }
                                }
                                TvFocusCard(
                                    onClick = { showScreensaverPreview = true },
                                    animationLevel = settings.animationLevel,
                                    playSound = settings.navigationSoundsEnabled
                                ) {
                                    Text("Pratonton Screensaver", color = palette.accent, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                                }
                            }

                            StudioSection.WIDGETS -> {
                                ToggleRow("Widget Jam Digital", draft.showWidgetClock, settings) { draft = draft.copy(showWidgetClock = !draft.showWidgetClock) }
                                ToggleRow("Widget Tarikh", draft.showWidgetDate, settings) { draft = draft.copy(showWidgetDate = !draft.showWidgetDate) }
                                ToggleRow("Widget Info Sistem", draft.showWidgetSystem, settings) { draft = draft.copy(showWidgetSystem = !draft.showWidgetSystem) }
                                ToggleRow("Widget Cuaca (memerlukan API cuaca)", draft.showWidgetWeather, settings) { draft = draft.copy(showWidgetWeather = !draft.showWidgetWeather) }
                            }

                            StudioSection.STARTUP -> {
                                val bootStatus = remember {
                                    com.imran.tvos.data.repository.BootExperienceInspector.inspect(context)
                                }
                                var latestBootStatus by remember { mutableStateOf(bootStatus) }

                                ToggleRow("Cinematic Startup Animation (dalam aplikasi)", draft.startupCinematic, settings) {
                                    draft = draft.copy(startupCinematic = !draft.startupCinematic)
                                }

                                Text(
                                    text = "Urutan Full Boot Experience (Tanix TX6 · Android 9)",
                                    color = palette.accent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "1. Kuasa Tanix TX6 -> Boot Logo (${if (latestBootStatus.bootLogoModifiable) "Manual sahaja" else "Asal TX6 dikekalkan"})\n" +
                                        "2. Android Boot Animation (${if (latestBootStatus.bootAnimationModifiable) "Manual sahaja" else "Asal sistem dikekalkan"})\n" +
                                        "3. Android selesai boot -> Lancar Home Launcher (${if (latestBootStatus.isDefaultHomeLauncher) "IMRAN SMART TV" else "Belum ditetapkan"})\n" +
                                        "4. Cinematic Startup Animation IMRAN SMART TV\n" +
                                        "5. Paparan Home Screen IMRAN SMART TV",
                                    color = palette.textPrimary,
                                    fontSize = 12.sp,
                                    lineHeight = 19.sp
                                )

                                Text(
                                    text = "Boot Logo Firmware: ${latestBootStatus.bootLogoStatus}",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Boot Animation Sistem: ${latestBootStatus.bootAnimationStatus}",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Home Launcher Semasa: ${latestBootStatus.currentHomePackage}",
                                    color = if (latestBootStatus.isDefaultHomeLauncher) palette.accent else palette.textSecondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = latestBootStatus.safeStrategySummary,
                                    color = palette.textSecondary,
                                    fontSize = 12.sp
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    TvFocusCard(
                                        onClick = {
                                            com.imran.tvos.data.repository.BootExperienceInspector.openHomeLauncherSettings(context)
                                        },
                                        animationLevel = settings.animationLevel,
                                        playSound = settings.navigationSoundsEnabled,
                                        cornerRadius = 12.dp
                                    ) {
                                        Text(
                                            text = if (latestBootStatus.isDefaultHomeLauncher) "Urus Home Launcher" else "Tetapkan Home Launcher",
                                            color = palette.accent,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                                        )
                                    }
                                    TvFocusCard(
                                        onClick = {
                                            latestBootStatus = com.imran.tvos.data.repository.BootExperienceInspector.inspect(context)
                                            statusNote = "Status firmware disemak secara baca-sahaja."
                                        },
                                        animationLevel = settings.animationLevel,
                                        playSound = settings.navigationSoundsEnabled,
                                        cornerRadius = 12.dp
                                    ) {
                                        Text(
                                            text = "Semak Semula Firmware",
                                            color = palette.textPrimary,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                                        )
                                    }
                                    TvFocusCard(
                                        onClick = onReplayBoot,
                                        animationLevel = settings.animationLevel,
                                        playSound = settings.navigationSoundsEnabled,
                                        cornerRadius = 12.dp
                                    ) {
                                        Text(
                                            text = "Main Semula Animasi",
                                            color = palette.textPrimary,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Keselamatan: IMRAN SMART TV tidak pernah mem-flash firmware atau mengubah boot logo/boot animation secara automatik bagi mengelakkan risiko bootloop.",
                                    color = palette.textSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            StudioSection.VISUALIZER -> {
                                ToggleRow("Efek Visual Muzik (jika kebenaran audio disokong)", draft.visualizerEnabled, settings) {
                                    draft = draft.copy(visualizerEnabled = !draft.visualizerEnabled)
                                }
                                Text(
                                    text = "Menghormati kebenaran RECORD_AUDIO / akses audio Android 9. Tiada gelombang palsu dijana jika tiada aliran audio.",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp
                                )
                            }

                            StudioSection.AI_WALLPAPER -> {
                                Text(
                                    text = "Penjana wallpaper AI memerlukan pelayan API imej luaran yang dikonfigurasi.",
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Status semasa: API penjana wallpaper belum dikonfigurasi pada peranti ini. Tiada imej palsu dijana — anda boleh memilih wallpaper galeri sendiri dalam Wallpaper Studio.",
                                    color = palette.textSecondary,
                                    fontSize = 13.sp
                                )
                            }

                            StudioSection.SCHEDULER -> {
                                ToggleRow("Auto Theme Scheduler (ikut waktu tempatan)", draft.autoScheduleEnabled, settings) {
                                    draft = draft.copy(autoScheduleEnabled = !draft.autoScheduleEnabled)
                                }
                                Text("Tema Siang (${draft.dayStartHour}:00):", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CORE_THEMES.forEach { preset ->
                                        OptionChip(preset.displayName, draft.dayTheme == preset, settings) {
                                            draft = draft.copy(dayTheme = preset)
                                        }
                                    }
                                }
                                Text("Tema Malam (${draft.nightStartHour}:00):", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CORE_THEMES.forEach { preset ->
                                        OptionChip(preset.displayName, draft.nightTheme == preset, settings) {
                                            draft = draft.copy(nightTheme = preset)
                                        }
                                    }
                                }
                            }

                            StudioSection.BACKUP -> {
                                Text("Eksport atau tampal JSON tetapan tema anda:", color = palette.textSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    TvFocusCard(
                                        onClick = {
                                            backupText = onExportJson(draftTheme, draft)
                                            statusNote = "JSON sandaran dijana."
                                        },
                                        animationLevel = settings.animationLevel,
                                        playSound = settings.navigationSoundsEnabled
                                    ) {
                                        Text("Jana Sandaran JSON", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
                                    }
                                    TvFocusCard(
                                        onClick = {
                                            if (backupText.isNotBlank()) {
                                                onImportJson(backupText)
                                                statusNote = "Cubaan pemulihan JSON dihantar."
                                            }
                                        },
                                        animationLevel = settings.animationLevel,
                                        playSound = settings.navigationSoundsEnabled
                                    ) {
                                        Text("Pulihkan JSON", color = palette.textPrimary, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
                                    }
                                }
                                OutlinedTextField(
                                    value = backupText,
                                    onValueChange = { backupText = it },
                                    placeholder = { Text("JSON tetapan tema...") },
                                    minLines = 5,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // BAR BAWAH: Preview, Apply Theme, Reset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xC2081020))
                    .border(1.dp, Color(0x3894A3B8), RoundedCornerShape(18.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Draf aktif: ${draftTheme.displayName} · ${draft.interfaceStyle.displayName}",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvFocusCard(
                        onClick = {
                            draftTheme = ImranThemePreset.CYBER
                            draft = PersonalizationSettings()
                            onResetAll()
                            statusNote = "Direset kepada tetapan asal."
                        },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text("Reset", color = Color(0xFFFCA5A5), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                    }
                    TvFocusCard(
                        onClick = { showPreviewModal = true },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text("Preview", color = palette.textPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                    }
                    TvFocusCard(
                        onClick = {
                            onApplyTheme(draftTheme, draft)
                            statusNote = "Tema '${draftTheme.displayName}' berjaya disimpan ke DataStore."
                        },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text("Apply Theme", color = palette.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 26.dp, vertical = 10.dp))
                    }
                }
            }
        }

        // Overlay Live Preview
        if (showPreviewModal) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD902050B)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .width(560.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xE0091224))
                        .border(2.dp, parseHexColor(draft.accentColorHex, palette.accent), RoundedCornerShape(24.dp))
                        .padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Live Preview — ${draftTheme.displayName}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Gaya: ${draft.interfaceStyle.displayName} · Susunan: ${draft.layoutMode.displayName}", color = palette.textSecondary, fontSize = 14.sp)
                    Text("Ambient Lighting: ${if (draft.ambientLighting) "${draft.ambientIntensity}%" else "Dimatikan"}", color = palette.textSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvFocusCard(onClick = { showPreviewModal = false }) {
                            Text("Tutup", color = palette.textPrimary, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                        }
                        TvFocusCard(onClick = {
                            onApplyTheme(draftTheme, draft)
                            showPreviewModal = false
                            statusNote = "Tema digunakan."
                        }) {
                            Text("Apply Theme", color = palette.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                        }
                    }
                }
            }
        }

        // Overlay Screensaver Preview
        if (showScreensaverPreview) {
            val timeStr = remember { SimpleDateFormat("HH:mm", Locale("ms", "MY")).format(Date()) }
            val dateStr = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale("ms", "MY")).format(Date()) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        when (draft.screensaverMode) {
                            ScreensaverMode.GALAXY -> Brush.radialGradient(listOf(Color(0xFF1E1B4B), Color(0xFF020408)))
                            ScreensaverMode.NATURE -> Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF020617)))
                            else -> Brush.verticalGradient(listOf(Color(0xFF02040A), Color(0xFF050B16)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(timeStr, color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Bold)
                    Text(dateStr, color = palette.accent, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    TvFocusCard(onClick = { showScreensaverPreview = false }) {
                        Text("Tutup Pratonton", color = Color.White, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    settings: AppSettings,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = onClick,
        animationLevel = settings.animationLevel,
        playSound = settings.navigationSoundsEnabled,
        cornerRadius = 12.dp,
        modifier = modifier
    ) {
        Text(
            text = if (selected) "✓ $label" else label,
            color = if (selected) palette.accent else palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    settings: AppSettings,
    onToggle: () -> Unit
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = onToggle,
        animationLevel = settings.animationLevel,
        playSound = settings.navigationSoundsEnabled,
        cornerRadius = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = palette.textPrimary, fontSize = 14.sp)
            Text(
                text = if (checked) "AKTIF" else "MATI",
                color = if (checked) palette.accent else palette.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ColorRow(
    label: String,
    currentHex: String,
    settings: AppSettings,
    onPick: (String) -> Unit
) {
    val palette = LocalImranPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("$label ($currentHex)", color = palette.textSecondary, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            COLOR_SWATCHES.forEach { hex ->
                val color = parseHexColor(hex, palette.accent)
                TvFocusCard(
                    onClick = { onPick(hex) },
                    animationLevel = settings.animationLevel,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 999.dp
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (currentHex.equals(hex, ignoreCase = true)) 2.5.dp else 0.dp,
                                color = Color.White,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}
