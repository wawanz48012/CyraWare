package id.cyranote.app.data

enum class NoteSize(
    val label: String,
    val fontSize: Int,
    val lineHeight: Int
) {
    TINY("Tiny", 14, 18),
    SMALL("Small", 16, 20),
    NORMAL("Normal", 18, 22),
    BIG("Big", 22, 26),
    GIANT("Giant", 28, 32)
}
