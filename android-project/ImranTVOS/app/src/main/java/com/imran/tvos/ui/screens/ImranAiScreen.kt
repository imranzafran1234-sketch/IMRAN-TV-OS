package com.imran.tvos.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.ChatMessage
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun ImranAiScreen(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    errorText: String?,
    settings: AppSettings,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }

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
                    text = "Antara muka perbualan TV · Penyedia boleh ditukar melalui pelayan proksi",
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

        Spacer(modifier = Modifier.height(16.dp))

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
}
