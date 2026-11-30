package com.example.ui.screens.ai

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.voice.VoiceLanguage
import com.example.ai.voice.VoiceState
import com.example.ui.LifeOsViewModel
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldWarm
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium Voice Assistant Screen for LIFE OS.
 * Features animated audio visualizer waves, Speech-to-Text transcript review & editing,
 * real Gemini cloud backend integration, Text-to-Speech playback with Stop controls,
 * mute/unmute toggles, and seamless English/Hindi bilingual interaction.
 */
@Composable
fun VoiceAssistantView(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val recognizedText by viewModel.voiceRecognizedText.collectAsStateWithLifecycle()
    val soundLevel by viewModel.voiceSoundLevel.collectAsStateWithLifecycle()
    val errorMessage by viewModel.voiceErrorMessage.collectAsStateWithLifecycle()
    val isMuted by viewModel.isVoiceMuted.collectAsStateWithLifecycle()
    val language by viewModel.voiceLanguage.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingAi.collectAsStateWithLifecycle()

    var isEditingText by remember { mutableStateOf(false) }
    var editableText by remember { mutableStateOf("") }

    // Keep editable buffer in sync with incoming recognition when not actively editing
    LaunchedEffect(recognizedText) {
        if (!isEditingText) {
            editableText = recognizedText
        }
    }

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
            Toast.makeText(context, "Microphone permission is required for Voice Assistant", Toast.LENGTH_LONG).show()
        }
    }

    val isRecognitionAvailable = remember { viewModel.isSpeechRecognitionAvailable() }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("voice_assistant_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Toolbar: Bilingual Language Selector & Voice Output Controls
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurfaceElevated,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Language Switcher (English / Hindi)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Language",
                        tint = GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSurfaceVariant)
                            .padding(2.dp)
                    ) {
                        VoiceLanguage.entries.forEach { lang ->
                            val isSelected = language == lang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) GoldPrimary else Color.Transparent)
                                    .clickable { viewModel.setVoiceLanguage(lang) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("lang_toggle_${lang.code}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (lang == VoiceLanguage.ENGLISH) "EN" else "हिन्दी",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) DarkSurface else TextMuted
                                )
                            }
                        }
                    }
                }

                // Voice Mute & Audio Playback Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.toggleVoiceMute() },
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (isMuted) Color(0xFFEF4444).copy(alpha = 0.15f) else GoldPrimary.copy(alpha = 0.15f), CircleShape)
                            .testTag("voice_mute_toggle")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeMute else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "Unmute Speech" else "Mute Speech",
                            tint = if (isMuted) Color(0xFFEF4444) else GoldLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (voiceState == VoiceState.SPEAKING) {
                        IconButton(
                            onClick = { viewModel.stopVoiceSpeaking() },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFEF4444).copy(alpha = 0.2f), CircleShape)
                                .testTag("voice_stop_speaking_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop Speaking",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hardware / Permission Warning if unavailable
        if (!isRecognitionAvailable) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF59E0B).copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                    Text(
                        text = "Device speech recognition is unavailable on this emulator. You can type using the chat keyboard below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF59E0B)
                    )
                }
            }
        }

        // Animated Voice Visualizer Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
            contentAlignment = Alignment.Center
        ) {
            VoiceWaveVisualizer(
                voiceState = if (isGenerating) VoiceState.PROCESSING else voiceState,
                soundLevel = soundLevel,
                modifier = Modifier.fillMaxSize()
            )

            // Central Glowing Mic Button
            val isListening = voiceState == VoiceState.LISTENING
            val isSpeaking = voiceState == VoiceState.SPEAKING

            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            listOf(
                                when {
                                    isListening -> Color(0xFFEF4444)
                                    isSpeaking -> SapphireAccent
                                    isGenerating -> Color(0xFFF59E0B)
                                    else -> GoldPrimary
                                },
                                when {
                                    isListening -> Color(0xFFB91C1C)
                                    isSpeaking -> Color(0xFF1E3A8A)
                                    isGenerating -> Color(0xFFD97706)
                                    else -> GoldWarm
                                }
                            )
                        )
                    )
                    .clickable {
                        when {
                            isSpeaking -> viewModel.stopVoiceSpeaking()
                            isListening -> viewModel.stopVoiceListening()
                            else -> {
                                if (permissionGranted) {
                                    viewModel.startVoiceListening()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                    }
                    .testTag("voice_central_mic_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isSpeaking -> Icons.Default.Stop
                        isListening -> Icons.Default.Mic
                        else -> Icons.Default.Mic
                    },
                    contentDescription = "Voice Action",
                    tint = DarkSurface,
                    modifier = Modifier.size(42.dp)
                )
            }
        }

        // State Status Label
        Text(
            text = when {
                isGenerating -> "Synthesizing executive response..."
                voiceState == VoiceState.LISTENING -> "Listening... Speak now"
                voiceState == VoiceState.PROCESSING -> "Processing speech transcription..."
                voiceState == VoiceState.SPEAKING -> "Reading assistant reply aloud..."
                voiceState == VoiceState.ERROR -> errorMessage ?: "Voice recognition error"
                language == VoiceLanguage.HINDI -> "बोलने के लिए माइक बटन दबाएं"
                else -> "Tap microphone to speak"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = when {
                voiceState == VoiceState.LISTENING -> Color(0xFFEF4444)
                voiceState == VoiceState.SPEAKING -> SapphireAccent
                voiceState == VoiceState.ERROR -> Color(0xFFF59E0B)
                else -> TextPrimary
            },
            textAlign = TextAlign.Center
        )

        // Live Transcript Review & Editing Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceElevated,
            border = BorderStroke(1.dp, if (editableText.isNotBlank()) GoldPrimary.copy(alpha = 0.45f) else DarkBorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Spoken Query Transcript:",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldLight,
                        fontWeight = FontWeight.Bold
                    )

                    if (editableText.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { isEditingText = !isEditingText },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("edit_transcript_button")
                            ) {
                                Icon(
                                    imageVector = if (isEditingText) Icons.Default.Check else Icons.Default.Edit,
                                    contentDescription = "Edit Transcript",
                                    tint = GoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.clearVoiceRecognizedText()
                                    editableText = ""
                                    isEditingText = false
                                },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("clear_transcript_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear Transcript",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (isEditingText) {
                    OutlinedTextField(
                        value = editableText,
                        onValueChange = {
                            editableText = it
                            viewModel.updateVoiceRecognizedText(it)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_transcript_edit_field"),
                        minLines = 2
                    )
                } else {
                    Text(
                        text = if (editableText.isNotBlank()) editableText else "Your spoken words will appear here in real-time. You can edit the transcript before sending.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (editableText.isNotBlank()) TextPrimary else TextMuted,
                        lineHeight = 22.sp
                    )
                }

                // Dispatch / Send Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (editableText.isNotBlank()) {
                                val promptToSend = editableText
                                viewModel.clearVoiceRecognizedText()
                                editableText = ""
                                isEditingText = false
                                viewModel.sendAiMessage(promptToSend, speakResponse = true)
                            }
                        },
                        enabled = editableText.isNotBlank() && !isGenerating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = DarkSurface,
                            disabledContainerColor = DarkBorderSubtle,
                            disabledContentColor = TextMuted
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("voice_send_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Send to AI", fontWeight = FontWeight.Bold)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick Bilingual Voice Prompts
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (language == VoiceLanguage.HINDI) "त्वरित सुझाव (Tap to Ask):" else "Quick Voice Inquiries (Tap to Ask):",
                style = MaterialTheme.typography.labelSmall,
                color = GoldLight,
                fontWeight = FontWeight.Bold
            )

            val starterPrompts = if (language == VoiceLanguage.HINDI) {
                listOf(
                    "📅 आज का मेरा शेड्यूल और टास्क प्लान करो",
                    "🎯 मेरे एक्टिव गोल्स की समीक्षा करो",
                    "💳 मेरा वित्तीय सारांश बताओ",
                    "⚡ डीप वर्क में फोकस कैसे बनाए रखें?"
                )
            } else {
                listOf(
                    "📅 Plan my daily schedule and priorities",
                    "🎯 Review my active goals and milestones",
                    "💳 Summarize my cash flow and finances",
                    "⚡ How do I maintain peak deep work focus?"
                )
            }

            val promptScrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(promptScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                starterPrompts.forEach { prompt ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                editableText = prompt
                                viewModel.updateVoiceRecognizedText(prompt)
                                viewModel.sendAiMessage(prompt, speakResponse = true)
                            }
                            .testTag("voice_prompt_${prompt.take(10)}"),
                        color = DarkSurfaceVariant,
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Animated audio waveform and orbital visualizer responsive to VoiceState and soundLevel.
 */
@Composable
fun VoiceWaveVisualizer(
    voiceState: VoiceState,
    soundLevel: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_visualizer")

    // Pulsing scale for Idle and Listening
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Smooth spinning for Processing
    val spinRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_rotation"
    )

    // Acoustic wave undulation for Speaking
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_offset"
    )

    val animatedSoundLevel by animateFloatAsState(
        targetValue = soundLevel,
        animationSpec = tween(100),
        label = "sound_level"
    )

    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val baseRadius = 56.dp.toPx()

        when (voiceState) {
            VoiceState.LISTENING -> {
                // Expanding sound-wave rings based on real microphone soundLevel
                val ring1 = baseRadius + (animatedSoundLevel * 45.dp.toPx())
                val ring2 = baseRadius + (animatedSoundLevel * 75.dp.toPx())

                drawCircle(
                    color = Color(0xFFEF4444).copy(alpha = 0.22f),
                    radius = ring2,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFEF4444).copy(alpha = 0.40f),
                    radius = ring1,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 4.dp.toPx())
                )

                // 8 radial audio frequency bars
                val barCount = 12
                val angleStep = 360f / barCount
                for (i in 0 until barCount) {
                    val angleRad = Math.toRadians((i * angleStep).toDouble()).toFloat()
                    val barHeight = (12.dp.toPx() + (animatedSoundLevel * 30.dp.toPx())) * (0.6f + (i % 3) * 0.2f)
                    val startR = baseRadius + 8.dp.toPx()
                    val endR = startR + barHeight

                    val startX = centerX + startR * cos(angleRad)
                    val startY = centerY + startR * sin(angleRad)
                    val endX = centerX + endR * cos(angleRad)
                    val endY = centerY + endR * sin(angleRad)

                    drawLine(
                        color = GoldPrimary,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            VoiceState.PROCESSING -> {
                // Rotating executive deliberation dual-gradient orbital arcs
                val arcRadius = baseRadius + 14.dp.toPx()
                drawArc(
                    brush = Brush.sweepGradient(listOf(GoldPrimary, SapphireAccent, Color.Transparent)),
                    startAngle = spinRotation,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = Offset(centerX - arcRadius, centerY - arcRadius),
                    size = androidx.compose.ui.geometry.Size(arcRadius * 2, arcRadius * 2),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            VoiceState.SPEAKING -> {
                // Rhythmic acoustic voice undulations
                val barCount = 9
                val totalWidth = 140.dp.toPx()
                val barSpacing = totalWidth / (barCount - 1)
                val startX = centerX - (totalWidth / 2f)

                for (i in 0 until barCount) {
                    val x = startX + i * barSpacing
                    val phase = waveOffset + (i * 0.7f)
                    val height = (15.dp.toPx() + 25.dp.toPx() * (0.5f + 0.5f * sin(phase)))

                    drawLine(
                        brush = Brush.verticalGradient(listOf(GoldLight, SapphireAccent)),
                        start = Offset(x, centerY - height),
                        end = Offset(x, centerY + height),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                drawCircle(
                    color = SapphireAccent.copy(alpha = 0.25f),
                    radius = baseRadius + 16.dp.toPx(),
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            else -> {
                // Ambient idle golden glow
                drawCircle(
                    color = GoldPrimary.copy(alpha = 0.15f),
                    radius = baseRadius * pulseScale,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}
