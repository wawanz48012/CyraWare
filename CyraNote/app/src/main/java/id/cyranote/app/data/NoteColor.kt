package id.cyranote.app.data

import androidx.compose.ui.graphics.Color

enum class NoteColor(
    val swatch: Color,
    val noteBackground: Color,
    val darkText: Boolean = true
) {
    BLANK(Color(0xFFF2F2F2), Color.White),
    PINK(Color(0xFFFF7A85), Color(0xFFFFE3E6)),
    ORANGE(Color(0xFFFFA94D), Color(0xFFFFEDD8)),
    YELLOW(Color(0xFFFFE066), Color(0xFFFFF3C4)),
    GREEN(Color(0xFF8FE388), Color(0xFFDFF3E4)),
    BLUE(Color(0xFF82A6FF), Color(0xFFDEE8FF)),
    PURPLE(Color(0xFFB388EB), Color(0xFFEADFFF)),
    BLACK(Color(0xFF333333), Color(0xFF333333), darkText = false),
    GRAY(Color(0xFFC9C9C9), Color(0xFFEDEDED)),
    WHITE(Color.White, Color.White)
}
