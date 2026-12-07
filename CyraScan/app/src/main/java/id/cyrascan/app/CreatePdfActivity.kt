package id.cyrascan.app

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class CreatePdfActivity : AppCompatActivity() {

    private data class Entry(val label: String, val file: File)

    private val entries = mutableListOf<Entry>()
    private lateinit var adapter: ArrayAdapter<String>
    private var selected = -1
    private var preset = DpiPresets.all[2]

    private val pickImages = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        for (uri in uris) {
            val tmp = File(cacheDir, "img_${System.nanoTime()}.jpg")
            PdfTools.copyUriToFile(this, uri, tmp)
            entries.add(Entry(uri.lastPathSegment ?: tmp.name, tmp))
        }
        refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_tool)
        findViewById<TextView>(R.id.txtTitle).text = "Buat PDF dari Gambar"
        findViewById<TextView>(R.id.txtInfo).text = "Urutan daftar = urutan halaman. Tiap gambar di-fit ke A4."
        val list = findViewById<ListView>(R.id.listItems)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        list.adapter = adapter
        list.setOnItemClickListener { _, _, pos, _ -> selected = pos }
        findViewById<Button>(R.id.btnAdd).setOnClickListener { pickImages.launch("image/*") }
        findViewById<Button>(R.id.btnAddHistory).setOnClickListener { showHistoryPicker() }
        findViewById<Button>(R.id.btnUp).setOnClickListener { move(-1) }
        findViewById<Button>(R.id.btnDown).setOnClickListener { move(1) }
        findViewById<Button>(R.id.btnRemove).setOnClickListener {
            if (selected in entries.indices) { entries.removeAt(selected); selected = -1; refresh() }
        }
        findViewById<Button>(R.id.btnPreset).setOnClickListener { showPresetPicker() }
        findViewById<Button>(R.id.btnRun).setOnClickListener { runCreate() }
    }

    private fun refresh() {
        adapter.clear()
        adapter.addAll(entries.mapIndexed { i, e -> "${i + 1}. ${e.label}" })
        adapter.notifyDataSetChanged()
    }

    private fun move(dir: Int) {
        val target = selected + dir
        if (selected in entries.indices && target in entries.indices) {
            val tmp = entries[selected]
            entries[selected] = entries[target]
            entries[target] = tmp
            selected = target
            refresh()
        }
    }

    private fun showHistoryPicker() {
        val items = HistoryStore.list(this)
        if (items.isEmpty()) {
            Toast.makeText(this, "History kosong", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Pilih dari History")
            .setItems(items.map { it.name }.toTypedArray()) { _, which ->
                val item = items[which]
                entries.add(Entry(item.name, HistoryStore.file(this, item)))
                refresh()
            }
            .show()
    }

    private fun showPresetPicker() {
        AlertDialog.Builder(this)
            .setTitle("Preset DPI")
            .setItems(DpiPresets.all.map { "${it.label} ${it.dpi} dpi" + if (it.risky) " (beresiko)" else "" }.toTypedArray()) { _, which ->
                preset = DpiPresets.all[which]
                findViewById<Button>(R.id.btnPreset).text = "Preset DPI: ${preset.label} ${preset.dpi}"
            }
            .show()
    }

    private fun runCreate() {
        if (entries.isEmpty()) {
            Toast.makeText(this, "Tambah gambar dulu", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val out = File(cacheDir, "CyraScan_PDF_${System.currentTimeMillis()}.pdf")
            withContext(Dispatchers.Default) {
                val bitmaps = entries.mapNotNull { BitmapFactory.decodeFile(it.file.absolutePath) }
                PdfTools.createPdf(bitmaps, preset.dpi, out)
            }
            val saved = withContext(Dispatchers.IO) { Downloads.saveFile(this@CreatePdfActivity, out, out.name, "application/pdf") }
            Toast.makeText(this@CreatePdfActivity, "Tersimpan: Downloads/$saved", Toast.LENGTH_LONG).show()
        }
    }
}
