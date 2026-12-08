package id.cyranote.app.data

enum class NoteSize(
    val label: String,
    val fontSize: Int,
    val lineHeight: Int
) {
    TINY("Tiny", 14, 21),
    SMALL("Small", 16, 24),
    NORMAL("Normal", 18, 27),
    BIG("Big", 22, 33),
    GIANT("Giant", 28, 42)
}
