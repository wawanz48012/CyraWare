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
            var darkTheme by rememberSaveable { mutableStateOf(false) }
            var showEditor by rememberSaveable { mutableStateOf(false) }
            CyraNoteTheme(darkTheme = darkTheme) {
                if (showEditor) {
                    NoteEditorScreen(onBack = { showEditor = false })
                } else {
                    NoteListScreen(
                        darkTheme = darkTheme,
                        onToggleTheme = { darkTheme = !darkTheme },
                        onAddNote = { showEditor = true }
                    )
                }
            }
        }
    }
}
