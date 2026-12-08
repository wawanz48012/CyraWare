package id.cyranote.app.data

import androidx.compose.ui.graphics.Color

enum class NoteColor(
    val swatch: Color,
    val noteBackground: Color,
    val accordionBackground: Color,
    val darkText: Boolean = true
) {
    BLANK(Color(0xFFF2F2F2), Color.White, Color(0xFFD9D9D9)),
    PINK(Color(0xFFFF7A85), Color(0xFFFFE3E6), Color(0xFFFFB3BA)),
    ORANGE(Color(0xFFFFA94D), Color(0xFFFFEDD8), Color(0xFFFFCC99)),
    YELLOW(Color(0xFFFFE066), Color(0xFFFFF3C4), Color(0xFFFFE89A)),
    GREEN(Color(0xFF8FE388), Color(0xFFDFF3E4), Color(0xFFA8D8B9)),
    BLUE(Color(0xFF82A6FF), Color(0xFFDEE8FF), Color(0xFFB3C6FF)),
    PURPLE(Color(0xFFB388EB), Color(0xFFEADFFF), Color(0xFFD3B8F5)),
    BLACK(
        Color(0xFF333333),
        Color(0xFF333333),
        Color(0xFF555555),
        darkText = false
    ),
    GRAY(Color(0xFFC9C9C9), Color(0xFFEDEDED), Color(0xFFB8B8B8)),
    WHITE(Color.White, Color.White, Color(0xFFEDEDED))
}
