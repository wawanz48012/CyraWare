package id.cyranote.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import id.cyranote.app.data.Note
import id.cyranote.app.data.NoteColor
import id.cyranote.app.data.sampleNotes
import kotlinx.coroutines.launch

@Composable
fun NoteListScreen(
    onAddNote: () -> Unit
) {
    var notes by remember { mutableStateOf(sampleNotes) }
    var query by rememberSaveable { mutableStateOf("") }
    var exportNote by remember { mutableStateOf<Note?>(null) }
    var filterColorName by rememberSaveable { mutableStateOf(NoteColor.BLANK.name) }
    var showColorFilter by rememberSaveable { mutableStateOf(false) }
    var themeNote by remember { mutableStateOf<Note?>(null) }
    val filterColor = NoteColor.valueOf(filterColorName)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val note = exportNote
        exportNote = null
        if (uri != null && note != null) {
            scope.launch {
                val saved = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        output.write("${note.title}\n\n${note.body}\n".toByteArray(Charsets.UTF_8))
                    } ?: error("File tidak bisa dibuka")
                }.isSuccess
                snackbarHostState.showSnackbar(
                    if (saved) "Catatan diekspor" else "Export gagal"
                )
            }
        }
    }

    val visibleNotes = notes
        .filter { note ->
            filterColor == NoteColor.BLANK || note.color == filterColor
        }
        .filter { note ->
            query.isBlank() ||
                note.title.contains(query, ignoreCase = true) ||
                note.body.contains(query, ignoreCase = true)
        }
        .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.id })

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNote,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Text(text = "+", fontSize = 28.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CyraNote",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showColorFilter = true }) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Row {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(NoteColor.GREEN.swatch)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(NoteColor.BLUE.swatch)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(NoteColor.PURPLE.swatch)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari catatan...") },
                singleLine = true,
                shape = RoundedCornerShape(25.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (visibleNotes.isEmpty()) {
                Text(
                    text = "Belum ada catatan. Yuk bikin yang pertama!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(visibleNotes, key = { it.id }) { note ->
                        NoteBar(
                            note = note,
                            onPinToggle = {
                                notes = notes.map { current ->
                                    if (current.id == note.id) {
                                        current.copy(pinned = !current.pinned)
                                    } else {
                                        current
                                    }
                                }
                            },
                            onDelete = {
                                val deleted = note
                                notes = notes.filterNot { it.id == note.id }
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Catatan dihapus",
                                        actionLabel = "Urungkan",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        notes = notes + deleted
                                    }
                                }
                            },
                            onExport = {
                                exportNote = note
                                val safeName = note.title
                                    .replace(Regex("[^A-Za-z0-9 _-]"), "")
                                    .trim()
                                    .ifBlank { "catatan" }
                                exportLauncher.launch("$safeName.txt")
                            },
                            onTheme = { themeNote = note }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    if (showColorFilter) {
        ColorPickerDialog(
            current = filterColor,
            onDismiss = { showColorFilter = false },
            onConfirm = { selected ->
                filterColorName = selected.name
                showColorFilter = false
            }
        )
    }

    themeNote?.let { target ->
        ColorPickerDialog(
            current = target.color,
            onDismiss = { themeNote = null },
            onConfirm = { selected ->
                notes = notes.map { current ->
                    if (current.id == target.id) {
                        current.copy(color = selected)
                    } else {
                        current
                    }
                }
                themeNote = null
            }
        )
    }
}

@Composable
private fun ColorPickerDialog(
    current: NoteColor,
    onDismiss: () -> Unit,
    onConfirm: (NoteColor) -> Unit
) {
    var pending by remember(current) { mutableStateOf(current) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = note.color.noteBackground,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                NoteColor.entries.chunked(2).forEach { rowColors ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowColors.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .padding(5.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.swatch)
                                    .border(
                                        width = if (pending == color) 3.dp else 1.dp,
                                        color = if (pending == color) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { pending = color }
                            ) {
                                if (color == NoteColor.BLANK) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawLine(
                                            color = Color(0xFFB8B8B8),
                                            start = Offset(0f, size.height),
                                            end = Offset(size.width, 0f),
                                            strokeWidth = 2f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onConfirm(pending) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Konfirmasi")
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteBar(
    note: Note,
    onPinToggle: () -> Unit,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    onTheme: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = note.color.noteBackground,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(16.dp)
                )
                .combinedClickable(
                    onClick = {},
                    onLongClick = { menuExpanded = true }
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.pinned) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "PIN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                    }
                    Text(
                        text = note.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (note.color.darkText) Color(0xFF1A1A1A) else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note.body,
                    fontSize = 14.sp,
                    color = if (note.color.darkText) Color(0xFF5A5A5A) else Color(0xFFD9D9D9),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note.dateLabel,
                    fontSize = 12.sp,
                    color = if (note.color.darkText) Color(0xFF8A8A8A) else Color(0xFFB8B8B8)
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (note.pinned) "Unpin" else "Pin") },
                onClick = {
                    menuExpanded = false
                    onPinToggle()
                }
            )
            DropdownMenuItem(
                text = { Text("Delete") },
                onClick = {
                    menuExpanded = false
                    onDelete()
                }
            )
            DropdownMenuItem(
                text = { Text("Export") },
                onClick = {
                    menuExpanded = false
                    onExport()
                }
            )
            DropdownMenuItem(
                text = { Text("Tema") },
                onClick = {
                    menuExpanded = false
                    onTheme()
                }
            )
        }
    }
}
