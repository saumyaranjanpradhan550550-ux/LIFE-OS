package com.example.ui.screens.reflection

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.ReflectionEntity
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun JournalEditorDialog(
    initialReflection: ReflectionEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        date: String,
        energyScore: Int,
        moodEmoji: String,
        moodLabel: String,
        moodNote: String,
        freeformJournal: String,
        whatWentWell: String,
        whatLearned: String,
        gratitude: String,
        improveTomorrow: String,
        wins: String,
        tags: String,
        keyLesson: String,
        needleMover: String,
        drainGain: String
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val isEditing = initialReflection != null && initialReflection.id > 0

    var date by remember { mutableStateOf(initialReflection?.date ?: ReflectionPatternEngine.formatDateToday()) }
    var selectedMood by remember {
        mutableStateOf(
            if (initialReflection != null) MoodPresets.fromEmoji(initialReflection.moodEmoji)
            else MoodPresets.ALL[1] // Good
        )
    }
    var energyScore by remember { mutableIntStateOf(initialReflection?.energyScore ?: selectedMood.defaultEnergy) }
    var moodNote by remember { mutableStateOf(initialReflection?.moodNote ?: "") }
    var freeformJournal by remember { mutableStateOf(initialReflection?.freeformJournal ?: "") }

    // Guided Prompts
    var whatWentWell by remember { mutableStateOf(initialReflection?.whatWentWell ?: "") }
    var whatLearned by remember { mutableStateOf(initialReflection?.whatLearned ?: "") }
    var gratitude by remember { mutableStateOf(initialReflection?.gratitude ?: "") }
    var improveTomorrow by remember { mutableStateOf(initialReflection?.improveTomorrow ?: "") }

    // Wins and Lessons
    var wins by remember { mutableStateOf(initialReflection?.wins ?: "") }
    var keyLesson by remember { mutableStateOf(initialReflection?.keyLesson ?: "") }
    var needleMover by remember { mutableStateOf(initialReflection?.needleMover ?: "") }
    var drainGain by remember { mutableStateOf(initialReflection?.energyDrainGain ?: "") }
    var tags by remember { mutableStateOf(initialReflection?.tags ?: "") }

    // Section toggles for clean UX
    var showGuidedPrompts by remember { mutableStateOf(true) }
    var showWinsSection by remember { mutableStateOf(true) }
    var showLessonsSection by remember { mutableStateOf(false) }

    // Truthful saving state
    var isSaving by remember { mutableStateOf(false) }
    var saveStatusText by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = {
            if (!isSaving) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .testTag("journal_editor_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, Color(0xFFF43F5E).copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isEditing) "Edit Reflection Journal" else "New Daily Reflection",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Private on-device reflection journal",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    IconButton(onClick = onDismiss, enabled = !isSaving) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Date & Mood Selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = date,
                            onValueChange = { date = it },
                            label = { Text("Entry Date") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            singleLine = true
                        )

                        // Energy Score Pill Selector
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = DarkSurfaceElevated,
                            border = BorderStroke(1.dp, DarkBorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Vitality Level: $energyScore/5", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    (1..5).forEach { score ->
                                        val isSel = energyScore == score
                                        Text(
                                            text = "$score",
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { energyScore = score }
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) GoldPrimary else TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Mood Selector Strip
                    Text("Select Today's Mood State:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MoodPresets.ALL.forEach { mood ->
                            val isSel = selectedMood.emoji == mood.emoji
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedMood = mood
                                        energyScore = mood.defaultEnergy
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) mood.tintColor.copy(alpha = 0.2f) else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSel) mood.tintColor else DarkBorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(mood.emoji, fontSize = 20.sp)
                                    Text(
                                        text = mood.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSel) mood.tintColor else TextSecondary,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    // Optional Mood Note
                    OutlinedTextField(
                        value = moodNote,
                        onValueChange = { moodNote = it },
                        label = { Text("Mood Note (optional context)") },
                        placeholder = { Text("e.g. Felt grounded after meditation, slight mid-afternoon dip...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )

                    // Freeform Daily Journal Text
                    OutlinedTextField(
                        value = freeformJournal,
                        onValueChange = { freeformJournal = it },
                        label = { Text("Daily Journal & Freeform Thoughts") },
                        placeholder = { Text("Write about your day, breakthroughs, emotions, or stream of consciousness...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp)
                            .testTag("journal_freeform_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF43F5E),
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        minLines = 3,
                        maxLines = 8
                    )

                    // Guided Prompts Accordion
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showGuidedPrompts = !showGuidedPrompts },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                    Text(
                                        "Guided Reflection Prompts (Optional)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Icon(
                                    if (showGuidedPrompts) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = TextMuted
                                )
                            }

                            AnimatedVisibility(visible = showGuidedPrompts) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Answer what resonates today; feel free to skip any.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )

                                    // Prompt 1: What went well?
                                    OutlinedTextField(
                                        value = whatWentWell,
                                        onValueChange = { whatWentWell = it },
                                        label = { Text("What went well today?") },
                                        placeholder = { Text("Celebrate wins, focused moments, or meaningful connection...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF10B981),
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        minLines = 2
                                    )

                                    // Prompt 2: What did I learn?
                                    OutlinedTextField(
                                        value = whatLearned,
                                        onValueChange = { whatLearned = it },
                                        label = { Text("What did I learn today?") },
                                        placeholder = { Text("A key realization, workflow tweak, or emotional insight...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF38BDF8),
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        minLines = 2
                                    )

                                    // Prompt 3: What am I grateful for?
                                    OutlinedTextField(
                                        value = gratitude,
                                        onValueChange = { gratitude = it },
                                        label = { Text("What am I grateful for?") },
                                        placeholder = { Text("Grateful for health, morning coffee, family, progress...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFFF43F5E),
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        minLines = 2
                                    )

                                    // Prompt 4: What would I like to improve tomorrow?
                                    OutlinedTextField(
                                        value = improveTomorrow,
                                        onValueChange = { improveTomorrow = it },
                                        label = { Text("What would I like to improve tomorrow?") },
                                        placeholder = { Text("Gentle micro-adjustment: earlier shutdown, more water...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GoldPrimary,
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        minLines = 2
                                    )
                                }
                            }
                        }
                    }

                    // Celebrated Wins Section
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showWinsSection = !showWinsSection },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                    Text(
                                        "Personal Wins & Milestones",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Icon(
                                    if (showWinsSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = TextMuted
                                )
                            }

                            AnimatedVisibility(visible = showWinsSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = wins,
                                        onValueChange = { wins = it },
                                        label = { Text("Wins & Achievements") },
                                        placeholder = { Text("e.g. Finished sprint goal, 5k run, zero social media scroll...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GoldPrimary,
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Lessons & Energy Rhythms Section
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showLessonsSection = !showLessonsSection },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                                    Text(
                                        "Operating Lessons & Energy Audit (Optional)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Icon(
                                    if (showLessonsSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = TextMuted
                                )
                            }

                            AnimatedVisibility(visible = showLessonsSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = needleMover,
                                        onValueChange = { needleMover = it },
                                        label = { Text("What moved the needle most?") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GoldPrimary,
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )

                                    OutlinedTextField(
                                        value = drainGain,
                                        onValueChange = { drainGain = it },
                                        label = { Text("Energy gains vs drains") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GoldPrimary,
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )

                                    OutlinedTextField(
                                        value = keyLesson,
                                        onValueChange = { keyLesson = it },
                                        label = { Text("One core operating lesson") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GoldPrimary,
                                            unfocusedBorderColor = DarkBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Tags
                    OutlinedTextField(
                        value = tags,
                        onValueChange = { tags = it },
                        label = { Text("Tags (comma-separated)") },
                        placeholder = { Text("e.g. Focus, Health, Strategy, Family") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )

                    // Truthful Saving Status Feedback
                    if (saveStatusText.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = GoldPrimary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                            }
                            Text(text = saveStatusText, style = MaterialTheme.typography.bodySmall, color = if (isSaving) GoldLight else Color(0xFF10B981))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEditing && onDelete != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_journal_entry_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Entry", tint = Color(0xFFF43F5E))
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(onClick = onDismiss, enabled = !isSaving) {
                            Text("Cancel", color = TextMuted)
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    isSaving = true
                                    saveStatusText = "Saving to Private Life OS Store..."
                                    delay(200) // Brief feedback for UI responsiveness
                                    onSave(
                                        initialReflection?.id ?: 0L,
                                        date.ifBlank { ReflectionPatternEngine.formatDateToday() },
                                        energyScore,
                                        selectedMood.emoji,
                                        selectedMood.label,
                                        moodNote,
                                        freeformJournal,
                                        whatWentWell,
                                        whatLearned,
                                        gratitude,
                                        improveTomorrow,
                                        wins,
                                        tags,
                                        keyLesson,
                                        needleMover,
                                        drainGain
                                    )
                                    saveStatusText = "Saved successfully"
                                    delay(100)
                                    onDismiss()
                                }
                            },
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF43F5E),
                                contentColor = DarkSurface
                            ),
                            modifier = Modifier.testTag("save_journal_entry_button")
                        ) {
                            Text(if (isEditing) "Update Reflection" else "Save Reflection", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && isEditing && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DarkSurface,
            title = { Text("Delete Reflection?", color = TextPrimary) },
            text = { Text("Are you sure you want to permanently delete this journal reflection from your device?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(initialReflection!!.id)
                        showDeleteConfirm = false
                        onDismiss()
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

/**
 * Fast 10-second Mood Check-in Dialog.
 */
@Composable
fun QuickMoodCheckInDialog(
    initialMood: MoodOption = MoodPresets.ALL[1],
    onDismiss: () -> Unit,
    onSave: (emoji: String, label: String, energyScore: Int, note: String) -> Unit
) {
    var selectedMood by remember { mutableStateOf(initialMood) }
    var energyScore by remember { mutableIntStateOf(initialMood.defaultEnergy) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "🧘", fontSize = 22.sp)
                Text("Quick Mood Check-in", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("How are you feeling right now?", style = MaterialTheme.typography.bodySmall, color = TextMuted)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MoodPresets.ALL.forEach { mood ->
                        val isSel = selectedMood.emoji == mood.emoji
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedMood = mood
                                    energyScore = mood.defaultEnergy
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) mood.tintColor.copy(alpha = 0.2f) else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSel) mood.tintColor else DarkBorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(mood.emoji, fontSize = 20.sp)
                                Text(
                                    text = mood.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) mood.tintColor else TextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Energy Score Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vitality score:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { score ->
                            val isSel = energyScore == score
                            Surface(
                                shape = CircleShape,
                                color = if (isSel) GoldPrimary else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSel) GoldPrimary else DarkBorderSubtle),
                                modifier = Modifier.clickable { energyScore = score }
                            ) {
                                Text(
                                    text = "$score",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) DarkSurface else TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Quick note (optional)") },
                    placeholder = { Text("e.g. Taking a walk in the sun...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedMood.emoji, selectedMood.label, energyScore, note)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
            ) {
                Text("Log Mood", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}
