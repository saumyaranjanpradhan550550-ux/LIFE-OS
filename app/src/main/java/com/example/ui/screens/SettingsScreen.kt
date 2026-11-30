package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.supabase.SupabaseConfig
import com.example.data.remote.supabase.SupabaseConnectionState
import com.example.data.remote.supabase.SupabaseSchemaProvider
import com.example.ui.LifeOsViewModel
import com.example.ui.components.LifeOsCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.screens.settings.AppearanceSection
import com.example.ui.screens.settings.AppPreferencesSection
import com.example.ui.screens.settings.DataPrivacySection
import com.example.ui.screens.settings.LanguageSection
import com.example.ui.screens.settings.NotificationsSection
import com.example.ui.screens.settings.PersonalizationSection
import com.example.ui.screens.settings.ProfileCard
import com.example.ui.screens.settings.ProfileEditDialog
import com.example.ui.screens.settings.SettingsTab
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseUrgent
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val supabaseStatus by viewModel.supabaseStatus.collectAsStateWithLifecycle()
    val isTestingSupabase by viewModel.isTestingSupabase.collectAsStateWithLifecycle()
    val isSyncingSupabase by viewModel.isSyncingSupabase.collectAsStateWithLifecycle()
    val lastSyncResult by viewModel.lastSyncResult.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(SettingsTab.PERSONALIZATION) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showSupabaseSetupDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. User Profile Hero Card
        item {
            ProfileCard(
                settings = userSettings,
                session = session,
                onEditClick = { showEditProfileDialog = true },
                onLogoutClick = { showLogoutConfirmDialog = true }
            )
        }

        // 2. Settings Category Filter Bar
        item {
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        label = {
                            Text(
                                text = tab.label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = DarkSurface,
                            selectedLeadingIconColor = DarkSurface,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            iconColor = TextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = GoldPrimary
                        ),
                        modifier = Modifier.testTag("settings_tab_${tab.id}")
                    )
                }
            }
        }

        // 3. Tab Contents
        when (selectedTab) {
            SettingsTab.PROFILE -> {
                item {
                    SectionHeader(
                        title = "Profile & Identity",
                        subtitle = "Manage your operator name, bio, and system credentials"
                    )
                }
                item {
                    LifeOsCard(
                        backgroundColor = MaterialTheme.colorScheme.surface,
                        borderColor = MaterialTheme.colorScheme.outlineVariant
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Account & Environment Credentials",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Truthful storage architecture telemetry. No unprovisioned external auth is claimed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Storage Engine", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                Text("Room SQLite (Persistent)", color = EmeraldSuccess, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Cloud Synchronization", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    if (supabaseStatus.state == SupabaseConnectionState.CONNECTED) "Connected (PostgreSQL)" else "Prepared Standby",
                                    color = if (supabaseStatus.state == SupabaseConnectionState.CONNECTED) EmeraldSuccess else GoldLight,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Central AI Engine", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                Text("Multi-Module Life Intelligence", color = SapphireAccent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { showEditProfileDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Edit Name & Persona Bio", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    LifeOsCard(
                        backgroundColor = MaterialTheme.colorScheme.surface,
                        borderColor = if (session?.isGuest == true) GoldPrimary.copy(alpha = 0.35f) else EmeraldSuccess.copy(alpha = 0.5f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (session?.isGuest == true) GoldLight else EmeraldSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Supabase Auth Session",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                StatusBadge(
                                    text = if (session?.isGuest == true) "LOCAL SANDBOX" else "AUTHENTICATED",
                                    textColor = if (session?.isGuest == true) GoldLight else EmeraldSuccess,
                                    backgroundColor = if (session?.isGuest == true) GoldContainer else EmeraldSuccess.copy(alpha = 0.15f)
                                )
                            }

                            Text(
                                text = if (session?.isGuest == true) {
                                    "You are signed in with a local development sandbox session. Data persists locally in SQLite."
                                } else {
                                    "Authenticated via Supabase GoTrue REST Auth. Cloud data operations enforce user Row Level Security."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Auth Identity", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    session?.email?.ifBlank { null } ?: "guest@lifeos.local",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("User ID (UUID)", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    session?.userId?.take(18)?.plus("...") ?: "local_sandbox",
                                    color = TextMuted,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Session Validity", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    if (session?.isValid() == true) "Active (Valid Token)" else "Expired / Guest",
                                    color = if (session?.isValid() == true) EmeraldSuccess else RoseUrgent,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedButton(
                                onClick = { showLogoutConfirmDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseUrgent),
                                border = BorderStroke(1.dp, RoseUrgent.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign Out of LIFE OS", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            SettingsTab.PERSONALIZATION -> {
                item {
                    SectionHeader(
                        title = "Personalization Center",
                        subtitle = "Productivity architecture, planning rhythms, and dashboard modules"
                    )
                }
                item {
                    PersonalizationSection(
                        settings = userSettings,
                        onUpdatePersonalization = { prod, plan, focus, mods, priors ->
                            viewModel.updatePersonalization(prod, plan, focus, mods, priors)
                        }
                    )
                }
            }

            SettingsTab.APPEARANCE -> {
                item {
                    SectionHeader(
                        title = "Display & Visual Aesthetics",
                        subtitle = "Select Dark Mode, Light Mode, or follow Device System"
                    )
                }
                item {
                    AppearanceSection(
                        settings = userSettings,
                        onThemeSelect = { mode ->
                            viewModel.updateThemeMode(mode)
                            Toast.makeText(context, "Theme set to: ${mode.replaceFirstChar { it.uppercase() }}", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            SettingsTab.LANGUAGE -> {
                item {
                    SectionHeader(
                        title = "Language & Locale Settings",
                        subtitle = "System interface language and staged localization catalogs"
                    )
                }
                item {
                    LanguageSection(
                        settings = userSettings,
                        onLanguageSelect = { code ->
                            viewModel.updateLanguage(code)
                            Toast.makeText(context, "Language updated to: $code", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            SettingsTab.NOTIFICATIONS -> {
                item {
                    SectionHeader(
                        title = "Strategic Notification Cadence",
                        subtitle = "Daily briefing, habit alarms, and evening reflection check-ins"
                    )
                }
                item {
                    NotificationsSection(
                        settings = userSettings,
                        onUpdateNotifications = { master, daily, dailyTime, goal, skill, refl, reflTime ->
                            viewModel.updateNotificationPreferences(master, daily, dailyTime, goal, skill, refl, reflTime)
                            Toast.makeText(context, "Notification preferences updated", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            SettingsTab.PREFERENCES -> {
                item {
                    SectionHeader(
                        title = "Calendar & Formatting Preferences",
                        subtitle = "Date conventions, week-start configuration, and planner views"
                    )
                }
                item {
                    AppPreferencesSection(
                        settings = userSettings,
                        onUpdatePreferences = { fmt, week, view, quotes ->
                            viewModel.updateAppPreferences(fmt, week, view, quotes)
                            Toast.makeText(context, "Preferences saved", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            SettingsTab.DATA_PRIVACY -> {
                item {
                    SectionHeader(
                        title = "Data Sovereignty & Local Cache",
                        subtitle = "Export JSON telemetry or safely clear local cached entries"
                    )
                }
                item {
                    DataPrivacySection(
                        onExportData = { viewModel.exportDataSummary() },
                        onClearCache = { onDone ->
                            viewModel.clearLocalCache { onDone() }
                        }
                    )
                }
            }

            SettingsTab.CLOUD_BACKEND -> {
                item {
                    SectionHeader(
                        title = "Cloud Backend & Supabase Integration",
                        subtitle = "Scalable PostgreSQL, Row Level Security & data sync pipeline"
                    )
                }

                item {
                    LifeOsCard(
                        backgroundColor = MaterialTheme.colorScheme.surface,
                        borderColor = when (supabaseStatus.state) {
                            SupabaseConnectionState.CONNECTED -> EmeraldSuccess.copy(alpha = 0.4f)
                            SupabaseConnectionState.ERROR -> RoseUrgent.copy(alpha = 0.4f)
                            else -> GoldPrimary.copy(alpha = 0.3f)
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Header Row with Status Badge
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
                                            .size(32.dp)
                                            .background(
                                                when (supabaseStatus.state) {
                                                    SupabaseConnectionState.CONNECTED -> EmeraldSuccess.copy(alpha = 0.15f)
                                                    SupabaseConnectionState.ERROR -> RoseUrgent.copy(alpha = 0.15f)
                                                    else -> GoldPrimary.copy(alpha = 0.15f)
                                                },
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (supabaseStatus.state) {
                                                SupabaseConnectionState.CONNECTED -> Icons.Default.CloudDone
                                                SupabaseConnectionState.ERROR -> Icons.Default.Warning
                                                else -> Icons.Default.CloudQueue
                                            },
                                            contentDescription = null,
                                            tint = when (supabaseStatus.state) {
                                                SupabaseConnectionState.CONNECTED -> EmeraldSuccess
                                                SupabaseConnectionState.ERROR -> RoseUrgent
                                                else -> GoldLight
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Supabase PostgreSQL Backend",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = SupabaseConfig.getMaskedUrl(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }

                                StatusBadge(
                                    text = when (supabaseStatus.state) {
                                        SupabaseConnectionState.CONNECTED -> "CONNECTED"
                                        SupabaseConnectionState.CONNECTING -> "PINGING..."
                                        SupabaseConnectionState.CONFIGURED_STANDBY -> "STANDBY"
                                        SupabaseConnectionState.ERROR -> "ERROR"
                                        SupabaseConnectionState.UNCONFIGURED -> "LOCAL ONLY"
                                    },
                                    textColor = when (supabaseStatus.state) {
                                        SupabaseConnectionState.CONNECTED -> EmeraldSuccess
                                        SupabaseConnectionState.ERROR -> RoseUrgent
                                        SupabaseConnectionState.UNCONFIGURED -> GoldLight
                                        else -> SapphireAccent
                                    },
                                    backgroundColor = DarkSurfaceElevated,
                                    borderColor = DarkBorder
                                )
                            }

                            // Explanatory Status Message
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = supabaseStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            // Last Sync Summary (if available)
                            if (lastSyncResult != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (lastSyncResult!!.message.contains("failed", true)) RoseUrgent.copy(alpha = 0.15f) else EmeraldSuccess.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, if (lastSyncResult!!.message.contains("failed", true)) RoseUrgent.copy(alpha = 0.3f) else EmeraldSuccess.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = lastSyncResult!!.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (lastSyncResult!!.message.contains("failed", true)) RoseUrgent else EmeraldSuccess,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            // Action Buttons Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Handshake Button
                                Button(
                                    onClick = { viewModel.testSupabaseConnection() },
                                    enabled = !isTestingSupabase,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldPrimary,
                                        contentColor = DarkSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .testTag("test_supabase_connection_button")
                                ) {
                                    if (isTestingSupabase) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = DarkSurface, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Testing...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Test Handshake", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Sync to Cloud Button
                                OutlinedButton(
                                    onClick = { viewModel.syncWithSupabase() },
                                    enabled = supabaseStatus.state == SupabaseConnectionState.CONNECTED && !isSyncingSupabase,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (supabaseStatus.state == SupabaseConnectionState.CONNECTED) EmeraldSuccess else MaterialTheme.colorScheme.outlineVariant),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = if (supabaseStatus.state == SupabaseConnectionState.CONNECTED) EmeraldSuccess else TextMuted
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sync_supabase_button")
                                ) {
                                    if (isSyncingSupabase) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = EmeraldSuccess, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Syncing...", fontSize = 12.sp)
                                    } else {
                                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Sync Cloud", fontSize = 12.sp)
                                    }
                                }
                            }

                            // Guide Button
                            OutlinedButton(
                                onClick = { showSupabaseSetupDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("view_supabase_guide_button")
                            ) {
                                Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("View Supabase SQL Schema & Setup Guide", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // App Information Footer
        item {
            LifeOsCard(
                backgroundColor = MaterialTheme.colorScheme.surface,
                borderColor = MaterialTheme.colorScheme.outlineVariant
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LIFE OS Executive Architecture",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Settings, Personalization, Room SQLite & Supabase Ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    StatusBadge(text = "v1.3.0", textColor = GoldLight, backgroundColor = GoldContainer)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // Profile Edit Dialog
    if (showEditProfileDialog) {
        ProfileEditDialog(
            initialName = userSettings.displayName,
            initialBio = userSettings.bio,
            initialAvatarId = userSettings.avatarId,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, bio, avatarId ->
                viewModel.updateProfile(name, bio, avatarId)
                showEditProfileDialog = false
                Toast.makeText(context, "Profile saved successfully", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Supabase Setup & SQL Guide Modal
    if (showSupabaseSetupDialog) {
        AlertDialog(
            onDismissRequest = { showSupabaseSetupDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.CloudQueue, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(24.dp))
                    Text("Supabase Backend Setup Guide", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Follow these simple beginner steps to deploy your private PostgreSQL backend on Supabase without writing backend code:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = SupabaseSchemaProvider.STEP_BY_STEP_GUIDE,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Production SQL Schema (13 Tables + RLS):",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight
                        )

                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(SupabaseSchemaProvider.SQL_SCHEMA))
                                Toast.makeText(context, "SQL Schema copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = GoldLight)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Full SQL", color = GoldLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = SupabaseSchemaProvider.SQL_SCHEMA.take(600) + "\n\n-- ... [Click 'Copy Full SQL' above to copy all 13 tables & RLS policies]",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = TextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSupabaseSetupDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Sign Out of LIFE OS?",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "You will be signed out and returned to the authentication portal. Your local device records remain securely saved.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseUrgent, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}
