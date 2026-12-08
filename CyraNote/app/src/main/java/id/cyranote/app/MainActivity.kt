package id.cyranote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import id.cyranote.app.ui.NoteEditorScreen
import id.cyranote.app.ui.theme.CyraNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CyraNoteTheme {
                NoteEditorScreen()
            }
        }
    }
}
