package com.example.ui.screens.reflection

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ReflectionEntity
import com.example.ui.components.LifeOsCard
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReflectionDetailView(
    reflection: ReflectionEntity,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("reflection_detail_view"),
        containerColor = Color.Transparent
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Navigation & Actions Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("reflection_detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Column {
                            Text(
                                text = "Reflection Journal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = reflection.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_reflection_button")) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = GoldLight)
                        }
                        IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("delete_reflection_button")) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF43F5E))
                        }
                    }
                }
            }

            // Mood & Vitality Banner
            item {
                LifeOsCard(
                    backgroundColor = DarkSurfaceVariant,
                    borderColor = Color(0xFFF43F5E).copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = reflection.moodEmoji, fontSize = 36.sp)
                            Column {
                                Text(
                                    text = "${reflection.moodLabel} Mindset",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Recorded on ${reflection.date}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }

                        // Vitality Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when (reflection.energyScore) {
                                5 -> GoldContainer
                                4 -> Color(0xFF10B981).copy(alpha = 0.15f)
                                3 -> Color(0xFF38BDF8).copy(alpha = 0.15f)
                                else -> Color(0xFFF43F5E).copy(alpha = 0.15f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when (reflection.energyScore) {
                                    5 -> GoldPrimary.copy(alpha = 0.5f)
                                    4 -> Color(0xFF10B981).copy(alpha = 0.5f)
                                    3 -> Color(0xFF38BDF8).copy(alpha = 0.5f)
                                    else -> Color(0xFFF43F5E).copy(alpha = 0.5f)
                                }
                            )
                        ) {
                            Text(
                                text = "Vitality ${reflection.energyScore}/5",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (reflection.energyScore) {
                                    5 -> GoldLight
                                    4 -> Color(0xFF10B981)
                                    3 -> Color(0xFF38BDF8)
                                    else -> Color(0xFFF43F5E)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (reflection.moodNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DarkSurfaceElevated,
                            border = BorderStroke(1.dp, DarkBorderSubtle)
                        ) {
                            Text(
                                text = "\"${reflection.moodNote}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Freeform Journal Entry
            if (reflection.freeformJournal.isNotBlank()) {
                item {
                    LifeOsCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Daily Journal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )
                            Text(
                                text = reflection.freeformJournal,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
            }

            // Guided Prompts Responses
            val hasGuidedPrompts = reflection.whatWentWell.isNotBlank() ||
                    reflection.whatLearned.isNotBlank() ||
                    reflection.gratitude.isNotBlank() ||
                    reflection.improveTomorrow.isNotBlank()

            if (hasGuidedPrompts) {
                item {
                    LifeOsCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Guided Reflections",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )

                            if (reflection.whatWentWell.isNotBlank()) {
                                GuidedPromptItem(
                                    title = "What went well today?",
                                    content = reflection.whatWentWell,
                                    icon = Icons.Default.CheckCircle,
                                    tint = Color(0xFF10B981)
                                )
                            }

                            if (reflection.whatLearned.isNotBlank()) {
                                GuidedPromptItem(
                                    title = "What did I learn today?",
                                    content = reflection.whatLearned,
                                    icon = Icons.Default.Lightbulb,
                                    tint = Color(0xFF38BDF8)
                                )
                            }

                            if (reflection.gratitude.isNotBlank()) {
                                GuidedPromptItem(
                                    title = "What am I grateful for?",
                                    content = reflection.gratitude,
                                    icon = Icons.Default.Favorite,
                                    tint = Color(0xFFF43F5E)
                                )
                            }

                            if (reflection.improveTomorrow.isNotBlank()) {
                                GuidedPromptItem(
                                    title = "What would I like to improve tomorrow?",
                                    content = reflection.improveTomorrow,
                                    icon = Icons.Default.SelfImprovement,
                                    tint = GoldPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Wins Section
            if (reflection.wins.isNotBlank()) {
                item {
                    LifeOsCard(borderColor = GoldPrimary.copy(alpha = 0.3f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Celebrated Wins & Progress",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = reflection.wins,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // High Leverage Needle Mover & Key Operating Lesson
            if (reflection.needleMover.isNotBlank() || reflection.keyLesson.isNotBlank() || reflection.energyDrainGain.isNotBlank()) {
                item {
                    LifeOsCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Operating Lessons & Focus",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )

                            if (reflection.needleMover.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("High-Leverage Needle Mover:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(reflection.needleMover, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }

                            if (reflection.energyDrainGain.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Energy Gains vs Drains:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(reflection.energyDrainGain, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }

                            if (reflection.keyLesson.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Core Lesson / Takeaway:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(reflection.keyLesson, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // AI Reflection Synthesis
            if (reflection.aiInsight.isNotBlank()) {
                item {
                    LifeOsCard(
                        backgroundColor = DarkSurfaceVariant,
                        borderColor = Color(0xFF818CF8).copy(alpha = 0.4f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF818CF8), modifier = Modifier.size(18.dp))
                                Text(
                                    text = "AI Reflection Synthesis",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = reflection.aiInsight,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }

            // Tags
            if (reflection.tags.isNotBlank()) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        reflection.tags.split(",", "#", " ").map { it.trim().trimStart('#') }.filter { it.isNotBlank() }.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, DarkBorderSubtle)
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DarkSurface,
            title = { Text("Delete Entry?", color = TextPrimary) },
            text = { Text("Are you sure you want to permanently delete this journal reflection?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E), contentColor = DarkSurface)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun GuidedPromptItem(
    title: String,
    content: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = DarkSurfaceElevated,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(tint.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = content, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
        }
    }
}
