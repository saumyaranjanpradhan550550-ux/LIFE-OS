package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.goals.CreateOrEditGoalDialog
import com.example.ui.screens.CreateReflectionDialog
import com.example.ui.screens.CreateResourceDialog
import com.example.ui.screens.CreateSkillDialog
import com.example.ui.components.LifeOsNotFoundSection
import com.example.ui.screens.organizer.NoteEditorDialog
import com.example.ui.screens.time.CreateTaskDialog
import com.example.ui.screens.DecisionScreen
import com.example.ui.screens.DigitalOrganizerScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoneyScreen
import com.example.ui.screens.ReflectionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.TimeScreen
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeOsApp(
    viewModel: LifeOsViewModel = viewModel()
) {
    val session by viewModel.session.collectAsStateWithLifecycle()

    // Gate all modules behind Supabase Authentication or Local Sandbox session
    if (session == null || !session!!.isValid()) {
        AuthScreen(authManager = viewModel.authManager)
        return
    }

    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    var showMenuDropdown by remember { mutableStateOf(false) }

    // Quick Action Dialog States
    var showQuickAddGoal by remember { mutableStateOf(false) }
    var showQuickAddTask by remember { mutableStateOf(false) }
    var showQuickAddSkill by remember { mutableStateOf(false) }
    var showQuickAddNote by remember { mutableStateOf(false) }
    var showQuickReflection by remember { mutableStateOf(false) }

    // Handle back button to return to home if on a sub-screen
    if (currentSection != "home") {
        BackHandler {
            viewModel.navigateTo("home")
        }
    }

    val navItems = listOf(
        NavItem("home", "Home", Icons.Default.Home),
        NavItem("goals", "Goals", Icons.Default.Flag),
        NavItem("time", "Time", Icons.Default.DateRange),
        NavItem("skills", "Skills", Icons.Default.TrendingUp),
        NavItem("ai", "AI Coach", Icons.Default.AutoAwesome)
    )

    val desktopNavItems = listOf(
        NavItem("home", "Home", Icons.Default.Home),
        NavItem("goals", "Goals", Icons.Default.Flag),
        NavItem("time", "Time", Icons.Default.DateRange),
        NavItem("skills", "Skills", Icons.Default.TrendingUp),
        NavItem("money", "Money", Icons.Default.Wallet),
        NavItem("organizer", "Vault", Icons.Default.Folder),
        NavItem("decision", "Decide", Icons.Default.Balance),
        NavItem("reflection", "Support", Icons.Default.SelfImprovement),
        NavItem("ai", "AI Coach", Icons.Default.AutoAwesome)
    )

    val railScrollState = rememberScrollState()

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val isWideScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Adaptive Desktop/Tablet Sidebar Navigation Rail
            if (isWideScreen) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_life_os_logo_1795711519349),
                                contentDescription = "LIFE OS Logo",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "LIFE OS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(railScrollState)
                        .testTag("desktop_nav_rail")
                ) {
                    desktopNavItems.forEach { item ->
                        NavigationRailItem(
                            selected = currentSection == item.id,
                            onClick = { viewModel.navigateTo(item.id) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = GoldLight,
                                indicatorColor = GoldPrimary,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    NavigationRailItem(
                        selected = currentSection == "settings",
                        onClick = { viewModel.navigateTo("settings") },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = GoldLight,
                            indicatorColor = GoldPrimary,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }

            // Main Content Area
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    // Only show Scaffold TopAppBar on sub-screens; Home screen has its own integrated header
                    if (currentSection != "home") {
                        TopAppBar(
                            title = {
                                Text(
                                    text = getSectionTitle(currentSection),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { viewModel.navigateTo("home") }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back to Home",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = { showMenuDropdown = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "All Modules",
                                        tint = GoldLight
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenuDropdown,
                                    onDismissRequest = { showMenuDropdown = false },
                                    modifier = Modifier.background(DarkSurfaceElevated)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Money Manager", color = TextPrimary) },
                                        leadingIcon = { Icon(Icons.Default.Wallet, contentDescription = null, tint = GoldLight) },
                                        onClick = {
                                            viewModel.navigateTo("money")
                                            showMenuDropdown = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Digital Organizer", color = TextPrimary) },
                                        leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, tint = Color(0xFFA78BFA)) },
                                        onClick = {
                                            viewModel.navigateTo("organizer")
                                            showMenuDropdown = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Decision Assistant", color = TextPrimary) },
                                        leadingIcon = { Icon(Icons.Default.Balance, contentDescription = null, tint = Color(0xFFF97316)) },
                                        onClick = {
                                            viewModel.navigateTo("decision")
                                            showMenuDropdown = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Personal Support", color = TextPrimary) },
                                        leadingIcon = { Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = Color(0xFFF43F5E)) },
                                        onClick = {
                                            viewModel.navigateTo("reflection")
                                            showMenuDropdown = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Settings & Status", color = TextPrimary) },
                                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = TextMuted) },
                                        onClick = {
                                            viewModel.navigateTo("settings")
                                            showMenuDropdown = false
                                        }
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("mobile_bottom_nav")
                        ) {
                            navItems.forEach { item ->
                                val selected = currentSection == item.id
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.id) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = GoldLight,
                                        indicatorColor = GoldPrimary,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1200.dp)
                    ) {
                        AnimatedContent(
                            targetState = currentSection,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.98f)) togetherWith fadeOut(animationSpec = tween(180))
                            },
                            label = "module_transition",
                            modifier = Modifier.fillMaxSize()
                        ) { section ->
                            when (section) {
                                "home" -> HomeScreen(
                                    viewModel = viewModel,
                                    onOpenAddGoal = { showQuickAddGoal = true },
                                    onOpenAddTask = { showQuickAddTask = true },
                                    onOpenAddSkill = { showQuickAddSkill = true },
                                    onOpenAddNote = { showQuickAddNote = true },
                                    onOpenReflection = { showQuickReflection = true }
                                )
                                "goals" -> GoalsScreen(viewModel = viewModel)
                                "time" -> TimeScreen(viewModel = viewModel)
                                "skills" -> SkillsScreen(viewModel = viewModel)
                                "ai" -> AiAssistantScreen(viewModel = viewModel)
                                "money" -> MoneyScreen(viewModel = viewModel)
                                "organizer" -> DigitalOrganizerScreen(viewModel = viewModel)
                                "decision" -> DecisionScreen(viewModel = viewModel)
                                "reflection" -> ReflectionScreen(viewModel = viewModel)
                                "settings" -> SettingsScreen(viewModel = viewModel)
                                else -> LifeOsNotFoundSection(
                                    requestedRoute = section,
                                    onReturnHome = { viewModel.navigateTo("home") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Global Quick Action Dialogs
    if (showQuickAddGoal) {
        CreateOrEditGoalDialog(
            initialGoal = null,
            onDismiss = { showQuickAddGoal = false },
            onSave = { title, desc, cat, deadline, days, priority, why, milestones ->
                viewModel.addGoal(title, desc, cat, deadline, days, priority, milestones, why)
                showQuickAddGoal = false
            }
        )
    }

    if (showQuickAddTask) {
        CreateTaskDialog(
            defaultDay = "Thu",
            onDismiss = { showQuickAddTask = false },
            onConfirm = { title, cat, day, duration, time, priority, isPriority ->
                viewModel.addTask(title, cat, day, duration, time, priority, isPriority)
                showQuickAddTask = false
            }
        )
    }

    if (showQuickAddSkill) {
        CreateSkillDialog(
            onDismiss = { showQuickAddSkill = false },
            onConfirm = { name, cat, lvl, targetXp, weeklyMins, sched ->
                viewModel.addSkill(name, cat, lvl, targetXp, weeklyMins, sched)
                showQuickAddSkill = false
            }
        )
    }

    if (showQuickAddNote) {
        val folders by viewModel.folders.collectAsStateWithLifecycle()
        NoteEditorDialog(
            initialNote = null,
            folders = folders,
            onDismiss = { showQuickAddNote = false },
            onSave = { newNote ->
                viewModel.addNote(
                    title = newNote.title,
                    content = newNote.content,
                    folderName = newNote.folderName,
                    tags = newNote.tags,
                    isPinned = newNote.isPinned,
                    isFavorite = newNote.isFavorite,
                    colorHex = newNote.colorHex
                )
                showQuickAddNote = false
            }
        )
    }

    if (showQuickReflection) {
        CreateReflectionDialog(
            onDismiss = { showQuickReflection = false },
            onConfirm = { score, emoji, needle, drain, lesson ->
                viewModel.addReflection(score, emoji, needle, drain, lesson)
                showQuickReflection = false
            }
        )
    }
}

private data class NavItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

private fun getSectionTitle(section: String): String {
    return when (section) {
        "home" -> "LIFE OS Dashboard"
        "goals" -> "Life Direction"
        "time" -> "Time & Routine"
        "skills" -> "Skill Builder"
        "ai" -> "AI Life Strategist"
        "money" -> "Money Manager"
        "organizer" -> "Digital Organizer"
        "decision" -> "Decision Assistant"
        "reflection" -> "Personal Support"
        "settings" -> "System Settings"
        else -> "LIFE OS"
    }
}
