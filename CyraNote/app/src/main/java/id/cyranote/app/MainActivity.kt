package id.cyranote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import id.cyranote.app.ui.NoteEditorScreen
import id.cyranote.app.ui.NoteListScreen
import id.cyranote.app.ui.theme.CyraNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showEditor by rememberSaveable { mutableStateOf(false) }
            CyraNoteTheme {
                if (showEditor) {
                    NoteEditorScreen(onBack = { showEditor = false })
                } else {
                    NoteListScreen(
                        onAddNote = { showEditor = true }
                    )
                }
            }
        }
    }
}
