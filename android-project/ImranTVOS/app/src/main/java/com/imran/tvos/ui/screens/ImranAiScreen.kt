package com.imran.tvos.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.ChatMessage
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.data.repository.DigitalAssistantHelper
import com.imran.tvos.ui.components.AppLogoIcon
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun ImranAiScreen(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    errorText: String?,
    settings: AppSettings,
    installedApps: List<TvApp>,
    onOpenApp: (TvApp) -> Unit,
    onSetCustomAiApp: (String, String) -> Unit,
    onClearCustomAiApp: () -> Unit,
    onToggleAutoLaunchCustomAi: (Boolean) -> Unit,
    onToggleUseSystemAssistant: (Boolean) -> Unit,
    onOpenDigitalAssistantSettings: () -> Unit,
    onLaunchDigitalAssistant: () -> Unit,
    onSend: (String) -> Unit,
    onSendToExternal: (String) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var draft by remember { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }
    var assistantStatus by remember(context) { mutableStateOf(DigitalAssistantHelper.inspect(context)) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                assistantStatus = DigitalAssistantHelper.inspect(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val selectedCustomApp = remember(installedApps, settings.customAiPackageName) {
        if (settings.customAiPackageName.isBlank()) {
            null
        } else {
            installedApps.firstOrNull { it.packageName == settings.customAiPackageName }
        }
    }
    val hasCustomAi = settings.customAiPackageName.isNotBlank()
    val customAiLabel = settings.customAiAppLabel.ifBlank { selectedCustomApp?.label ?: settings.customAiPackageName }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onSend(spoken)
            }
        }
    }

    val voiceAvailable = remember(context) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.resolveActivity(context.packageManager) != null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("IMRAN AI", color = palette.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Chat kekal dalam IMRAN SMART TV walaupun disambung ke Apl Pembantu Digital Android TV / aplikasi AI pilihan",
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvFocusCard(onClick = onClear, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                        Text("Kosongkan", color = palette.textPrimary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                    TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                        Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bar Pelancar Aplikasi AI Sendiri
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface.copy(alpha = 0.90f), RoundedCornerShape(16.dp))
                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (hasCustomAi) {
                        AppLogoIcon(
                            drawable = selectedCustomApp?.icon,
                            label = customAiLabel,
                            size = 42.dp,
                            cornerRadius = 10.dp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasCustomAi) "Aplikasi AI Saya: $customAiLabel" else "Aplikasi AI Saya: Belum dipilih",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (hasCustomAi) {
                                settings.customAiPackageName
                            } else {
                                "Pilih APK AI ciptaan anda yang dipasang pada Tanix TX6"
                            },
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    TvFocusCard(
                        onClick = { showPicker = true },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 10.dp
                    ) {
                        Text(
                            text = if (hasCustomAi) "Tukar Aplikasi" else "Pilih Aplikasi AI",
                            color = palette.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }

                    if (hasCustomAi) {
                        TvFocusCard(
                            onClick = {
                                val target = selectedCustomApp ?: TvApp(
                                    packageName = settings.customAiPackageName,
                                    label = customAiLabel,
                                    icon = null
                                )
                                onOpenApp(target)
                            },
                            playSound = settings.navigationSoundsEnabled,
                            cornerRadius = 10.dp
                        ) {
                            Text(
                                text = "Buka Terus",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }

                        TvFocusCard(
                            onClick = { onToggleAutoLaunchCustomAi(!settings.autoLaunchCustomAi) },
                            playSound = settings.navigationSoundsEnabled,
                            cornerRadius = 10.dp
                        ) {
                            Text(
                                text = if (settings.autoLaunchCustomAi) "Auto-Buka: ON" else "Auto-Buka: OFF",
                                color = if (settings.autoLaunchCustomAi) palette.accent else palette.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }

                        TvFocusCard(
                            onClick = onClearCustomAiApp,
                            playSound = settings.navigationSoundsEnabled,
                            cornerRadius = 10.dp
                        ) {
                            Text(
                                text = "Buang",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bar Pilihan Apl Pembantu Digital (Tetapan Android TV)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface.copy(alpha = 0.90f), RoundedCornerShape(16.dp))
                    .border(
                        width = 1.dp,
                        color = if (settings.useSystemDigitalAssistant) palette.accent else palette.borderSubtle,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Apl Pembantu Digital (Tetapan Android TV): ${assistantStatus.label}",
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (assistantStatus.hasAssistant) {
                            "Bersambung: ${assistantStatus.packageName} · Chat kekal di sini (butang Hantar ke Apl untuk buka luar)"
                        } else {
                            "Tetapkan Apl Pembantu Digital dalam Tetapan Android TV — ruang chat ini tetap kekal di dalam aplikasi"
                        },
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    TvFocusCard(
                        onClick = onOpenDigitalAssistantSettings,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 10.dp
                    ) {
                        Text(
                            text = "Tetapan Android TV",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }

                    TvFocusCard(
                        onClick = onLaunchDigitalAssistant,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 10.dp
                    ) {
                        Text(
                            text = "Buka Pembantu",
                            color = palette.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }

                    TvFocusCard(
                        onClick = { onToggleUseSystemAssistant(!settings.useSystemDigitalAssistant) },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 10.dp
                    ) {
                        Text(
                            text = if (settings.useSystemDigitalAssistant) "Guna: ON" else "Guna: OFF",
                            color = if (settings.useSystemDigitalAssistant) palette.accent else palette.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (msg.isUser) palette.surfaceElevated else palette.surface,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(18.dp)
                    ) {
                        Text(
                            text = if (msg.isUser) "Anda" else "IMRAN AI",
                            color = if (msg.isUser) palette.accent else palette.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = msg.text,
                            color = palette.textPrimary,
                            fontSize = 18.sp,
                            lineHeight = 26.sp
                        )
                    }
                }
                if (isLoading) {
                    item {
                        Text("IMRAN AI sedang menjana jawapan...", color = palette.accent, fontSize = 15.sp)
                    }
                }
                if (!errorText.isNullOrBlank()) {
                    item {
                        Text(errorText, color = palette.textPrimary, fontSize = 15.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Taip soalan untuk IMRAN AI...", color = palette.textSecondary) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                if (settings.aiVoiceEnabled && voiceAvailable) {
                    TvFocusCard(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ms-MY")
                            }
                            runCatching { speechLauncher.launch(intent) }
                        },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text("Suara", color = palette.textPrimary, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                    }
                }
                if (hasCustomAi || settings.useSystemDigitalAssistant) {
                    TvFocusCard(
                        onClick = {
                            val toForward = draft.trim().ifBlank {
                                messages.lastOrNull { it.isUser }?.text.orEmpty()
                            }
                            onSendToExternal(toForward)
                        },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = "Hantar ke Apl",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }
                TvFocusCard(
                    onClick = {
                        val toSend = draft.trim()
                        if (toSend.isNotBlank()) {
                            onSend(toSend)
                            draft = ""
                        }
                    },
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text("Hantar", color = palette.accent, modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp))
                }
            }
        }

        // Overlay Pemilih Aplikasi AI Saya (semua aplikasi terpasang daripada PackageManager)
        if (showPicker) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD902050D))
                    .padding(horizontal = 48.dp, vertical = 34.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.surface, RoundedCornerShape(20.dp))
                        .border(1.dp, palette.borderSubtle, RoundedCornerShape(20.dp))
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Pilih Aplikasi AI Saya",
                                color = palette.textPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pilih mana-mana aplikasi terpasang pada Tanix TX6 sebagai pelancar AI anda.",
                                color = palette.textSecondary,
                                fontSize = 13.sp
                            )
                        }
                        TvFocusCard(
                            onClick = { showPicker = false },
                            playSound = settings.navigationSoundsEnabled,
                            cornerRadius = 12.dp
                        ) {
                            Text(
                                text = "Tutup",
                                color = palette.accent,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (installedApps.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Tiada aplikasi terpasang ditemui pada peranti ini.",
                                color = palette.textSecondary,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(installedApps, key = { it.packageName }) { app ->
                                val isSelected = app.packageName == settings.customAiPackageName
                                TvFocusCard(
                                    onClick = {
                                        onSetCustomAiApp(app.packageName, app.label)
                                        showPicker = false
                                    },
                                    playSound = settings.navigationSoundsEnabled,
                                    cornerRadius = 14.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        AppLogoIcon(
                                            drawable = app.icon,
                                            label = app.label,
                                            size = 44.dp,
                                            cornerRadius = 10.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isSelected) "✓ ${app.label}" else app.label,
                                                color = if (isSelected) palette.accent else palette.textPrimary,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = app.packageName,
                                                color = palette.textSecondary,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
