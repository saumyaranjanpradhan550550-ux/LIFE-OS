package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.AutoAwesome
import com.example.ai.voice.VoiceState
import com.example.ui.screens.ai.VoiceAssistantView
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.ai.remote.AiBackendConfig
import com.example.ai.remote.AiProvider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.ChatMessageEntity
import com.example.ui.LifeOsViewModel
import com.example.ui.screens.ai.ActionConfirmationCard
import com.example.ui.screens.ai.AiPrivacySettingsDialog
import com.example.ui.screens.ai.ThinkingIndicator
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldWarm
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingAi.collectAsStateWithLifecycle()
    val privacyPreferences by viewModel.aiPrivacyPreferences.collectAsStateWithLifecycle()

    val aiStatus by viewModel.aiProviderStatus.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val voiceRecognizedText by viewModel.voiceRecognizedText.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("chat") } // "chat" or "voice"
    var inputText by remember { mutableStateOf("") }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAiConfigDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val hasMicPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    var permissionGranted by remember { mutableStateOf(hasMicPermission) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            viewModel.startVoiceListening()
        } else {
            Toast.makeText(context, "Microphone permission required for voice input", Toast.LENGTH_SHORT).show()
        }
    }

    // Auto-fill input text when dictating in chat mode
    LaunchedEffect(voiceRecognizedText) {
        if (activeTab == "chat" && voiceRecognizedText.isNotBlank()) {
            inputText = voiceRecognizedText
        }
    }

    val quickActionPrompts = listOf(
        "📅 Plan my day and prioritize tasks" to "Planning",
        "🎯 Review my active goals" to "Goals",
        "⚡ Add high-priority deep work block" to "Tasks",
        "📚 Create 30-day skill learning plan" to "Skills",
        "📝 Search notes for executive directives" to "Notes",
        "⚖️ Help me evaluate a strategic decision" to "Decisions",
        "💳 Financial overview" to "Finance",
        "🧘 Review my energy & reflection pulse" to "Reflection"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_assistant_screen")
    ) {
        // Top AI Assistant Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurfaceVariant,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(GoldPrimary, Color(0xFFF59E0B), Color(0xFFD97706))
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = DarkSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Central AI Life Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (aiStatus.isLiveCloud) Color(0xFF10B981).copy(alpha = 0.15f) else GoldPrimary.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, if (aiStatus.isLiveCloud) Color(0xFF10B981).copy(alpha = 0.4f) else GoldPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clickable { showAiConfigDialog = true }
                                    .testTag("ai_provider_status_badge")
                            ) {
                                Text(
                                    text = aiStatus.provider.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (aiStatus.isLiveCloud) Color(0xFF10B981) else GoldLight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (aiStatus.isLiveCloud) {
                                "${aiStatus.modelName} • ${if (aiStatus.lastTokensUsed > 0) "${aiStatus.lastTokensUsed} tokens" else "Live Cloud Active"}"
                            } else {
                                "On-Device Engine • Grounded cross-module reasoning"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { showAiConfigDialog = true },
                        modifier = Modifier.testTag("ai_model_config_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Model & Engine Settings",
                            tint = GoldLight
                        )
                    }

                    IconButton(
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.testTag("ai_privacy_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Privacy & Context",
                            tint = GoldLight
                        )
                    }

                    IconButton(
                        onClick = { viewModel.clearChat() },
                        modifier = Modifier.testTag("ai_clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ClearAll,
                            contentDescription = "Clear Chat",
                            tint = TextMuted
                        )
                    }
                }
            }
        }

        // Assistant Mode Selector: Text Chat vs Voice Assistant
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurfaceVariant)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        if (voiceState == VoiceState.SPEAKING) viewModel.stopVoiceSpeaking()
                        activeTab = "chat"
                    }
                    .testTag("tab_chat_mode"),
                color = if (activeTab == "chat") GoldPrimary else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = if (activeTab == "chat") DarkSurface else TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "💬 Text Chat",
                        fontWeight = if (activeTab == "chat") FontWeight.Bold else FontWeight.Normal,
                        color = if (activeTab == "chat") DarkSurface else TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { activeTab = "voice" }
                    .testTag("tab_voice_mode"),
                color = if (activeTab == "voice") GoldPrimary else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = if (activeTab == "voice") DarkSurface else TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "🎙️ Voice Assistant",
                        fontWeight = if (activeTab == "voice") FontWeight.Bold else FontWeight.Normal,
                        color = if (activeTab == "voice") DarkSurface else TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (activeTab == "voice") {
            VoiceAssistantView(
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        } else {
            // Quick Context Filter Pills Strip
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickActionPrompts.forEach { (prompt, label) ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { viewModel.sendAiMessage(prompt) }
                            .testTag("suggested_prompt_${label.lowercase()}"),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldWarm,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Chat Message Stream
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        CentralAiWelcomeCard(
                            onPromptClick = { prompt -> viewModel.sendAiMessage(prompt) }
                        )
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        CentralAiMessageItem(
                            message = msg,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(msg.message))
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            onSpeak = {
                                viewModel.speakAssistantMessage(msg.message)
                            },
                            onConfirmAction = { id, type, payload ->
                                viewModel.confirmAndExecuteAiAction(id, type, payload)
                                Toast.makeText(context, "Action confirmed & executed!", Toast.LENGTH_SHORT).show()
                            },
                            onDismissAction = { id ->
                                viewModel.dismissAiAction(id)
                                Toast.makeText(context, "Action dismissed", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                if (isGenerating) {
                    item {
                        ThinkingIndicator()
                    }
                }
            }

            // Chat Input Box & Privacy Indicator
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding(),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorderSubtle)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Ask Central AI (e.g. 'Plan my day', 'Add task', 'Find note')...", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = DarkSurfaceElevated,
                                unfocusedContainerColor = DarkSurfaceElevated
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_input_field"),
                            maxLines = 4
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        // Quick Dictation Mic Button
                        IconButton(
                            onClick = {
                                if (voiceState == VoiceState.LISTENING) {
                                    viewModel.stopVoiceListening()
                                } else {
                                    if (permissionGranted) {
                                        viewModel.startVoiceListening()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    if (voiceState == VoiceState.LISTENING) Color(0xFFEF4444) else DarkSurfaceElevated,
                                    CircleShape
                                )
                                .border(1.dp, if (voiceState == VoiceState.LISTENING) Color(0xFFEF4444) else GoldPrimary.copy(alpha = 0.5f), CircleShape)
                                .testTag("ai_quick_mic_button")
                        ) {
                            Icon(
                                imageVector = if (voiceState == VoiceState.LISTENING) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Voice Dictate",
                                tint = if (voiceState == VoiceState.LISTENING) Color.White else GoldLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    val text = inputText
                                    inputText = ""
                                    viewModel.clearVoiceRecognizedText()
                                    viewModel.sendAiMessage(text)
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .background(GoldPrimary, CircleShape)
                                .testTag("ai_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = DarkSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                            Text(
                                text = "Private on-device context • Explicit action confirmation required",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }

                        Text(
                            text = "LIFE OS v1.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }

    // Privacy & Context Preferences Dialog
    if (showPrivacyDialog) {
        AiPrivacySettingsDialog(
            currentPreferences = privacyPreferences,
            onSavePreferences = { newPrefs ->
                viewModel.updateAiPrivacyPreferences(newPrefs)
                Toast.makeText(context, "AI Privacy preferences saved", Toast.LENGTH_SHORT).show()
            },
            onClearChatHistory = {
                viewModel.clearChat()
                Toast.makeText(context, "Chat history cleared", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showPrivacyDialog = false }
        )
    }

    // AI Architecture & Model Settings Dialog
    if (showAiConfigDialog) {
        AlertDialog(
            onDismissRequest = { showAiConfigDialog = false },
            containerColor = DarkSurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(22.dp))
                    Text("AI Architecture & Model Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (aiStatus.isLiveCloud) Color(0xFF10B981).copy(alpha = 0.3f) else GoldPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Active Engine:", color = TextMuted, fontSize = 12.sp)
                                Text(
                                    aiStatus.provider.label,
                                    color = if (aiStatus.isLiveCloud) Color(0xFF10B981) else GoldLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("API Key Status:", color = TextMuted, fontSize = 12.sp)
                                Text(
                                    AiBackendConfig.getMaskedKey(),
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Security Policy:", color = TextMuted, fontSize = 12.sp)
                                Text("Zero-Trust • No Key In Logs", color = SapphireAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Text("Model Selection:", style = MaterialTheme.typography.labelSmall, color = GoldLight, fontWeight = FontWeight.Bold)

                    AiBackendConfig.availableModels.forEach { (modelId, label) ->
                        val isSelected = AiBackendConfig.activeModel == modelId
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) GoldPrimary.copy(alpha = 0.12f) else DarkSurfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setAiModel(modelId)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = TextPrimary, fontSize = 13.sp)
                                    Text(text = modelId, color = TextMuted, fontSize = 11.sp)
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = GoldLight, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Text(
                        text = "To enable live Google Gemini Cloud generation, open the Secrets panel in AI Studio and configure GEMINI_API_KEY. The key is accessed securely server-side and is never exposed in client logs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAiConfigDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

/**
 * Message bubble with markdown styling, action proposal card, and context source tags.
 */
@Composable
fun CentralAiMessageItem(
    message: ChatMessageEntity,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    onConfirmAction: (Long, String, String) -> Unit,
    onDismissAction: (Long) -> Unit
) {
    val isAssistant = message.sender == "assistant"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAssistant) Arrangement.Start else Arrangement.End
    ) {
        if (isAssistant) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(GoldPrimary.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI",
                    tint = GoldLight,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isAssistant) 4.dp else 16.dp,
                bottomEnd = if (isAssistant) 16.dp else 4.dp
            ),
            color = if (isAssistant) DarkSurfaceElevated else GoldContainer,
            border = BorderStroke(1.dp, if (isAssistant) DarkBorderSubtle else GoldPrimary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(if (isAssistant) 0.92f else 0.85f)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Main Message Body
                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    lineHeight = 22.sp
                )

                // Interactive Action Confirmation Card if action was proposed
                if (isAssistant && message.actionType != null && message.actionPayload != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    ActionConfirmationCard(
                        message = message,
                        onConfirm = onConfirmAction,
                        onDismiss = onDismissAction
                    )
                }

                // Assistant Footer: Context tags + Copy & Speak actions
                if (isAssistant) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!message.contextTags.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = DarkSurfaceVariant,
                                border = BorderStroke(1.dp, DarkBorderSubtle)
                            ) {
                                Text(
                                    text = message.contextTags,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = onSpeak,
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("ai_message_speak_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read Aloud",
                                    tint = GoldLight,
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            IconButton(
                                onClick = onCopy,
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("ai_message_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!isAssistant) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(DarkSurfaceElevated, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "User",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Welcoming empty state introducing the capabilities of the Central AI Life Assistant.
 */
@Composable
fun CentralAiWelcomeCard(
    onPromptClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("central_ai_welcome_card"),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceElevated,
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(GoldPrimary.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "Central AI Life Assistant Ready",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Unified executive intelligence for all 8 LIFE OS modules",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Text(
                text = "I connect to your active goals, daily schedule, learning roadmaps, and digital organizer to deliver actionable strategic clarity. I always ask for your confirmation before creating or updating records.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                lineHeight = 20.sp
            )

            Text(
                text = "Tap a capability to get started:",
                style = MaterialTheme.typography.labelSmall,
                color = GoldLight,
                fontWeight = FontWeight.Bold
            )

            val starters = listOf(
                "📅 Plan my day and prioritize high-leverage tasks" to "Tackles today's schedule and proposes focused blocks",
                "🎯 Review active goals and break down in-flight milestones" to "Audits progress across Life Direction",
                "📚 Structure a 30-day skill mastery plan for System Design" to "Generates a 4-week deliberate practice track",
                "📝 Search my organizer notes for strategic directives" to "Queries your private notes and knowledge vault"
            )

            starters.forEach { (prompt, desc) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onPromptClick(prompt) },
                    shape = RoundedCornerShape(10.dp),
                    color = DarkSurfaceVariant,
                    border = BorderStroke(1.dp, DarkBorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
