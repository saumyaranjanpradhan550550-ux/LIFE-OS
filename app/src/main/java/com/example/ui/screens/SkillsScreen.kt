package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.SkillEntity
import com.example.data.model.PracticeTaskItem
import com.example.data.model.RoadmapStage
import com.example.data.model.SkillActivityItem
import com.example.data.model.SkillProjectItem
import com.example.ui.LifeOsViewModel
import com.example.ui.components.LifeOsCard
import com.example.ui.components.LifeOsProgressBar
import com.example.ui.components.StatusBadge
import com.example.ui.screens.skills.CreateLearningPlanDialog
import com.example.ui.screens.skills.LogPracticeMinutesDialog
import com.example.ui.screens.skills.SkillDetailView
import com.example.ui.screens.skills.SkillDiscoveryHelper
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

@Composable
fun SkillsScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val skills by viewModel.skills.collectAsStateWithLifecycle()
    val selectedSkillIdForDetail by viewModel.selectedSkillIdForDetail.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.skillCategoryFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.skillSearchQuery.collectAsStateWithLifecycle()

    var showCreatePlanDialog by remember { mutableStateOf(false) }
    var skillForQuickPractice by remember { mutableStateOf<SkillEntity?>(null) }

    // If a skill is selected for detail, show its dedicated view
    val selectedSkill = skills.firstOrNull { it.id == selectedSkillIdForDetail }
    if (selectedSkill != null) {
        SkillDetailView(
            skill = selectedSkill,
            onBack = { viewModel.selectSkillForDetail(null) },
            onToggleRoadmapStage = { stageNum -> viewModel.toggleRoadmapStage(selectedSkill, stageNum) },
            onTogglePracticeTask = { taskId -> viewModel.togglePracticeTask(selectedSkill, taskId) },
            onAddPracticeTask = { title, duration, notes -> viewModel.addPracticeTask(selectedSkill, title, duration, notes) },
            onDeletePracticeTask = { taskId -> viewModel.deletePracticeTask(selectedSkill, taskId) },
            onAddProject = { title, desc, nextStep -> viewModel.addSkillProject(selectedSkill, title, desc, nextStep) },
            onUpdateProject = { updatedProject -> viewModel.updateSkillProject(selectedSkill, updatedProject) },
            onDeleteProject = { projectId -> viewModel.deleteSkillProject(selectedSkill, projectId) },
            onToggleWeeklyActivity = { actId -> viewModel.toggleSkillActivity(selectedSkill, actId) },
            onAddWeeklyActivity = { title, day, duration, notes -> viewModel.addSkillActivity(selectedSkill, title, day, duration, notes) },
            onDeleteWeeklyActivity = { actId -> viewModel.deleteSkillActivity(selectedSkill, actId) },
            onAddActivityToPlanner = { title, day, duration -> viewModel.addSkillActivityToPlanner(selectedSkill, title, day, duration) },
            onUpdateNotes = { notes -> viewModel.updateSkillNotes(selectedSkill, notes) },
            onLogPractice = { minutes -> viewModel.logSkillPractice(selectedSkill, minutes) },
            onDeleteSkill = { viewModel.deleteSkill(selectedSkill.id) },
            modifier = modifier
        )
        return
    }

    // Filter skills by category and search query
    val filteredSkills = remember(skills, categoryFilter, searchQuery) {
        skills.filter { skill ->
            val matchesCategory = categoryFilter == "All" || skill.category.equals(categoryFilter, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                skill.name.contains(searchQuery, ignoreCase = true) ||
                skill.category.contains(searchQuery, ignoreCase = true) ||
                skill.objective.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    // Summary calculations from real user data
    val totalSkillsCount = skills.size
    val totalXp = skills.sumOf { it.currentXp }
    val maxStreak = skills.maxOfOrNull { it.streakDays } ?: 0
    val totalWeeklyMinutes = skills.sumOf { it.completedMinutes }

    Scaffold(
        modifier = modifier.fillMaxSize().background(DarkBackground),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreatePlanDialog = true },
                containerColor = GoldPrimary,
                contentColor = DarkSurface,
                modifier = Modifier.testTag("add_skill_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Learning Plan")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("skills_screen"),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Page Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Skill Builder",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Turn curiosity into skills, and skills into real projects.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = { showCreatePlanDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("create_learning_plan_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create Plan", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2. Active Learning Overview Cards
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Total Skills
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Active Skills", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("$totalSkillsCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }

                    // Best Streak
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = RoseUrgent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Best Streak", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${maxStreak}d", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = RoseUrgent)
                        }
                    }

                    // Weekly Minutes
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = SapphireAccent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Weekly", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${totalWeeklyMinutes}m", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SapphireAccent)
                        }
                    }

                    // Total XP
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = GoldLight, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Total XP", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("$totalXp", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = GoldLight)
                        }
                    }
                }
            }

            // 3. Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSkillSearchQuery(it) },
                    placeholder = { Text("Search skills, topics or roadmaps...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setSkillSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = DarkSurfaceElevated,
                        unfocusedContainerColor = DarkSurfaceElevated
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("skill_search_input")
                )
            }

            // 4. Suggested Skill Categories Filter Chips
            item {
                val scrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SkillDiscoveryHelper.categories.forEach { cat ->
                        val isSelected = cat == categoryFilter
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.setSkillCategoryFilter(cat) }
                                .testTag("category_filter_$cat"),
                            color = if (isSelected) GoldContainer else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorderSubtle),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GoldLight else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 5. Empty State or Skill Cards List
            if (filteredSkills.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .testTag("skills_empty_state"),
                        color = DarkSurfaceVariant,
                        border = BorderStroke(1.dp, DarkBorderSubtle),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(GoldContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Every expert starts with a skill they choose to learn.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Select from popular suggested skill paths above or design your own deliberate learning plan with custom milestones.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { showCreatePlanDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("start_learning_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Learning", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredSkills, key = { it.id }) { skill ->
                    val stages = RoadmapStage.parseList(skill.roadmapJson)
                    val practiceList = PracticeTaskItem.parseList(skill.practiceTasksJson)
                    val projectList = SkillProjectItem.parseList(skill.projectsJson)
                    val activitiesList = SkillActivityItem.parseList(skill.weeklyActivitiesJson)

                    val nextActivity = activitiesList.firstOrNull { !it.isCompleted }
                    val nextPractice = practiceList.firstOrNull { !it.completed }
                    val nextRecommended = nextActivity?.title ?: nextPractice?.title ?: "Continue Deliberate Practice Drill"

                    val xpProgress = if (skill.targetXp > 0) ((skill.currentXp.toFloat() / skill.targetXp) * 100).toInt().coerceIn(0, 100) else 0

                    LifeOsCard(
                        backgroundColor = DarkSurface,
                        onClick = { viewModel.selectSkillForDetail(skill.id) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("skill_card_${skill.id}")
                    ) {
                        // Title and Badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = skill.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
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

                            // Streak pill
                            Surface(
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = RoseUrgent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "${skill.streakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        // Objective snippet if present
                        if (skill.objective.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = skill.objective,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // XP Progress
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${skill.currentXp} / ${skill.targetXp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )
                            Text(
                                text = "$xpProgress%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LifeOsProgressBar(progressPercent = xpProgress, barColor = GoldPrimary)

                        Spacer(modifier = Modifier.height(10.dp))

                        // Next Recommended Activity Banner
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
                                    imageVector = Icons.Default.TrackChanges,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text("Next Activity:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(nextRecommended, style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontWeight = FontWeight.Medium, maxLines = 1)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Actions: View Details and Log Practice
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${stages.count { it.isCompleted }}/${stages.size} Stages • ${projectList.size} Projects",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { skillForQuickPractice = skill },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = GoldLight),
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("quick_log_${skill.id}")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Log (+XP)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.selectSkillForDetail(skill.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("view_roadmap_${skill.id}")
                                ) {
                                    Text("View Roadmap", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Learning Plan Dialog
    if (showCreatePlanDialog) {
        CreateLearningPlanDialog(
            onDismiss = { showCreatePlanDialog = false },
            onSave = { name, cat, curLvl, tgtLvl, obj, time, days, dur, pref ->
                viewModel.createLearningPlan(
                    name = name,
                    category = cat,
                    currentLevel = curLvl,
                    targetLevel = tgtLvl,
                    objective = obj,
                    availableTimePerDay = time,
                    preferredDays = days,
                    durationOrTargetDate = dur,
                    learningPreferences = pref
                )
                showCreatePlanDialog = false
            }
        )
    }

    // Quick Practice Logger Modal
    skillForQuickPractice?.let { skill ->
        LogPracticeMinutesDialog(
            skillName = skill.name,
            onDismiss = { skillForQuickPractice = null },
            onConfirm = { minutes ->
                viewModel.logSkillPractice(skill, minutes)
                skillForQuickPractice = null
            }
        )
    }
}

// Backwards-compatible adapter for quick add skill in LifeOsApp
@Composable
fun CreateSkillDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, level: String, targetXp: Int, weeklyMins: Int, schedule: String) -> Unit
) {
    com.example.ui.screens.skills.CreateSkillDialog(
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}
