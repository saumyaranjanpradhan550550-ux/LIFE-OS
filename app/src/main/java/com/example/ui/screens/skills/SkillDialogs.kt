package com.example.ui.screens.skills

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SkillProjectItem
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseUrgent
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateLearningPlanDialog(
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        category: String,
        currentLevel: String,
        targetLevel: String,
        objective: String,
        availableTimePerDay: String,
        preferredDays: String,
        durationOrTargetDate: String,
        learningPreferences: String
    ) -> Unit
) {
    var skillName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("AI") }
    var currentLevel by remember { mutableStateOf("Beginner") }
    var targetLevel by remember { mutableStateOf("Advanced") }
    var objective by remember { mutableStateOf("") }
    var availableTime by remember { mutableStateOf("45m") }
    var selectedDays by remember { mutableStateOf(setOf("Mon", "Wed", "Fri")) }
    var duration by remember { mutableStateOf("8 Weeks") }
    var learningPreference by remember { mutableStateOf("Project-based") }

    val levels = listOf("Beginner", "Intermediate", "Advanced")
    val targetLevels = listOf("Intermediate", "Advanced", "Mastery")
    val timeOptions = listOf("30m", "45m", "60m", "90m")
    val daysList = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val durationOptions = listOf("4 Weeks", "8 Weeks", "12 Weeks", "Ongoing")
    val prefOptions = listOf("Project-based", "Video courses", "Documentation", "Deliberate drills")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        modifier = Modifier.testTag("create_learning_plan_dialog"),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(GoldContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Create Learning Plan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("AI-assisted deliberate mastery roadmap", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Skill Name
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill Name *") },
                    placeholder = { Text("e.g. Agentic AI & Prompt Systems") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("skill_name_input")
                )

                // Quick Suggestions Chips
                Column {
                    Text("Popular Skill Paths", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SkillDiscoveryHelper.suggestedSkills.take(8).forEach { suggestion ->
                            val isSelected = skillName == suggestion.name
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        skillName = suggestion.name
                                        category = suggestion.category
                                        if (objective.isBlank()) {
                                            objective = suggestion.defaultObjective
                                        }
                                    },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = suggestion.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) GoldLight else TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Category Selection
                Column {
                    Text("Category", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SkillDiscoveryHelper.categories.filter { it != "All" }.forEach { cat ->
                            val isSelected = cat == category
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { category = cat },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) GoldLight else TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Current & Target Skill Levels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Current Level", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        levels.forEach { lvl ->
                            val isSelected = lvl == currentLevel
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { currentLevel = lvl },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = lvl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) GoldLight else TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Target Level", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        targetLevels.forEach { lvl ->
                            val isSelected = lvl == targetLevel
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { targetLevel = lvl },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = lvl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) GoldLight else TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Learning Objective
                OutlinedTextField(
                    value = objective,
                    onValueChange = { objective = it },
                    label = { Text("Learning Objective *") },
                    placeholder = { Text("e.g. Build an end-to-end multi-agent system from scratch") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = GoldLight,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("objective_input")
                )

                // Available Time per Day
                Column {
                    Text("Daily Practice Time", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        timeOptions.forEach { t ->
                            val isSelected = t == availableTime
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { availableTime = t },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = t,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) GoldLight else TextMuted,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // Preferred Days Selection
                Column {
                    Text("Preferred Learning Days", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        daysList.forEach { day ->
                            val isSelected = selectedDays.contains(day)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        selectedDays = if (isSelected) {
                                            if (selectedDays.size > 1) selectedDays - day else selectedDays
                                        } else {
                                            selectedDays + day
                                        }
                                    },
                                color = if (isSelected) GoldPrimary else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldLight else DarkBorderSubtle),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) DarkSurface else TextMuted,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // Duration / Horizon
                Column {
                    Text("Target Horizon", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        durationOptions.forEach { d ->
                            val isSelected = d == duration
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { duration = d },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = d,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) GoldLight else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // Learning Preferences
                Column {
                    Text("Learning Style & Preference", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        prefOptions.forEach { p ->
                            val isSelected = p == learningPreference
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { learningPreference = p },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = p,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) GoldLight else TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (skillName.isNotBlank()) {
                        val daysStr = selectedDays.joinToString(", ")
                        val finalObj = if (objective.isNotBlank()) objective.trim() else "Achieve practical mastery in $skillName."
                        onSave(
                            skillName.trim(),
                            category,
                            currentLevel,
                            targetLevel,
                            finalObj,
                            availableTime,
                            daysStr,
                            duration,
                            learningPreference
                        )
                    }
                },
                enabled = skillName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                modifier = Modifier.testTag("generate_roadmap_btn")
            ) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate AI Roadmap", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

// Backwards-compatible adapter for quick add skill in LifeOsApp
@Composable
fun CreateSkillDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, level: String, targetXp: Int, weeklyMins: Int, schedule: String) -> Unit
) {
    CreateLearningPlanDialog(
        onDismiss = onDismiss,
        onSave = { name, cat, lvl, targetLvl, obj, time, days, dur, pref ->
            val minutes = time.filter { it.isDigit() }.toIntOrNull() ?: 45
            val daysCount = days.split(",").count { it.isNotBlank() }.coerceAtLeast(1)
            onConfirm(name, cat, lvl, 5000, daysCount * minutes, "$days • $time")
        }
    )
}

@Composable
fun AddProjectDialog(
    initialProject: SkillProjectItem? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, status: String, progress: Int, nextStep: String) -> Unit
) {
    var title by remember { mutableStateOf(initialProject?.title ?: "") }
    var description by remember { mutableStateOf(initialProject?.description ?: "") }
    var status by remember { mutableStateOf(initialProject?.status ?: "In Progress") }
    var progressStr by remember { mutableStateOf(initialProject?.progress?.toString() ?: "25") }
    var nextStep by remember { mutableStateOf(initialProject?.nextStep ?: "") }

    val statusOptions = listOf("Planned", "In Progress", "Completed")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        modifier = Modifier.testTag("project_dialog"),
        title = {
            Text(if (initialProject == null) "Add Practical Project" else "Edit Project", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project Title *") },
                    placeholder = { Text("e.g. Autonomous Research Pipeline") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("project_title_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Project Description") },
                    placeholder = { Text("What is being built and why") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text("Project Status", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statusOptions.forEach { s ->
                            val isSelected = s == status
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { status = s },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = s,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) GoldLight else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = progressStr,
                    onValueChange = { progressStr = it },
                    label = { Text("Progress Percentage (0–100)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nextStep,
                    onValueChange = { nextStep = it },
                    label = { Text("Immediate Next Step") },
                    placeholder = { Text("Next actionable milestone") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val prog = (progressStr.toIntOrNull() ?: 0).coerceIn(0, 100)
                        onSave(title.trim(), description.trim(), status, prog, nextStep.trim())
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                modifier = Modifier.testTag("save_project_btn")
            ) {
                Text(if (initialProject == null) "Add Project" else "Save Project", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

@Composable
fun AddPracticeTaskDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, durationMinutes: Int, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("30") }
    var notes by remember { mutableStateOf("") }

    val quickMins = listOf("15", "30", "45", "60")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Add Practice Task", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title *") },
                    placeholder = { Text("e.g. Reverse engineer AST parser") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("practice_title_input")
                )

                Column {
                    Text("Duration (Minutes)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        quickMins.forEach { m ->
                            val isSelected = m == duration
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { duration = m },
                                color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${m}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) GoldLight else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Drill Focus / Strategy Notes") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val mins = duration.toIntOrNull() ?: 30
                        onSave(title.trim(), mins, notes.trim())
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                modifier = Modifier.testTag("save_practice_btn")
            ) {
                Text("Add Task", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

@Composable
fun AddWeeklyActivityDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, dayOfWeek: String, durationMinutes: Int, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dayOfWeek by remember { mutableStateOf("Mon") }
    var durationStr by remember { mutableStateOf("45") }
    var notes by remember { mutableStateOf("") }

    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Schedule Learning Activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity Title *") },
                    placeholder = { Text("e.g. In-depth system architecture drill") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text("Day of Week", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        days.forEach { day ->
                            val isSelected = day == dayOfWeek
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { dayOfWeek = day },
                                color = if (isSelected) GoldPrimary else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) GoldLight else DarkBorderSubtle),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) DarkSurface else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = durationStr,
                    onValueChange = { durationStr = it },
                    label = { Text("Duration (Minutes)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Optional Notes") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val mins = durationStr.toIntOrNull() ?: 45
                        onSave(title.trim(), dayOfWeek, mins, notes.trim())
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
            ) {
                Text("Schedule Activity", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

@Composable
fun LogPracticeMinutesDialog(
    skillName: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var minutes by remember { mutableStateOf("45") }
    val options = listOf("20", "30", "45", "60", "90")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text("Log Practice: $skillName", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Record intentional deliberate practice completed. Deliberate effort awards 10 XP per minute.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    options.forEach { opt ->
                        val isSelected = opt == minutes
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { minutes = opt },
                            color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${opt}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) GoldLight else TextMuted,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it },
                    label = { Text("Custom Minutes") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = minutes.toIntOrNull() ?: 45
                    onConfirm(m)
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                modifier = Modifier.testTag("confirm_log_practice_btn")
            ) {
                Text("Log (+${(minutes.toIntOrNull() ?: 45) * 10} XP)", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}
