package id.cyrascan.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HistoryItem(val id: String, var name: String, val fileName: String, val created: Long)

object HistoryStore {

    private fun dir(ctx: Context): File = File(ctx.filesDir, "history").apply { mkdirs() }
    private fun indexFile(ctx: Context): File = File(dir(ctx), "index.json")

    fun list(ctx: Context): MutableList<HistoryItem> {
        val f = indexFile(ctx)
        if (!f.exists()) return mutableListOf()
        val arr = JSONArray(f.readText())
        val out = mutableListOf<HistoryItem>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(HistoryItem(o.getString("id"), o.getString("name"), o.getString("file"), o.getLong("created")))
        }
        return out
    }

    private fun saveIndex(ctx: Context, items: List<HistoryItem>) {
        val arr = JSONArray()
        for (it in items) {
            arr.put(JSONObject().put("id", it.id).put("name", it.name).put("file", it.fileName).put("created", it.created))
        }
        indexFile(ctx).writeText(arr.toString())
    }

    fun add(ctx: Context, base: Bitmap): HistoryItem {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        var id = stamp
        var n = 1
        val items = list(ctx)
        while (items.any { it.id == id }) {
            n++
            id = "${stamp}_$n"
        }
        val fileName = "$id.jpg"
        FileOutputStream(File(dir(ctx), fileName)).use { base.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        val item = HistoryItem(id, id, fileName, System.currentTimeMillis())
        items.add(0, item)
        saveIndex(ctx, items)
        return item
    }

    fun loadBitmap(ctx: Context, item: HistoryItem): Bitmap? =
        BitmapFactory.decodeFile(File(dir(ctx), item.fileName).absolutePath)

    fun file(ctx: Context, item: HistoryItem): File = File(dir(ctx), item.fileName)

    fun rename(ctx: Context, item: HistoryItem, newName: String) {
        val items = list(ctx)
        items.firstOrNull { it.id == item.id }?.name = newName
        saveIndex(ctx, items)
    }

    fun delete(ctx: Context, item: HistoryItem) {
        File(dir(ctx), item.fileName).delete()
        val items = list(ctx)
        items.removeAll { it.id == item.id }
        saveIndex(ctx, items)
    }
}
