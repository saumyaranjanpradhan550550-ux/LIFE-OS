package com.example.ui.screens.organizer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrganizerFolderEntity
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
import com.example.ui.theme.RoseWarning
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditorDialog(
    initialNote: NoteEntity?,
    folders: List<OrganizerFolderEntity>,
    onDismiss: () -> Unit,
    onSave: (NoteEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    var selectedFolder by remember { mutableStateOf(initialNote?.folderName ?: if (folders.isNotEmpty()) folders.first().name else "General") }
    var tagsString by remember { mutableStateOf(initialNote?.tags ?: "") }
    var isPinned by remember { mutableStateOf(initialNote?.isPinned ?: false) }
    var isFavorite by remember { mutableStateOf(initialNote?.isFavorite ?: false) }
    var isArchived by remember { mutableStateOf(initialNote?.isArchived ?: false) }
    var selectedColorHex by remember { mutableStateOf(initialNote?.colorHex ?: "#1E2230") }

    var isPreviewMode by remember { mutableStateOf(false) }
    var showFolderDropdown by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var newTagInput by remember { mutableStateOf("") }
    var showAddTagDialog by remember { mutableStateOf(false) }

    // Truthful Auto-Save State Tracking
    var hasUnsavedChanges by remember { mutableStateOf(false) }
    var lastSavedTimestamp by remember { mutableStateOf(initialNote?.updatedAt ?: System.currentTimeMillis()) }

    // Detect user edits
    LaunchedEffect(title, content, selectedFolder, tagsString, isPinned, isFavorite, isArchived, selectedColorHex) {
        if (initialNote != null) {
            val isDifferent = title != initialNote.title ||
                    content != initialNote.content ||
                    selectedFolder != initialNote.folderName ||
                    tagsString != initialNote.tags ||
                    isPinned != initialNote.isPinned ||
                    isFavorite != initialNote.isFavorite ||
                    isArchived != initialNote.isArchived ||
                    selectedColorHex != initialNote.colorHex
            hasUnsavedChanges = isDifferent
        } else {
            hasUnsavedChanges = title.isNotBlank() || content.isNotBlank()
        }
    }

    // Word and character counts
    val wordCount by remember {
        derivedStateOf {
            if (content.isBlank()) 0
            else content.trim().split(Regex("\\s+")).size
        }
    }
    val charCount by remember {
        derivedStateOf { content.length }
    }

    Dialog(
        onDismissRequest = {
            if (title.isNotBlank()) {
                val noteToSave = (initialNote ?: NoteEntity(title = title)).copy(
                    title = title.trim(),
                    content = content.trim(),
                    folderName = selectedFolder,
                    tags = tagsString.trim(),
                    isPinned = isPinned,
                    isFavorite = isFavorite,
                    isArchived = isArchived,
                    colorHex = selectedColorHex,
                    updatedAt = System.currentTimeMillis()
                )
                onSave(noteToSave)
            }
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .testTag("note_editor_screen"),
            color = DarkBackground
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Navigation Bar
                Surface(
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Close & Folder selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("note_editor_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Note",
                                    tint = TextSecondary
                                )
                            }

                            // Folder Dropdown button
                            Box {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showFolderDropdown = true },
                                    color = DarkSurfaceElevated,
                                    border = BorderStroke(1.dp, DarkBorderSubtle),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Folder,
                                            contentDescription = null,
                                            tint = Color(0xFFA78BFA),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = selectedFolder,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showFolderDropdown,
                                    onDismissRequest = { showFolderDropdown = false },
                                    modifier = Modifier.background(DarkSurfaceElevated)
                                ) {
                                    folders.forEach { folder ->
                                        DropdownMenuItem(
                                            text = { Text(folder.name, color = TextPrimary) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Folder,
                                                    contentDescription = null,
                                                    tint = Color(0xFFA78BFA)
                                                )
                                            },
                                            onClick = {
                                                selectedFolder = folder.name
                                                showFolderDropdown = false
                                            }
                                        )
                                    }
                                    if (folders.none { it.name == "General" }) {
                                        DropdownMenuItem(
                                            text = { Text("General", color = TextPrimary) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Folder,
                                                    contentDescription = null,
                                                    tint = TextMuted
                                                )
                                            },
                                            onClick = {
                                                selectedFolder = "General"
                                                showFolderDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Right: Actions (Pin, Favorite, Archive, Save)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Truthful Saved Status Pill
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (hasUnsavedChanges) GoldContainer.copy(alpha = 0.2f) else EmeraldSuccess.copy(alpha = 0.15f),
                                border = BorderStroke(
                                    1.dp,
                                    if (hasUnsavedChanges) GoldPrimary.copy(alpha = 0.4f) else EmeraldSuccess.copy(alpha = 0.3f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(
                                                color = if (hasUnsavedChanges) GoldLight else EmeraldSuccess,
                                                shape = CircleShape
                                            )
                                    )
                                    Text(
                                        text = if (hasUnsavedChanges) "Unsaved" else "Saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = if (hasUnsavedChanges) GoldLight else EmeraldSuccess,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Pin
                            IconButton(onClick = { isPinned = !isPinned }) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pin",
                                    tint = if (isPinned) GoldLight else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Favorite
                            IconButton(onClick = { isFavorite = !isFavorite }) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) RoseWarning else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Archive
                            IconButton(onClick = { isArchived = !isArchived }) {
                                Icon(
                                    imageVector = if (isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                                    contentDescription = "Archive",
                                    tint = if (isArchived) GoldLight else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            if (initialNote != null && onDelete != null) {
                                IconButton(onClick = { showDeleteConfirm = true }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = RoseWarning,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Done / Save Button
                            Button(
                                onClick = {
                                    if (title.isNotBlank()) {
                                        val noteToSave = (initialNote ?: NoteEntity(title = title)).copy(
                                            title = title.trim(),
                                            content = content.trim(),
                                            folderName = selectedFolder,
                                            tags = tagsString.trim(),
                                            isPinned = isPinned,
                                            isFavorite = isFavorite,
                                            isArchived = isArchived,
                                            colorHex = selectedColorHex,
                                            updatedAt = System.currentTimeMillis()
                                        )
                                        onSave(noteToSave)
                                        lastSavedTimestamp = System.currentTimeMillis()
                                        hasUnsavedChanges = false
                                        onDismiss()
                                    }
                                },
                                enabled = title.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = DarkSurface
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("note_editor_save_btn")
                            ) {
                                Text(
                                    text = "Done",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Formatting Toolbar Strip
                Surface(
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Markdown formatting buttons
                        ToolbarButton(label = "H1", icon = Icons.Default.Title) {
                            content += if (content.endsWith("\n") || content.isEmpty()) "# " else "\n# "
                        }
                        ToolbarButton(label = "H2", icon = Icons.Default.FormatSize) {
                            content += if (content.endsWith("\n") || content.isEmpty()) "## " else "\n## "
                        }
                        ToolbarButton(label = "B", icon = Icons.Default.FormatBold) {
                            content += "**bold**"
                        }
                        ToolbarButton(label = "I", icon = Icons.Default.FormatItalic) {
                            content += "*italic*"
                        }
                        ToolbarButton(label = "List", icon = Icons.Default.FormatListBulleted) {
                            content += if (content.endsWith("\n") || content.isEmpty()) "- " else "\n- "
                        }
                        ToolbarButton(label = "Check", icon = Icons.Default.Check) {
                            content += if (content.endsWith("\n") || content.isEmpty()) "- [ ] " else "\n- [ ] "
                        }
                        ToolbarButton(label = "Quote", icon = Icons.Default.FormatQuote) {
                            content += if (content.endsWith("\n") || content.isEmpty()) "> " else "\n> "
                        }
                        ToolbarButton(label = "Code", icon = Icons.Default.Code) {
                            content += "\n```\n// code snippet\n```\n"
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Preview Mode Toggle
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isPreviewMode = !isPreviewMode },
                            color = if (isPreviewMode) Color(0xFFA78BFA) else DarkSurface,
                            border = BorderStroke(1.dp, if (isPreviewMode) Color(0xFFC4B5FD) else DarkBorderSubtle),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPreviewMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Preview",
                                    tint = if (isPreviewMode) DarkSurface else TextSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isPreviewMode) "Edit Mode" else "Preview",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPreviewMode) DarkSurface else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Editor Content Area
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Note Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = {
                            Text(
                                "Note Title...",
                                color = TextMuted,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_editor_title_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (isPreviewMode) {
                        // Rendered Markdown Preview
                        MarkdownPreview(content = content)
                    } else {
                        // Multiline Content Editor
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            placeholder = {
                                Text(
                                    "Write your thoughts, strategic decisions, mental models, or markdown notes...\n\nUse # for headers, - for lists, **bold**, and > for quotes.",
                                    color = TextMuted,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp
                                )
                            },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = TextPrimary,
                                lineHeight = 22.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(360.dp)
                                .testTag("note_editor_content_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tags Section
                    Text(
                        text = "Tags & Classification",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val tagsList = tagsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tagsList.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFC4B5FD)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove Tag",
                                        tint = TextMuted,
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable {
                                                tagsString = tagsList.filter { it != tag }.joinToString(", ")
                                            }
                                    )
                                }
                            }
                        }

                        // Add Tag Chip
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DarkSurface,
                            border = BorderStroke(1.dp, DarkBorderSubtle),
                            modifier = Modifier.clickable { showAddTagDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Add Tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldLight
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Card Accent Color Picker
                    Text(
                        text = "Card Surface Tint",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NoteColorPalette.options.forEach { colorOpt ->
                            val isSelected = selectedColorHex.equals(colorOpt.hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colorOpt.color)
                                    .clickable { selectedColorHex = colorOpt.hex }
                                    .then(
                                        if (isSelected) Modifier.background(
                                            color = colorOpt.color,
                                            shape = CircleShape
                                        ) else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Footer Telemetry Bar
                Surface(
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$wordCount words • $charCount characters",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontSize = 11.sp
                        )

                        Text(
                            text = "Last updated: ${OrganizerDateUtils.formatRelativeTime(lastSavedTimestamp)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    // Add Tag Dialog
    if (showAddTagDialog) {
        AlertDialog(
            onDismissRequest = { showAddTagDialog = false },
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Add Tag", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newTagInput,
                    onValueChange = { newTagInput = it },
                    placeholder = { Text("e.g. strategy, decisions, ideas") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = newTagInput.trim().replace("#", "")
                        if (clean.isNotBlank()) {
                            tagsString = if (tagsString.isBlank()) clean else "$tagsString, $clean"
                        }
                        newTagInput = ""
                        showAddTagDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
                ) {
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTagDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirm && initialNote != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DarkSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Delete Note?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to permanently delete \"${initialNote.title}\"? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(initialNote.id)
                        showDeleteConfirm = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseWarning, contentColor = Color.White)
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
private fun ToolbarButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorderSubtle),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = TextSecondary,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MarkdownPreview(content: String) {
    Surface(
        color = DarkSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DarkBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val lines = content.lines()
            var inCodeBlock = false
            val codeLines = mutableListOf<String>()

            lines.forEach { line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("```")) {
                    if (inCodeBlock) {
                        // Render accumulated code
                        Surface(
                            color = DarkBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, DarkBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = codeLines.joinToString("\n"),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = GoldLight,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        codeLines.clear()
                        inCodeBlock = false
                    } else {
                        inCodeBlock = true
                    }
                } else if (inCodeBlock) {
                    codeLines.add(line)
                } else if (trimmed.startsWith("# ")) {
                    Text(
                        text = trimmed.removePrefix("# ").trim(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight
                    )
                } else if (trimmed.startsWith("## ")) {
                    Text(
                        text = trimmed.removePrefix("## ").trim(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC4B5FD)
                    )
                } else if (trimmed.startsWith("> ")) {
                    Surface(
                        color = DarkSurface,
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = trimmed.removePrefix("> ").trim(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = TextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ")) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Done",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = trimmed.substring(6).trim(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                } else if (trimmed.startsWith("- [ ] ")) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(DarkSurface, shape = RoundedCornerShape(4.dp))
                                .border(1.dp, DarkBorder, shape = RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = trimmed.substring(6).trim(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                } else if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("•", color = GoldLight, fontWeight = FontWeight.Bold)
                        Text(
                            text = trimmed.substring(2).trim(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                } else if (trimmed.isNotEmpty()) {
                    Text(
                        text = trimmed,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}
