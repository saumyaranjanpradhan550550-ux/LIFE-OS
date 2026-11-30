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
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrganizerDocumentEntity
import com.example.data.local.entity.OrganizerFolderEntity
import com.example.ui.LifeOsViewModel
import com.example.ui.screens.organizer.CreateOrEditFolderDialog
import com.example.ui.screens.organizer.DeleteFolderConfirmDialog
import com.example.ui.screens.organizer.DocumentDetailDialog
import com.example.ui.screens.organizer.DocumentItemCard
import com.example.ui.screens.organizer.FolderItemCard
import com.example.ui.screens.organizer.FolderSelectorStrip
import com.example.ui.screens.organizer.NoteEditorDialog
import com.example.ui.screens.organizer.NoteFilterType
import com.example.ui.screens.organizer.NoteItemCard
import com.example.ui.screens.organizer.NoteSortOrder
import com.example.ui.screens.organizer.OrganizerEmptyState
import com.example.ui.screens.organizer.OrganizerTabsStrip
import com.example.ui.screens.organizer.OrganizerTopHeader
import com.example.ui.screens.organizer.TagFilterStrip
import com.example.ui.screens.organizer.UploadOrRegisterDocumentDialog
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoseWarning
import com.example.ui.theme.SapphireAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DigitalOrganizerScreen(
    viewModel: LifeOsViewModel,
    modifier: Modifier = Modifier
) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()

    val currentTab by viewModel.organizerTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.noteSearchQuery.collectAsStateWithLifecycle()
    val selectedFolder by viewModel.selectedOrganizerFolder.collectAsStateWithLifecycle()
    val selectedTag by viewModel.selectedOrganizerTag.collectAsStateWithLifecycle()
    val noteFilter by viewModel.noteFilterType.collectAsStateWithLifecycle()
    val sortOrder by viewModel.noteSortOrder.collectAsStateWithLifecycle()
    val selectedNoteForDetail by viewModel.selectedNoteForDetail.collectAsStateWithLifecycle()

    // Dialog Visibility States
    var showCreateNoteDialog by remember { mutableStateOf(false) }
    var noteToEdit by remember { mutableStateOf<NoteEntity?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var folderToEdit by remember { mutableStateOf<OrganizerFolderEntity?>(null) }
    var folderToDelete by remember { mutableStateOf<OrganizerFolderEntity?>(null) }
    var showUploadDocumentDialog by remember { mutableStateOf(false) }
    var selectedDocForDetail by remember { mutableStateOf<OrganizerDocumentEntity?>(null) }
    var showSortDropdown by remember { mutableStateOf(false) }

    // Aggregate tags across all active notes
    val availableTags by remember(notes) {
        derivedStateOf {
            notes.flatMap { it.tags.split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
        }
    }

    // Filter and Sort Notes
    val filteredNotes by remember(notes, searchQuery, selectedFolder, selectedTag, noteFilter, sortOrder) {
        derivedStateOf {
            var list = notes

            // 1. Filter by Folder
            if (selectedFolder != "All") {
                list = list.filter { it.folderName.equals(selectedFolder, ignoreCase = true) }
            }

            // 2. Filter by Tag
            if (!selectedTag.isNullOrBlank()) {
                list = list.filter { it.tags.contains(selectedTag!!, ignoreCase = true) }
            }

            // 3. Filter by Filter Type (All, Favorites, Pinned, Archived)
            list = when (noteFilter) {
                "Favorites" -> list.filter { it.isFavorite && !it.isArchived }
                "Pinned" -> list.filter { it.isPinned && !it.isArchived }
                "Archived" -> list.filter { it.isArchived }
                else -> list.filter { !it.isArchived }
            }

            // 4. Filter by Search Query
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                list = list.filter {
                    it.title.lowercase().contains(q) ||
                            it.content.lowercase().contains(q) ||
                            it.tags.lowercase().contains(q) ||
                            it.folderName.lowercase().contains(q)
                }
            }

            // 5. Sort
            when (sortOrder) {
                "Oldest" -> list.sortedBy { it.createdAt }
                "Alphabetical" -> list.sortedBy { it.title.lowercase() }
                else -> {
                    // Newest: pinned notes on top, then by updatedAt desc
                    list.sortedWith(
                        compareByDescending<NoteEntity> { it.isPinned }
                            .thenByDescending { it.updatedAt }
                    )
                }
            }
        }
    }

    // Filter Documents
    val filteredDocuments by remember(documents, searchQuery, selectedFolder) {
        derivedStateOf {
            var list = documents
            if (selectedFolder != "All") {
                list = list.filter { it.folderName.equals(selectedFolder, ignoreCase = true) }
            }
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                list = list.filter {
                    it.name.lowercase().contains(q) ||
                            it.tags.lowercase().contains(q) ||
                            it.notes.lowercase().contains(q) ||
                            it.fileType.lowercase().contains(q) ||
                            it.folderName.lowercase().contains(q)
                }
            }
            list.sortedByDescending { it.uploadTimestamp }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (currentTab == "Documents") {
                        showUploadDocumentDialog = true
                    } else if (currentTab == "Folders") {
                        showCreateFolderDialog = true
                    } else {
                        showCreateNoteDialog = true
                    }
                },
                containerColor = GoldPrimary,
                contentColor = DarkSurface,
                modifier = Modifier.testTag("organizer_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Item"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("digital_organizer_screen")
        ) {
            // 1. TOP HEADER & TELEMETRY
            OrganizerTopHeader(
                totalNotes = notes.count { !it.isArchived },
                pinnedOrFavorites = notes.count { (it.isPinned || it.isFavorite) && !it.isArchived },
                foldersCount = folders.size,
                documentsCount = documents.size,
                onNewNoteClick = { showCreateNoteDialog = true },
                onUploadDocClick = { showUploadDocumentDialog = true }
            )

            // 2. SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setNoteSearchQuery(it) },
                placeholder = {
                    Text(
                        text = if (currentTab == "Documents") "Search document vault by name, tags, or notes..."
                        else "Search notes, mental models, protocols & tags...",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextMuted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.setNoteSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear Search",
                                tint = TextMuted
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFA78BFA),
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("organizer_search_field")
            )

            // 3. TAB STRIP (Notes, Documents, Folders)
            OrganizerTabsStrip(
                selectedTab = currentTab,
                notesCount = notes.count { !it.isArchived },
                documentsCount = documents.size,
                foldersCount = folders.size,
                onTabSelected = { viewModel.setOrganizerTab(it) }
            )

            // 4. TAB CONTENTS
            when (currentTab) {
                "Notes" -> {
                    // Folder & Tag Filter Strips
                    FolderSelectorStrip(
                        folders = folders,
                        selectedFolder = selectedFolder,
                        onFolderSelected = { viewModel.setSelectedOrganizerFolder(it) },
                        onNewFolderClick = { showCreateFolderDialog = true }
                    )

                    TagFilterStrip(
                        availableTags = availableTags,
                        selectedTag = selectedTag,
                        onTagSelected = { viewModel.setSelectedOrganizerTag(it) }
                    )

                    // Filter Mode & Sort Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick Filter Chips (All, Favorites, Pinned, Archived)
                        val filterModes = listOf("All", "Favorites", "Pinned", "Archived")
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            filterModes.forEach { mode ->
                                val isSelected = noteFilter == mode
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.setNoteFilterType(mode) }
                                        .testTag("note_filter_$mode"),
                                    color = if (isSelected) GoldPrimary.copy(alpha = 0.2f) else DarkSurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) GoldPrimary else DarkBorderSubtle
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = mode,
                                        color = if (isSelected) GoldLight else TextSecondary,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        // Sort Dropdown
                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showSortDropdown = true },
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, DarkBorderSubtle),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sort,
                                        contentDescription = "Sort",
                                        tint = TextMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = sortOrder,
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showSortDropdown,
                                onDismissRequest = { showSortDropdown = false },
                                modifier = Modifier.background(DarkSurfaceElevated)
                            ) {
                                listOf("Newest", "Oldest", "Alphabetical").forEach { sort ->
                                    DropdownMenuItem(
                                        text = { Text(sort, color = TextPrimary) },
                                        onClick = {
                                            viewModel.setNoteSortOrder(sort)
                                            showSortDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Notes List
                    if (filteredNotes.isEmpty()) {
                        OrganizerEmptyState(
                            title = if (searchQuery.isNotBlank()) "No Matching Notes Found" else "No Notes in this View",
                            subtitle = if (searchQuery.isNotBlank()) "Try refining your search query or reset folder and tag filters."
                            else "Your personal knowledge vault starts here. Record high-leverage principles, protocols, and ideas.",
                            actionLabel = "Create New Note",
                            onActionClick = { showCreateNoteDialog = true }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredNotes, key = { it.id }) { note ->
                                NoteItemCard(
                                    note = note,
                                    onClick = { noteToEdit = note },
                                    onTogglePin = { viewModel.toggleNotePinned(note.id, note.isPinned) },
                                    onToggleFavorite = { viewModel.toggleNoteFavorite(note.id, note.isFavorite) },
                                    onToggleArchive = { viewModel.toggleNoteArchived(note.id, note.isArchived) },
                                    onDelete = { viewModel.deleteNote(note.id) }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(32.dp))
                            }
                        }
                    }
                }

                "Documents" -> {
                    // Documents Tab
                    if (filteredDocuments.isEmpty()) {
                        OrganizerEmptyState(
                            title = if (searchQuery.isNotBlank()) "No Documents Match Your Search" else "Document Vault is Empty",
                            subtitle = if (searchQuery.isNotBlank()) "Try adjusting your search criteria."
                            else "Stage PDFs, executive roadmaps, spreadsheets, and diagrams in your private device vault.",
                            actionLabel = "Add Document",
                            onActionClick = { showUploadDocumentDialog = true }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredDocuments, key = { it.id }) { doc ->
                                DocumentItemCard(
                                    doc = doc,
                                    onViewDetail = { selectedDocForDetail = doc },
                                    onDelete = { viewModel.deleteDocument(doc.id) }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(32.dp))
                            }
                        }
                    }
                }

                "Folders" -> {
                    // Folders Tab
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(folders, key = { it.id }) { folder ->
                            val folderNotesCount = notes.count { it.folderName.equals(folder.name, ignoreCase = true) && !it.isArchived }
                            val folderDocsCount = documents.count { it.folderName.equals(folder.name, ignoreCase = true) }

                            FolderItemCard(
                                folder = folder,
                                notesCount = folderNotesCount,
                                docsCount = folderDocsCount,
                                onClick = {
                                    viewModel.setSelectedOrganizerFolder(folder.name)
                                    viewModel.setOrganizerTab("Notes")
                                },
                                onRename = { folderToEdit = folder },
                                onDelete = { folderToDelete = folder }
                            )
                        }

                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showCreateFolderDialog = true },
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, DarkBorderSubtle),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Create New Knowledge Folder",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldLight
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }

    // Note Creator & Editor Dialog
    if (showCreateNoteDialog) {
        NoteEditorDialog(
            initialNote = null,
            folders = folders,
            onDismiss = { showCreateNoteDialog = false },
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
                showCreateNoteDialog = false
            }
        )
    }

    if (noteToEdit != null) {
        NoteEditorDialog(
            initialNote = noteToEdit,
            folders = folders,
            onDismiss = { noteToEdit = null },
            onSave = { updated ->
                viewModel.updateNote(updated)
                noteToEdit = null
            },
            onDelete = { id ->
                viewModel.deleteNote(id)
                noteToEdit = null
            }
        )
    }

    // Folder Dialogs
    if (showCreateFolderDialog) {
        CreateOrEditFolderDialog(
            initialFolder = null,
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name, icon, colorHex ->
                viewModel.addFolder(name, icon, colorHex)
                showCreateFolderDialog = false
            }
        )
    }

    if (folderToEdit != null) {
        CreateOrEditFolderDialog(
            initialFolder = folderToEdit,
            onDismiss = { folderToEdit = null },
            onConfirm = { name, icon, colorHex ->
                viewModel.updateFolder(folderToEdit!!.copy(name = name, iconName = icon, colorHex = colorHex))
                folderToEdit = null
            }
        )
    }

    if (folderToDelete != null) {
        DeleteFolderConfirmDialog(
            folderName = folderToDelete!!.name,
            onDismiss = { folderToDelete = null },
            onConfirm = {
                viewModel.deleteFolder(folderToDelete!!.id)
                folderToDelete = null
            }
        )
    }

    // Document Dialogs
    if (showUploadDocumentDialog) {
        UploadOrRegisterDocumentDialog(
            folders = folders,
            onDismiss = { showUploadDocumentDialog = false },
            onSaveDocument = { name, path, size, type, mime, folder, tags, notesText ->
                viewModel.addDocument(
                    name = name,
                    filePath = path,
                    fileSizeFormatted = size,
                    fileType = type,
                    mimeType = mime,
                    folderName = folder,
                    tags = tags,
                    notes = notesText,
                    isStoredLocally = true
                )
                showUploadDocumentDialog = false
            }
        )
    }

    if (selectedDocForDetail != null) {
        DocumentDetailDialog(
            doc = selectedDocForDetail!!,
            onDismiss = { selectedDocForDetail = null },
            onDelete = {
                viewModel.deleteDocument(selectedDocForDetail!!.id)
                selectedDocForDetail = null
            }
        )
    }
}

// Backward-compatible Adapter for existing legacy callers in LifeOsApp.kt
@Composable
fun CreateResourceDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Documents") }
    var note by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Add Vault Item", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Folder / Category") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Notes Content / Executive Summary") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA78BFA),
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
                        onConfirm(title, category, note, tags)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkSurface)
            ) {
                Text("Save to Vault", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}
