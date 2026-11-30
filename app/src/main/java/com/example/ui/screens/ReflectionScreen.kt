package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.ReflectionEntity
import com.example.ui.LifeOsViewModel
import com.example.ui.components.LifeOsCard
import com.example.ui.screens.reflection.AiReflectionInsightsView
import com.example.ui.screens.reflection.EmptyReflectionState
import com.example.ui.screens.reflection.JournalEditorDialog
import com.example.ui.screens.reflection.JournalEntryCard
import com.example.ui.screens.reflection.MoodOption
import com.example.ui.screens.reflection.MoodPresets
import com.example.ui.screens.reflection.MoodVitalityView
import com.example.ui.screens.reflection.PersonalGrowthView
import com.example.ui.screens.reflection.QuickMoodCheckInDialog
import com.example.ui.screens.reflection.QuickMoodCheckInStrip
import com.example.ui.screens.reflection.ReflectionDetailView
import com.example.ui.screens.reflection.ReflectionHeader
import com.example.ui.screens.reflection.ReflectionPatternEngine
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
fun ReflectionScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val reflections by viewModel.reflections.collectAsStateWithLifecycle()
    val selectedDetail by viewModel.selectedReflectionForDetail.collectAsStateWithLifecycle()
    val searchQuery by viewModel.reflectionSearchQuery.collectAsStateWithLifecycle()
    val selectedTag by viewModel.selectedReflectionTag.collectAsStateWithLifecycle()
    val activeTab by viewModel.reflectionActiveTab.collectAsStateWithLifecycle()

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingReflection by remember { mutableStateOf<ReflectionEntity?>(null) }
    var showQuickMoodDialog by remember { mutableStateOf(false) }
    var quickMoodPreset by remember { mutableStateOf(MoodPresets.ALL[1]) }

    // Derived pattern analysis
    val analysis by remember(reflections) {
        derivedStateOf { ReflectionPatternEngine.analyze(reflections) }
    }

    // Filtered Reflections for the Journal feed
    val filteredReflections by remember(reflections, searchQuery, selectedTag) {
        derivedStateOf {
            reflections.filter { r ->
                val matchesSearch = if (searchQuery.isBlank()) true else {
                    r.freeformJournal.contains(searchQuery, ignoreCase = true) ||
                            r.whatWentWell.contains(searchQuery, ignoreCase = true) ||
                            r.whatLearned.contains(searchQuery, ignoreCase = true) ||
                            r.gratitude.contains(searchQuery, ignoreCase = true) ||
                            r.wins.contains(searchQuery, ignoreCase = true) ||
                            r.needleMover.contains(searchQuery, ignoreCase = true) ||
                            r.keyLesson.contains(searchQuery, ignoreCase = true) ||
                            r.tags.contains(searchQuery, ignoreCase = true) ||
                            r.moodLabel.contains(searchQuery, ignoreCase = true) ||
                            r.date.contains(searchQuery, ignoreCase = true)
                }

                val matchesTag = if (selectedTag.isNullOrBlank() || selectedTag == "All") true else {
                    r.tags.contains(selectedTag!!, ignoreCase = true)
                }

                matchesSearch && matchesTag
            }
        }
    }

    // Detail View Screen
    if (selectedDetail != null) {
        ReflectionDetailView(
            reflection = selectedDetail!!,
            onBack = { viewModel.selectReflectionForDetail(null) },
            onEdit = {
                editingReflection = selectedDetail
                showEditorDialog = true
            },
            onDelete = {
                viewModel.deleteReflection(selectedDetail!!.id)
                viewModel.selectReflectionForDetail(null)
            }
        )
        return
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("reflection_screen"),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingReflection = null
                    showEditorDialog = true
                },
                containerColor = Color(0xFFF43F5E),
                contentColor = DarkSurface,
                modifier = Modifier.testTag("add_reflection_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log Daily Reflection")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card with Quick Stats & Action Buttons
            item {
                ReflectionHeader(
                    analysis = analysis,
                    onNewJournalClick = {
                        editingReflection = null
                        showEditorDialog = true
                    },
                    onQuickMoodClick = {
                        quickMoodPreset = analysis.dominantMood
                        showQuickMoodDialog = true
                    }
                )
            }

            // Tabs Row
            item {
                val tabs = listOf(
                    "Daily Journal" to Icons.Default.SelfImprovement,
                    "Mood & Vitality" to Icons.Default.Spa,
                    "Personal Growth" to Icons.Default.EmojiEvents,
                    "AI Insights" to Icons.Default.AutoAwesome
                )

                ScrollableTabRow(
                    selectedTabIndex = activeTab,
                    containerColor = DarkSurfaceVariant,
                    contentColor = TextPrimary,
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                            color = Color(0xFFF43F5E)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("reflection_tab_row")
                ) {
                    tabs.forEachIndexed { index, (title, icon) ->
                        val isSelected = activeTab == index
                        Tab(
                            selected = isSelected,
                            onClick = { viewModel.setReflectionActiveTab(index) },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isSelected) Color(0xFFF43F5E) else TextMuted
                                    )
                                    Text(
                                        text = title,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) TextPrimary else TextMuted
                                    )
                                }
                            },
                            modifier = Modifier.testTag("reflection_tab_$index")
                        )
                    }
                }
            }

            // Tab Content
            when (activeTab) {
                0 -> {
                    // TAB 0: DAILY JOURNAL FEED
                    // Quick Mood Check-in Strip
                    item {
                        QuickMoodCheckInStrip(
                            selectedMood = null,
                            onMoodSelected = { mood ->
                                quickMoodPreset = mood
                                showQuickMoodDialog = true
                            }
                        )
                    }

                    // Search & Tag Filter Bar
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setReflectionSearchQuery(it) },
                                placeholder = { Text("Search journals, lessons, gratitudes, wins...") },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted)
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotBlank()) {
                                        IconButton(onClick = { viewModel.setReflectionSearchQuery("") }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reflection_search_bar"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFF43F5E),
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedContainerColor = DarkSurface,
                                    unfocusedContainerColor = DarkSurface
                                ),
                                singleLine = true
                            )

                            // Available Tag Filter Chips
                            val allTags = remember(reflections) {
                                val set = mutableSetOf("All")
                                reflections.forEach { r ->
                                    if (r.tags.isNotBlank()) {
                                        r.tags.split(",", "#", " ").map { it.trim().trimStart('#') }.filter { it.isNotBlank() }.forEach {
                                            set.add(it)
                                        }
                                    }
                                }
                                set.toList()
                            }

                            if (allTags.size > 1) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    allTags.forEach { tag ->
                                        val isSel = (selectedTag == tag) || (selectedTag.isNullOrBlank() && tag == "All")
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { viewModel.setSelectedReflectionTag(tag) }
                                                .testTag("reflection_tag_chip_$tag"),
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSel) Color(0xFFF43F5E).copy(alpha = 0.2f) else DarkSurfaceElevated,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSel) Color(0xFFF43F5E) else DarkBorderSubtle
                                            )
                                        ) {
                                            Text(
                                                text = if (tag == "All") "All Entries" else "#$tag",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSel) Color(0xFFF43F5E) else TextMuted,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Journal Entries List
                    if (filteredReflections.isEmpty()) {
                        item {
                            EmptyReflectionState(
                                isFiltered = searchQuery.isNotBlank() || (selectedTag != null && selectedTag != "All"),
                                onResetFilter = {
                                    viewModel.setReflectionSearchQuery("")
                                    viewModel.setSelectedReflectionTag("All")
                                },
                                onNewJournalClick = {
                                    editingReflection = null
                                    showEditorDialog = true
                                }
                            )
                        }
                    } else {
                        items(filteredReflections, key = { it.id }) { reflection ->
                            JournalEntryCard(
                                reflection = reflection,
                                onClick = { viewModel.selectReflectionForDetail(reflection) }
                            )
                        }
                    }
                }

                1 -> {
                    // TAB 1: MOOD & VITALITY
                    item {
                        MoodVitalityView(
                            analysis = analysis,
                            reflections = reflections,
                            onMoodSelected = { mood ->
                                quickMoodPreset = mood
                                showQuickMoodDialog = true
                            }
                        )
                    }
                }

                2 -> {
                    // TAB 2: PERSONAL GROWTH & GRATITUDE
                    item {
                        PersonalGrowthView(
                            analysis = analysis
                        )
                    }
                }

                3 -> {
                    // TAB 3: AI REFLECTION INSIGHTS
                    item {
                        AiReflectionInsightsView(
                            analysis = analysis
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }

    // Journal Entry Creator & Editor Modal
    if (showEditorDialog) {
        JournalEditorDialog(
            initialReflection = editingReflection,
            onDismiss = { showEditorDialog = false },
            onSave = { id, date, energyScore, moodEmoji, moodLabel, moodNote, freeformJournal, whatWentWell, whatLearned, gratitude, improveTomorrow, wins, tags, keyLesson, needleMover, drainGain ->
                viewModel.saveJournalEntry(
                    id = id,
                    date = date,
                    energyScore = energyScore,
                    moodEmoji = moodEmoji,
                    moodLabel = moodLabel,
                    moodNote = moodNote,
                    freeformJournal = freeformJournal,
                    whatWentWell = whatWentWell,
                    whatLearned = whatLearned,
                    gratitude = gratitude,
                    improveTomorrow = improveTomorrow,
                    wins = wins,
                    tags = tags,
                    keyLesson = keyLesson,
                    needleMover = needleMover,
                    drainGain = drainGain
                )
            },
            onDelete = if (editingReflection != null) {
                { id ->
                    viewModel.deleteReflection(id)
                    if (selectedDetail?.id == id) {
                        viewModel.selectReflectionForDetail(null)
                    }
                }
            } else null
        )
    }

    // Quick Mood Check-in Dialog
    if (showQuickMoodDialog) {
        QuickMoodCheckInDialog(
            initialMood = quickMoodPreset,
            onDismiss = { showQuickMoodDialog = false },
            onSave = { emoji, label, energy, note ->
                viewModel.quickMoodLog(emoji, label, energy, note)
            }
        )
    }
}

/**
 * Backward-compatible CreateReflectionDialog preserving signature for LifeOsApp.kt quick modal.
 */
@Composable
fun CreateReflectionDialog(
    onDismiss: () -> Unit,
    onConfirm: (score: Int, emoji: String, needleMover: String, drainGain: String, keyLesson: String) -> Unit
) {
    var score by remember { mutableIntStateOf(4) }
    var needleMover by remember { mutableStateOf("") }
    var drainGain by remember { mutableStateOf("") }
    var keyLesson by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⚡", fontSize = 22.sp)
                Text("Daily Reflection Audit", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select Vitality Level (1 to 5):", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val emojis = listOf("😴" to 1, "🥱" to 2, "⚡" to 3, "🚀" to 4, "👑" to 5)
                    emojis.forEach { (emoji, s) ->
                        val isSelected = score == s
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { score = s },
                            color = if (isSelected) GoldPrimary else DarkSurfaceElevated,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = emoji, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "$s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) DarkSurface else TextMuted
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = needleMover,
                    onValueChange = { needleMover = it },
                    label = { Text("What moved the needle most?") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF43F5E),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = drainGain,
                    onValueChange = { drainGain = it },
                    label = { Text("Energy gains vs drains?") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF43F5E),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = keyLesson,
                    onValueChange = { keyLesson = it },
                    label = { Text("One key lesson / takeaway") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF43F5E),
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
                    val emoji = when (score) {
                        1 -> "😴"
                        2 -> "🥱"
                        3 -> "⚡"
                        4 -> "🚀"
                        else -> "👑"
                    }
                    onConfirm(score, emoji, needleMover, drainGain, keyLesson)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E), contentColor = DarkSurface)
            ) {
                Text("Save Reflection", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}
