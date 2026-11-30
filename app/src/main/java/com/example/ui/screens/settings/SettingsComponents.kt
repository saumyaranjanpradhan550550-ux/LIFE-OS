package com.example.ui.screens.settings

import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsSystemDaydream
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.remote.supabase.UserSession
import com.example.ui.components.LifeOsCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBorder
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
fun ProfileCard(
    settings: UserSettingsEntity,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
    session: UserSession? = null,
    onLogoutClick: (() -> Unit)? = null
) {
    val avatarEmoji = remember(settings.avatarId) {
        SettingsConfigData.AVATARS.find { it.id == settings.avatarId }?.emoji ?: "⚡"
    }

    val displayEmail = remember(session, settings.emailPlaceholder) {
        if (session != null && !session.isGuest && session.email.isNotBlank()) {
            session.email
        } else {
            settings.emailPlaceholder
        }
    }

    val badgeText = if (session != null && !session.isGuest) "AUTHENTICATED" else "EXECUTIVE"
    val tierText = if (session != null && !session.isGuest) "Supabase Verified Session" else settings.accountTier

    LifeOsCard(
        modifier = modifier.testTag("settings_profile_card"),
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = GoldPrimary.copy(alpha = 0.35f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(GoldPrimary.copy(alpha = 0.15f), CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = avatarEmoji,
                        fontSize = 28.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = settings.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusBadge(
                            text = badgeText,
                            textColor = GoldLight,
                            backgroundColor = GoldContainer
                        )
                    }

                    Text(
                        text = displayEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = tierText,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Medium
                    )
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.testTag("edit_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        tint = GoldLight
                    )
                }
            }

            if (settings.bio.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = settings.bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileEditDialog(
    initialName: String,
    initialBio: String,
    initialAvatarId: String,
    onDismiss: () -> Unit,
    onSave: (name: String, bio: String, avatarId: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var bio by remember { mutableStateOf(initialBio) }
    var selectedAvatarId by remember { mutableStateOf(initialAvatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = "Edit Profile & Persona",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedLabelColor = GoldLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Personal Introduction / Bio") },
                    minLines = 3,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedLabelColor = GoldLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_bio_input")
                )

                Text(
                    text = "Select Persona Avatar",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SettingsConfigData.AVATARS.forEach { avatar ->
                        val isSelected = selectedAvatarId == avatar.id
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) GoldPrimary.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .then(
                                    if (isSelected) Modifier.background(
                                        GoldPrimary.copy(alpha = 0.2f),
                                        CircleShape
                                    ) else Modifier
                                )
                                .clickable { selectedAvatarId = avatar.id }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = avatar.emoji,
                                fontSize = 22.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), bio.trim(), selectedAvatarId)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = DarkSurface
                ),
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save Profile", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun PersonalizationSection(
    settings: UserSettingsEntity,
    onUpdatePersonalization: (
        productivityStyle: String,
        dailyPlanningStyle: String,
        dailyFocusPreference: String,
        prominentModules: String,
        personalPriorities: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedProductivity by remember(settings.productivityStyle) { mutableStateOf(settings.productivityStyle) }
    var selectedPlanning by remember(settings.dailyPlanningStyle) { mutableStateOf(settings.dailyPlanningStyle) }
    var selectedFocus by remember(settings.dailyFocusPreference) { mutableStateOf(settings.dailyFocusPreference) }
    var prioritiesText by remember(settings.personalPriorities) { mutableStateOf(settings.personalPriorities) }
    var prominentModulesList by remember(settings.prominentModules) {
        mutableStateOf(
            settings.prominentModules.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        )
    }

    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Productivity Style
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Preferred Productivity Architecture",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Configures cognitive sprint intervals and default pacing across LIFE OS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                SettingsConfigData.PRODUCTIVITY_STYLES.forEach { style ->
                    val isSelected = selectedProductivity == style.title
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) GoldPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedProductivity = style.title
                                onUpdatePersonalization(
                                    style.title,
                                    selectedPlanning,
                                    selectedFocus,
                                    prominentModulesList.joinToString(","),
                                    prioritiesText
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    selectedProductivity = style.title
                                    onUpdatePersonalization(
                                        style.title,
                                        selectedPlanning,
                                        selectedFocus,
                                        prominentModulesList.joinToString(","),
                                        prioritiesText
                                    )
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = GoldPrimary,
                                    unselectedColor = TextMuted
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Text(
                                    text = style.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) GoldLight else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = style.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Daily Planning Style & Focus
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Daily Planning Workflow",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                SettingsConfigData.PLANNING_STYLES.forEach { plan ->
                    val isSelected = selectedPlanning == plan.title
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) SapphireAccent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SapphireAccent else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedPlanning = plan.title
                                onUpdatePersonalization(
                                    selectedProductivity,
                                    plan.title,
                                    selectedFocus,
                                    prominentModulesList.joinToString(","),
                                    prioritiesText
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    selectedPlanning = plan.title
                                    onUpdatePersonalization(
                                        selectedProductivity,
                                        plan.title,
                                        selectedFocus,
                                        prominentModulesList.joinToString(","),
                                        prioritiesText
                                    )
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = SapphireAccent,
                                    unselectedColor = TextMuted
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) SapphireAccent else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = plan.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Prominent Dashboard Modules
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Prominent Dashboard Modules",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Select which modules appear prominently on your Home Command Center.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                SettingsConfigData.MODULE_OPTIONS.forEach { (modId, modTitle) ->
                    val isChecked = prominentModulesList.contains(modId)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val updated = if (isChecked) {
                                    prominentModulesList.filter { it != modId }
                                } else {
                                    prominentModulesList + modId
                                }
                                prominentModulesList = updated
                                onUpdatePersonalization(
                                    selectedProductivity,
                                    selectedPlanning,
                                    selectedFocus,
                                    updated.joinToString(","),
                                    prioritiesText
                                )
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                val updated = if (checked) {
                                    if (!prominentModulesList.contains(modId)) prominentModulesList + modId else prominentModulesList
                                } else {
                                    prominentModulesList.filter { it != modId }
                                }
                                prominentModulesList = updated
                                onUpdatePersonalization(
                                    selectedProductivity,
                                    selectedPlanning,
                                    selectedFocus,
                                    updated.joinToString(","),
                                    prioritiesText
                                )
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = GoldPrimary,
                                uncheckedColor = TextMuted
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = modTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 4. Personal Priorities
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Core Personal Priorities",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Informs AI strategic recommendations, daily briefing prioritization, and decision tradeoffs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                OutlinedTextField(
                    value = prioritiesText,
                    onValueChange = { prioritiesText = it },
                    placeholder = { Text("e.g. Health, Mastery, Financial Independence, Family") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = DarkBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onUpdatePersonalization(
                            selectedProductivity,
                            selectedPlanning,
                            selectedFocus,
                            prominentModulesList.joinToString(","),
                            prioritiesText.trim()
                        )
                        Toast.makeText(context, "Personalization preferences updated", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = DarkSurface
                    ),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Save Priorities", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AppearanceSection(
    settings: UserSettingsEntity,
    onThemeSelect: (themeMode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val themeOptions = listOf(
        Triple("dark", "Dark Mode", "High contrast black, charcoal & gold amber"),
        Triple("light", "Light Mode", "Crisp paper-white, warm gold & slate accents"),
        Triple("system", "System Default", "Automatically follows device OS dark/light setting")
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Display Theme & Interface Aesthetics",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Select your preferred visual aesthetic. Changes apply seamlessly across all LIFE OS modules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                themeOptions.forEach { (mode, title, desc) ->
                    val isSelected = settings.themeMode.equals(mode, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) GoldPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onThemeSelect(mode) }
                            .testTag("theme_option_$mode")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        when (mode) {
                                            "dark" -> DarkSurfaceElevated
                                            "light" -> Color(0xFFE2E8F0)
                                            else -> SapphireAccent.copy(alpha = 0.15f)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (mode) {
                                        "dark" -> Icons.Default.DarkMode
                                        "light" -> Icons.Default.LightMode
                                        else -> Icons.Default.SettingsSystemDaydream
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) GoldPrimary else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) GoldLight else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }

                            if (isSelected) {
                                StatusBadge(
                                    text = "ACTIVE",
                                    textColor = GoldLight,
                                    backgroundColor = GoldContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageSection(
    settings: UserSettingsEntity,
    onLanguageSelect: (langCode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "System Language & Localization",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SapphireAccent.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, SapphireAccent.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = SapphireAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "English (US) is the active primary language. Localization catalogs for additional languages are staged and ready in the framework.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SapphireAccent
                        )
                    }
                }

                SettingsConfigData.LANGUAGES.forEach { lang ->
                    val isSelected = settings.languageCode.equals(lang.code, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) GoldPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLanguageSelect(lang.code) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) GoldLight else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "(${lang.name})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    text = lang.region,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }

                            StatusBadge(
                                text = lang.readiness,
                                textColor = if (lang.isPrimary) EmeraldSuccess else GoldLight,
                                backgroundColor = if (lang.isPrimary) Color(0xFF064E3B) else GoldContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsSection(
    settings: UserSettingsEntity,
    onUpdateNotifications: (
        remindersEnabled: Boolean,
        dailyPlanning: Boolean,
        dailyPlanningTime: String,
        goalCheckIn: Boolean,
        skillPractice: Boolean,
        reflection: Boolean,
        reflectionTime: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var masterEnabled by remember(settings.remindersEnabled) { mutableStateOf(settings.remindersEnabled) }
    var dailyPlanning by remember(settings.dailyPlanningReminder) { mutableStateOf(settings.dailyPlanningReminder) }
    var dailyPlanningTime by remember(settings.dailyPlanningTime) { mutableStateOf(settings.dailyPlanningTime) }
    var goalCheckIn by remember(settings.goalCheckInReminder) { mutableStateOf(settings.goalCheckInReminder) }
    var skillPractice by remember(settings.skillPracticeReminder) { mutableStateOf(settings.skillPracticeReminder) }
    var reflection by remember(settings.reflectionReminder) { mutableStateOf(settings.reflectionReminder) }
    var reflectionTime by remember(settings.reflectionTime) { mutableStateOf(settings.reflectionTime) }

    fun commit() {
        onUpdateNotifications(
            masterEnabled,
            dailyPlanning,
            dailyPlanningTime,
            goalCheckIn,
            skillPractice,
            reflection,
            reflectionTime
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Strategic Reminders",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "System notifications for planning & routines",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    Switch(
                        checked = masterEnabled,
                        onCheckedChange = {
                            masterEnabled = it
                            commit()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GoldLight,
                            checkedTrackColor = GoldPrimary.copy(alpha = 0.5f)
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Note: Standard system and browser permissions apply. Scheduled alarms fire locally via device clock.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                AnimatedVisibility(visible = masterEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Daily Planning
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Daily Morning Briefing",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Pings at $dailyPlanningTime to organize the day",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Switch(
                                checked = dailyPlanning,
                                onCheckedChange = {
                                    dailyPlanning = it
                                    commit()
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Goal Check-in
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Goal Milestone Check-ins",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Weekly pace alignment alerts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Switch(
                                checked = goalCheckIn,
                                onCheckedChange = {
                                    goalCheckIn = it
                                    commit()
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Skill Practice
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Skill Practice Streak Alert",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Reminds before streak cutoff",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Switch(
                                checked = skillPractice,
                                onCheckedChange = {
                                    skillPractice = it
                                    commit()
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Evening Reflection
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Evening Reflection & Journal",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Sunset review prompt at $reflectionTime",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Switch(
                                checked = reflection,
                                onCheckedChange = {
                                    reflection = it
                                    commit()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppPreferencesSection(
    settings: UserSettingsEntity,
    onUpdatePreferences: (
        dateFormat: String,
        weekStartDay: String,
        defaultPlannerView: String,
        showDashboardQuotes: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDateFormat by remember(settings.dateFormat) { mutableStateOf(settings.dateFormat) }
    var selectedWeekDay by remember(settings.weekStartDay) { mutableStateOf(settings.weekStartDay) }
    var selectedPlannerView by remember(settings.defaultPlannerView) { mutableStateOf(settings.defaultPlannerView) }
    var showQuotes by remember(settings.showDashboardQuotes) { mutableStateOf(settings.showDashboardQuotes) }

    fun commit() {
        onUpdatePreferences(selectedDateFormat, selectedWeekDay, selectedPlannerView, showQuotes)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Calendar & Formatting Preferences",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Date Format
                Text(
                    text = "Date Format",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingsConfigData.DATE_FORMATS.forEach { fmt ->
                        val isSelected = selectedDateFormat == fmt
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) GoldPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedDateFormat = fmt
                                    commit()
                                }
                        ) {
                            Text(
                                text = fmt,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) GoldLight else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Week Start Day
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "First Day of the Week",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Controls weekly planner strips and routine grids",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsConfigData.WEEK_DAYS.forEach { day ->
                            val isSelected = selectedWeekDay == day
                            OutlinedButton(
                                onClick = {
                                    selectedWeekDay = day
                                    commit()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) GoldPrimary.copy(alpha = 0.15f) else Color.Transparent
                                ),
                                border = BorderStroke(1.dp, if (isSelected) GoldPrimary else DarkBorder)
                            ) {
                                Text(
                                    text = day,
                                    color = if (isSelected) GoldLight else TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Default Planner View
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Default Time Planner View",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "View opened when navigating to Time & Routine",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SettingsConfigData.PLANNER_VIEWS.forEach { view ->
                            val isSelected = selectedPlannerView == view
                            OutlinedButton(
                                onClick = {
                                    selectedPlannerView = view
                                    commit()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) SapphireAccent.copy(alpha = 0.15f) else Color.Transparent
                                ),
                                border = BorderStroke(1.dp, if (isSelected) SapphireAccent else DarkBorder)
                            ) {
                                Text(
                                    text = view,
                                    color = if (isSelected) SapphireAccent else TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DataPrivacySection(
    onExportData: () -> String,
    onClearCache: (onComplete: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showExportDialog by remember { mutableStateOf(false) }
    var exportJsonContent by remember { mutableStateOf("") }
    var showClearConfirmation by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LifeOsCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Data Sovereignty & Local Storage",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "All LIFE OS data is persisted in a local Room SQLite database on your device. Zero telemetry or personal records are shared with third parties.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            exportJsonContent = onExportData()
                            clipboardManager.setText(AnnotatedString(exportJsonContent))
                            Toast.makeText(context, "System summary copied to clipboard", Toast.LENGTH_SHORT).show()
                            showExportDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SapphireAccent,
                            contentColor = DarkSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_data_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export JSON", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showClearConfirmation = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseUrgent),
                        border = BorderStroke(1.dp, RoseUrgent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clear_cache_button")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Cache")
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = "System Data Export Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "The telemetry and configuration JSON below has been copied to your device clipboard:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        Text(
                            text = exportJsonContent,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showExportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = "Reset Local System Cache?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RoseUrgent
                )
            },
            text = {
                Text(
                    text = "This will clear local cache records and restore the initial LIFE OS baseline. Your user profile settings and preferences will remain preserved. No remote cloud account is affected.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearCache {
                            Toast.makeText(context, "Local cache reset successfully", Toast.LENGTH_SHORT).show()
                        }
                        showClearConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseUrgent, contentColor = Color.White)
                ) {
                    Text("Confirm Reset", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}
