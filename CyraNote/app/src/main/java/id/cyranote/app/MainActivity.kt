package id.cyranote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import id.cyranote.app.data.Note
import id.cyranote.app.data.NoteColor
import id.cyranote.app.data.NoteSize
import id.cyranote.app.data.NoteStore
import id.cyranote.app.ui.NoteEditorScreen
import id.cyranote.app.ui.NoteListScreen
import id.cyranote.app.ui.theme.CyraNoteTheme
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var notes by remember { mutableStateOf(NoteStore.load(this)) }
            var showEditor by rememberSaveable { mutableStateOf(false) }
            var editorViewMode by rememberSaveable { mutableStateOf(false) }
            var editorTitle by rememberSaveable { mutableStateOf("") }
            var editorText by rememberSaveable { mutableStateOf("") }
            var editingNoteId by rememberSaveable { mutableStateOf<Long?>(null) }
            var editorColorName by rememberSaveable { mutableStateOf(NoteColor.BLANK.name) }
            var editorLocked by rememberSaveable { mutableStateOf(false) }
            var editorLockPasswordHash by rememberSaveable { mutableStateOf("") }
            val editorColor = NoteColor.valueOf(editorColorName)
            var editorWrap by rememberSaveable { mutableStateOf(true) }
            var editorSizeName by rememberSaveable { mutableStateOf(NoteSize.NORMAL.name) }
            val editorSize = NoteSize.valueOf(editorSizeName)

            fun updateNotes(newNotes: List<Note>) {
                notes = newNotes
                NoteStore.save(this, newNotes)
            }

            fun autosave(
                title: String,
                text: String,
                color: NoteColor = editorColor,
                locked: Boolean = editorLocked,
                wrap: Boolean = editorWrap,
                size: NoteSize = editorSize,
                lockPasswordHash: String = editorLockPasswordHash
            ) {
                editorTitle = title
                editorText = text
                editorColorName = color.name
                editorLocked = locked
                editorWrap = wrap
                editorSizeName = size.name
                editorLockPasswordHash = lockPasswordHash
                val currentId = editingNoteId
                if (title.isBlank() && text.isBlank()) {
                    if (currentId != null) {
                        updateNotes(notes.filterNot { it.id == currentId })
                        editingNoteId = null
                    }
                    return
                }
                val noteTitle = title.trim().take(60).ifBlank {
                    text.lines().firstOrNull()?.trim()?.take(60).orEmpty()
                }
                val body = text.trim()
                if (currentId == null) {
                    val newId = System.currentTimeMillis()
                    editingNoteId = newId
                    updateNotes(
                        notes + Note(
                            id = newId,
                            title = noteTitle,
                            body = body,
                            dateLabel = todayLabel(),
                            color = color,
                            locked = locked,
                            wrap = wrap,
                            size = size,
                            lockPasswordHash = lockPasswordHash
                        )
                    )
                } else {
                    updateNotes(
                        notes.map { note ->
                            if (note.id == currentId) {
                                note.copy(
                                    title = noteTitle,
                                    body = body,
                                    dateLabel = todayLabel(),
                                    color = color,
                                    locked = locked,
                                    wrap = wrap,
                                    size = size,
                                    lockPasswordHash = lockPasswordHash
                                )
                            } else {
                                note
                            }
                        }
                    )
                }
            }

            CyraNoteTheme {
                if (showEditor) {
                    NoteEditorScreen(
                        title = editorTitle,
                        onTitleChange = { autosave(it, editorText) },
                        text = editorText,
                        onTextChange = { autosave(editorTitle, it) },
                        color = editorColor,
                        onColorChange = {
                            autosave(editorTitle, editorText, color = it)
                        },
                        locked = editorLocked,
                        lockPasswordHash = editorLockPasswordHash,
                        onLockedChange = { locked, hash ->
                            autosave(
                                editorTitle,
                                editorText,
                                locked = locked,
                                lockPasswordHash = hash
                            )
                        },
                        wrap = editorWrap,
                        onWrapChange = {
                            autosave(editorTitle, editorText, wrap = it)
                        },
                        size = editorSize,
                        onSizeChange = {
                            autosave(editorTitle, editorText, size = it)
                        },
                        viewMode = editorViewMode,
                        onUbah = { editorViewMode = false },
                        onBack = { showEditor = false }
                    )
                } else {
                    NoteListScreen(
                        notes = notes,
                        onNotesChange = { updateNotes(it) },
                        onAddNote = {
                            editorTitle = ""
                            editorText = ""
                            editingNoteId = null
                            editorColorName = NoteColor.BLANK.name
                            editorLocked = false
                            editorLockPasswordHash = ""
                            editorWrap = true
                            editorSizeName = NoteSize.NORMAL.name
                            editorViewMode = false
                            showEditor = true
                        },
                        onOpenNote = { note ->
                            editorTitle = note.title
                            editorText = note.body
                            editingNoteId = note.id
                            editorColorName = note.color.name
                            editorLocked = note.locked
                            editorLockPasswordHash = note.lockPasswordHash
                            editorWrap = note.wrap
                            editorSizeName = note.size.name
                            editorViewMode = true
                            showEditor = true
                        }
                    )
                }
            }
        }
    }
}

private fun todayLabel(): String {
    val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
    val calendar = Calendar.getInstance()
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val month = months[calendar.get(Calendar.MONTH)]
    val year = calendar.get(Calendar.YEAR)
    return "$day $month $year"
}
