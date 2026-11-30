package com.example.ui.screens.skills

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.SkillEntity
import com.example.data.model.PracticeTaskItem
import com.example.data.model.RoadmapStage
import com.example.data.model.SkillActivityItem
import com.example.data.model.SkillProjectItem
import com.example.ui.components.LifeOsCard
import com.example.ui.components.LifeOsProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.screens.time.ConfirmDeleteDialog
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldWarm
import com.example.ui.theme.RoseUrgent
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillDetailView(
    skill: SkillEntity,
    onBack: () -> Unit,
    onToggleRoadmapStage: (stageNumber: Int) -> Unit,
    onTogglePracticeTask: (taskId: Int) -> Unit,
    onAddPracticeTask: (title: String, duration: Int, notes: String) -> Unit,
    onDeletePracticeTask: (taskId: Int) -> Unit,
    onAddProject: (title: String, description: String, nextStep: String) -> Unit,
    onUpdateProject: (SkillProjectItem) -> Unit,
    onDeleteProject: (projectId: Int) -> Unit,
    onToggleWeeklyActivity: (activityId: Int) -> Unit,
    onAddWeeklyActivity: (title: String, dayOfWeek: String, duration: Int, notes: String) -> Unit,
    onDeleteWeeklyActivity: (activityId: Int) -> Unit,
    onAddActivityToPlanner: (title: String, dayOfWeek: String, duration: Int) -> Unit,
    onUpdateNotes: (notes: String) -> Unit,
    onLogPractice: (minutes: Int) -> Unit,
    onDeleteSkill: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableStateOf("Roadmap") }
    var notesText by remember { mutableStateOf(skill.notes) }
    var notesSavedFeedback by remember { mutableStateOf(false) }

    var showAddProjectDialog by remember { mutableStateOf(false) }
    var projectToEdit by remember { mutableStateOf<SkillProjectItem?>(null) }

    var showAddPracticeDialog by remember { mutableStateOf(false) }
    var showAddActivityDialog by remember { mutableStateOf(false) }
    var showLogPracticeDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val stages = remember(skill.roadmapJson) { RoadmapStage.parseList(skill.roadmapJson) }
    val practiceTasks = remember(skill.practiceTasksJson) { PracticeTaskItem.parseList(skill.practiceTasksJson) }
    val projects = remember(skill.projectsJson) { SkillProjectItem.parseList(skill.projectsJson) }
    val weeklyActivities = remember(skill.weeklyActivitiesJson) { SkillActivityItem.parseList(skill.weeklyActivitiesJson) }

    val completedStages = stages.count { it.isCompleted }
    val totalStages = stages.size
    val roadmapProgress = if (totalStages > 0) (completedStages * 100) / totalStages else 0
    val xpProgress = if (skill.targetXp > 0) ((skill.currentXp.toFloat() / skill.targetXp) * 100).toInt().coerceIn(0, 100) else 0

    Scaffold(
        modifier = modifier.fillMaxSize().background(DarkBackground),
        containerColor = Color.Transparent
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("skill_detail_view"),
            contentPadding = PaddingValues(bottom = 60.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Navigation Top Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(36.dp).testTag("skill_detail_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = skill.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(
                                    text = skill.category,
                                    textColor = SapphireAccent,
                                    backgroundColor = DarkSurfaceElevated,
                                    borderColor = DarkBorderSubtle
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusBadge(
                                    text = "${skill.level} → ${skill.targetLevel}",
                                    textColor = GoldLight,
                                    backgroundColor = GoldContainer
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showLogPracticeDialog = true },
                            modifier = Modifier.size(36.dp).testTag("log_practice_quick_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Log Practice",
                                tint = GoldPrimary
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirmDialog = true },
                            modifier = Modifier.size(36.dp).testTag("delete_skill_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Skill",
                                tint = TextMuted
                            )
                        }
                    }
                }
            }

            // 2. Mastery & Vitality Overview Card
            item {
                LifeOsCard(
                    backgroundColor = DarkSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Experience",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = "${skill.currentXp} / ${skill.targetXp} XP",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Streak badge
                            Surface(
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = RoseUrgent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${skill.streakDays}d Streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }

                            // Weekly minutes badge
                            Surface(
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, DarkBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = SapphireAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${skill.completedMinutes}/${skill.weeklyGoalMinutes}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LifeOsProgressBar(
                        progressPercent = xpProgress,
                        barColor = GoldPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Roadmap: $completedStages of $totalStages Stages Complete ($roadmapProgress%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (roadmapProgress == 100) EmeraldSuccess else TextSecondary
                        )
                        Text(
                            text = "${100 - xpProgress}% to next level",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // 3. Learning Objective & Horizon Banner
            item {
                LifeOsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(GoldContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrackChanges,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Strategic Objective",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (skill.objective.isNotBlank()) skill.objective else "Master deliberate fundamentals and build real projects.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, DarkBorderSubtle)
                        ) {
                            Text(
                                text = "Cadence: ${skill.learningSchedule}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, DarkBorderSubtle)
                        ) {
                            Text(
                                text = "Horizon: ${skill.durationOrTargetDate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, DarkBorderSubtle)
                        ) {
                            Text(
                                text = "Style: ${skill.learningPreferences}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 4. Section Navigation Tabs
            item {
                val tabs = listOf("Roadmap", "Weekly Plan", "Projects", "Drills", "Notes")
                val scrollState = rememberScrollState()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { tab ->
                        val isSelected = tab == selectedTab
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTab = tab }
                                .testTag("skill_tab_$tab"),
                            color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GoldLight else TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 5. Dynamic Content based on selected Tab
            when (selectedTab) {
                "Roadmap" -> {
                    item {
                        SectionHeader(
                            title = "AI Learning Roadmap",
                            subtitle = "Structured stages, weekly objectives & milestone checkpoints",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    items(stages, key = { it.stageNumber }) { stage ->
                        LifeOsCard(
                            backgroundColor = if (stage.isCompleted) DarkSurfaceVariant.copy(alpha = 0.5f) else DarkSurface,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(
                                                if (stage.isCompleted) EmeraldSuccess.copy(alpha = 0.2f) else GoldContainer,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${stage.stageNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (stage.isCompleted) EmeraldSuccess else GoldLight
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stage.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (stage.isCompleted) TextMuted else TextPrimary,
                                        textDecoration = if (stage.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                }

                                StatusBadge(
                                    text = stage.weekRange,
                                    textColor = SapphireAccent,
                                    backgroundColor = DarkSurfaceElevated,
                                    borderColor = DarkBorderSubtle
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = stage.objective,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            if (stage.topics.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Topics & Focus Areas:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                stage.topics.forEach { topic ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .background(GoldPrimary, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }

                            if (stage.projectSuggestion.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = DarkSurfaceElevated,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, DarkBorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Stage Capstone: ${stage.projectSuggestion}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldLight,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { onToggleRoadmapStage(stage.stageNumber) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (stage.isCompleted) DarkSurfaceElevated else GoldPrimary,
                                        contentColor = if (stage.isCompleted) EmeraldSuccess else DarkSurface
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (stage.isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (stage.isCompleted) "Completed (+250 XP)" else "Mark Stage Complete",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                "Weekly Plan" -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Weekly Learning Cadence",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Seamlessly sync learning activities with your Time & Routine planner",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Button(
                                onClick = { showAddActivityDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Add", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (weeklyActivities.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DarkBorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("No weekly activities scheduled yet.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { showAddActivityDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                                    ) {
                                        Text("Schedule Activity")
                                    }
                                }
                            }
                        }
                    } else {
                        items(weeklyActivities, key = { it.id }) { activity ->
                            LifeOsCard(
                                backgroundColor = if (activity.isCompleted) DarkSurfaceVariant.copy(alpha = 0.5f) else DarkSurface,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = activity.isCompleted,
                                        onCheckedChange = { onToggleWeeklyActivity(activity.id) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = EmeraldSuccess,
                                            uncheckedColor = DarkBorder,
                                            checkmarkColor = DarkSurface
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activity.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (activity.isCompleted) TextMuted else TextPrimary,
                                            textDecoration = if (activity.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            StatusBadge(
                                                text = activity.dayOfWeek,
                                                textColor = GoldLight,
                                                backgroundColor = GoldContainer
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${activity.durationMinutes}m block",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        if (activity.notes.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = activity.notes,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Action to add directly to Time & Routine planner!
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                onAddActivityToPlanner(activity.title, activity.dayOfWeek, activity.durationMinutes)
                                            }
                                            .testTag("add_to_planner_${activity.id}"),
                                        color = DarkSurfaceElevated,
                                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = "Add to Planner",
                                                tint = GoldLight,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "+ Planner",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldLight,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteWeeklyActivity(activity.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "Projects" -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Practical Capstone Projects",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Anchor conceptual knowledge into real-world working software",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Button(
                                onClick = { showAddProjectDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("New Project", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (projects.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DarkBorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("No active projects. Turn learning into code by creating a capstone.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { showAddProjectDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                                    ) {
                                        Text("Create Project")
                                    }
                                }
                            }
                        }
                    } else {
                        items(projects, key = { it.id }) { project ->
                            val statusColor = when (project.status) {
                                "Completed" -> EmeraldSuccess
                                "Planned" -> SapphireAccent
                                else -> GoldPrimary
                            }
                            LifeOsCard(
                                backgroundColor = DarkSurface,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusBadge(
                                        text = project.status.uppercase(),
                                        textColor = statusColor,
                                        backgroundColor = DarkSurfaceElevated,
                                        borderColor = statusColor.copy(alpha = 0.4f)
                                    )
                                }

                                if (project.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = project.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Project Completion", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text("${project.progress}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = statusColor)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LifeOsProgressBar(progressPercent = project.progress, barColor = statusColor)

                                if (project.nextStep.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        color = DarkSurfaceElevated,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, DarkBorderSubtle),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Next step: ", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                            Text(project.nextStep, style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = { projectToEdit = project },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextMuted, modifier = Modifier.size(15.dp))
                                    }
                                    IconButton(
                                        onClick = { onDeleteProject(project.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                "Drills" -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Deliberate Practice Drills",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Targeted repetitions targeting weak points (+10 XP per minute)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Button(
                                onClick = { showAddPracticeDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("New Drill", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (practiceTasks.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DarkBorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("No practice drills recorded yet.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { showAddPracticeDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                                    ) {
                                        Text("Add Practice Task")
                                    }
                                }
                            }
                        }
                    } else {
                        items(practiceTasks, key = { it.id }) { task ->
                            LifeOsCard(
                                backgroundColor = if (task.completed) DarkSurfaceVariant.copy(alpha = 0.5f) else DarkSurface,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.completed,
                                        onCheckedChange = { onTogglePracticeTask(task.id) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = EmeraldSuccess,
                                            uncheckedColor = DarkBorder,
                                            checkmarkColor = DarkSurface
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (task.completed) TextMuted else TextPrimary,
                                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            StatusBadge(
                                                text = "${task.durationMinutes}m deliberate drill",
                                                textColor = GoldLight,
                                                backgroundColor = GoldContainer
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "+${task.durationMinutes * 10} XP",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (task.notes.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = task.notes,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeletePracticeTask(task.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                "Notes" -> {
                    item {
                        LifeOsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Learning Notes & Synthesis",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Button(
                                    onClick = {
                                        onUpdateNotes(notesText)
                                        notesSavedFeedback = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save Notes", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (notesSavedFeedback) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "✓ Learning notes saved successfully.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = notesText,
                                onValueChange = {
                                    notesText = it
                                    notesSavedFeedback = false
                                },
                                label = { Text("Core Principles, Insights & Code Snippets") },
                                placeholder = { Text("Write mental models, distillation summaries, and breakthroughs...") },
                                minLines = 6,
                                maxLines = 15,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedLabelColor = GoldLight,
                                    unfocusedLabelColor = TextMuted
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("skill_notes_input")
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddProjectDialog) {
        AddProjectDialog(
            initialProject = null,
            onDismiss = { showAddProjectDialog = false },
            onSave = { title, desc, status, progress, nextStep ->
                onAddProject(title, desc, nextStep)
                showAddProjectDialog = false
            }
        )
    }

    projectToEdit?.let { project ->
        AddProjectDialog(
            initialProject = project,
            onDismiss = { projectToEdit = null },
            onSave = { title, desc, status, progress, nextStep ->
                onUpdateProject(project.copy(title = title, description = desc, status = status, progress = progress, nextStep = nextStep))
                projectToEdit = null
            }
        )
    }

    if (showAddPracticeDialog) {
        AddPracticeTaskDialog(
            onDismiss = { showAddPracticeDialog = false },
            onSave = { title, duration, notes ->
                onAddPracticeTask(title, duration, notes)
                showAddPracticeDialog = false
            }
        )
    }

    if (showAddActivityDialog) {
        AddWeeklyActivityDialog(
            onDismiss = { showAddActivityDialog = false },
            onSave = { title, dayOfWeek, duration, notes ->
                onAddWeeklyActivity(title, dayOfWeek, duration, notes)
                showAddActivityDialog = false
            }
        )
    }

    if (showLogPracticeDialog) {
        LogPracticeMinutesDialog(
            skillName = skill.name,
            onDismiss = { showLogPracticeDialog = false },
            onConfirm = { mins ->
                onLogPractice(mins)
                showLogPracticeDialog = false
            }
        )
    }

    if (showDeleteConfirmDialog) {
        ConfirmDeleteDialog(
            itemType = "Learning Plan",
            itemTitle = skill.name,
            onDismiss = { showDeleteConfirmDialog = false },
            onConfirm = {
                onDeleteSkill()
                showDeleteConfirmDialog = false
            }
        )
    }
}
