package id.cyranote.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object NoteStore {
    private fun file(context: Context): File = File(context.filesDir, "cyranote_notes.json")

    fun load(context: Context): List<Note> {
        val target = file(context)
        if (!target.exists()) return sampleNotes
        return runCatching {
            val array = JSONArray(target.readText())
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                Note(
                    id = item.getLong("id"),
                    title = item.optString("title"),
                    body = item.optString("body"),
                    dateLabel = item.optString("dateLabel"),
                    pinned = item.optBoolean("pinned"),
                    locked = item.optBoolean("locked"),
                    wrap = item.optBoolean("wrap", true),
                    lockPasswordHash = item.optString("lockPasswordHash"),
                    size = runCatching {
                        NoteSize.valueOf(item.optString("size"))
                    }.getOrDefault(NoteSize.NORMAL),
                    color = runCatching {
                        NoteColor.valueOf(item.optString("color"))
                    }.getOrDefault(NoteColor.BLANK)
                )
            }
        }.getOrDefault(sampleNotes)
    }

    fun save(context: Context, notes: List<Note>) {
        runCatching {
            val array = JSONArray()
            notes.forEach { note ->
                array.put(
                    JSONObject()
                        .put("id", note.id)
                        .put("title", note.title)
                        .put("body", note.body)
                        .put("dateLabel", note.dateLabel)
                        .put("pinned", note.pinned)
                        .put("locked", note.locked)
                        .put("wrap", note.wrap)
                        .put("size", note.size.name)
                        .put("lockPasswordHash", note.lockPasswordHash)
                        .put("color", note.color.name)
                )
            }
            file(context).writeText(array.toString())
        }
    }
}
