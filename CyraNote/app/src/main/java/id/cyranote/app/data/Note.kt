package id.cyranote.app.data

data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val dateLabel: String,
    val pinned: Boolean = false,
    val color: NoteColor = NoteColor.BLANK,
    val locked: Boolean = false,
    val wrap: Boolean = true,
    val size: NoteSize = NoteSize.NORMAL,
    val lockPasswordHash: String = ""
)

val sampleNotes = listOf(
    Note(
        id = 1L,
        title = "Selamat Datang!",
        body = "Ini catatan pertamamu. Pencet + untuk bikin baru, klik catatan untuk edit.",
        dateLabel = "8 Des 2026",
        pinned = true,
        color = NoteColor.BLANK
    ),
    Note(
        id = 2L,
        title = "Belanja besok",
        body = "Beras, telur, kopi, sabun",
        dateLabel = "7 Des 2026",
        color = NoteColor.GREEN
    ),
    Note(
        id = 3L,
        title = "Ide proyek",
        body = "Catatan minimalis, save, save as, export",
        dateLabel = "6 Des 2026",
        color = NoteColor.YELLOW
    )
)
