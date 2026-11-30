package com.example.ui.screens.ai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiPrivacyPreferences
import com.example.data.local.entity.ChatMessageEntity
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import org.json.JSONObject

/**
 * Premium Action Confirmation Card rendered inside assistant messages.
 * Displays proposed action details, target module, and requires explicit user confirmation.
 */
@Composable
fun ActionConfirmationCard(
    message: ChatMessageEntity,
    onConfirm: (Long, String, String) -> Unit,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val actionType = message.actionType ?: return
    val payloadJson = message.actionPayload ?: return
    val status = message.actionStatus ?: "PROPOSED"

    val (moduleName, moduleColor, moduleIcon) = when {
        actionType.contains("TASK") -> Triple("Time & Routine", SapphireAccent, Icons.Default.Schedule)
        actionType.contains("GOAL") -> Triple("Life Direction", GoldPrimary, Icons.Default.Flag)
        actionType.contains("NOTE") -> Triple("Digital Organizer", Color(0xFF818CF8), Icons.Default.Description)
        actionType.contains("SKILL") -> Triple("Skill Builder", Color(0xFF10B981), Icons.Default.Psychology)
        actionType.contains("DECISION") -> Triple("Decision Assistant", Color(0xFFF43F5E), Icons.Default.Balance)
        else -> Triple("LIFE OS Core", GoldLight, Icons.Default.AutoAwesome)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("action_confirmation_card_${message.id}"),
        shape = RoundedCornerShape(12.dp),
        color = DarkSurfaceVariant,
        border = BorderStroke(1.dp, moduleColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header with Module badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(moduleColor.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = moduleIcon,
                            contentDescription = null,
                            tint = moduleColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = message.actionTitle ?: "Proposed Action",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = moduleColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, moduleColor.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = message.actionModule ?: moduleName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = moduleColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Summary of what will change
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceElevated, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Parameters to be applied:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )

                // Parse readable fields from payload
                val details = remember(payloadJson) {
                    try {
                        val obj = JSONObject(payloadJson)
                        val list = mutableListOf<String>()
                        if (obj.has("title")) list.add("Title: ${obj.getString("title")}")
                        if (obj.has("name")) list.add("Skill: ${obj.getString("name")}")
                        if (obj.has("category")) list.add("Category: ${obj.getString("category")}")
                        if (obj.has("scheduledTime")) list.add("Time: ${obj.getString("scheduledTime")} (${obj.optString("timeEstimate", "60m")})")
                        if (obj.has("priority")) list.add("Priority: ${obj.getString("priority")}")
                        if (obj.has("deadline")) list.add("Deadline: ${obj.getString("deadline")}")
                        if (obj.has("folderName")) list.add("Folder: ${obj.getString("folderName")}")
                        if (obj.has("framework")) list.add("Framework: ${obj.getString("framework")}")
                        list
                    } catch (e: Exception) {
                        listOf(payloadJson.take(80))
                    }
                }

                details.forEach { detail ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(moduleColor, CircleShape)
                        )
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Status or Action Buttons
            when (status) {
                "CONFIRMED" -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Executed",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Confirmed & Executed in ${message.actionModule ?: moduleName}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }
                "DISMISSED" -> {
                    Text(
                        text = "Action Dismissed",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                else -> {
                    // Action Buttons: Confirm & Execute or Dismiss
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onConfirm(message.id, actionType, payloadJson) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("confirm_action_button_${message.id}"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = moduleColor,
                                contentColor = DarkSurface
                            )
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Confirm & Execute", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { onDismiss(message.id) },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, DarkBorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted),
                            modifier = Modifier.testTag("dismiss_action_button_${message.id}")
                        ) {
                            Text("Dismiss", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Context & Privacy Management Modal for Central AI Assistant.
 */
@Composable
fun AiPrivacySettingsDialog(
    currentPreferences: AiPrivacyPreferences,
    onSavePreferences: (AiPrivacyPreferences) -> Unit,
    onClearChatHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    var prefs by remember { mutableStateOf(currentPreferences) }
    var showClearConfirm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(24.dp))
                Column {
                    Text("AI Context & Privacy", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Control what modules the Central AI can access", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Core Productivity Modules",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight,
                    fontWeight = FontWeight.Bold
                )

                PrivacyToggleRow(
                    label = "Life Direction & Goals",
                    description = "Allow AI to review active goals and milestones",
                    checked = prefs.includeGoals,
                    onCheckedChange = { prefs = prefs.copy(includeGoals = it) }
                )

                PrivacyToggleRow(
                    label = "Time & Routine Planner",
                    description = "Allow AI to inspect today's tasks and schedule",
                    checked = prefs.includeTasks,
                    onCheckedChange = { prefs = prefs.copy(includeTasks = it) }
                )

                PrivacyToggleRow(
                    label = "Skill Builder",
                    description = "Allow AI to access active skills and learning roadmaps",
                    checked = prefs.includeSkills,
                    onCheckedChange = { prefs = prefs.copy(includeSkills = it) }
                )

                PrivacyToggleRow(
                    label = "Digital Organizer & Notes",
                    description = "Allow AI to search notes and organize information",
                    checked = prefs.includeNotes,
                    onCheckedChange = { prefs = prefs.copy(includeNotes = it) }
                )

                PrivacyToggleRow(
                    label = "Decision Assistant",
                    description = "Allow AI to analyze open decisions and frameworks",
                    checked = prefs.includeDecisions,
                    onCheckedChange = { prefs = prefs.copy(includeDecisions = it) }
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sensitive & Confidential Modules (Opt-In)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFF43F5E),
                    fontWeight = FontWeight.Bold
                )

                PrivacyToggleRow(
                    label = "Money Manager Financial Overview",
                    description = "Allow AI to summarize income, expense, and budget totals",
                    checked = prefs.includeFinanceSummary,
                    onCheckedChange = { prefs = prefs.copy(includeFinanceSummary = it) },
                    accentColor = Color(0xFFF43F5E)
                )

                PrivacyToggleRow(
                    label = "Personal Reflection & Mood Logs",
                    description = "Allow AI to synthesize vitality trends and recent lessons",
                    checked = prefs.includeReflections,
                    onCheckedChange = { prefs = prefs.copy(includeReflections = it) },
                    accentColor = Color(0xFFF43F5E)
                )

                Spacer(modifier = Modifier.height(8.dp))
                // Clear History Button
                OutlinedButton(
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF43F5E)),
                    border = BorderStroke(1.dp, Color(0xFFF43F5E).copy(alpha = 0.4f))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear All AI Conversation History")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSavePreferences(prefs)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
            ) {
                Text("Save Preferences", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = DarkSurface,
            title = { Text("Clear Chat History?", color = TextPrimary) },
            text = { Text("This will permanently delete all prior AI chat messages from local device storage.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearChatHistory()
                        showClearConfirm = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E), contentColor = DarkSurface)
                ) {
                    Text("Clear", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun PrivacyToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color = GoldPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = TextMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DarkSurface,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = DarkSurfaceElevated
            )
        )
    }
}

/**
 * Thinking/Generating animation indicator.
 */
@Composable
fun ThinkingIndicator(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("ai_thinking_indicator"),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceElevated,
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(
                color = GoldPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Central AI is analyzing module context...",
                style = MaterialTheme.typography.bodySmall,
                color = GoldLight,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
