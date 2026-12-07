package id.cyrascan.app

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MergeActivity : AppCompatActivity() {

    private data class Entry(val label: String, val file: File)

    private val entries = mutableListOf<Entry>()
    private lateinit var adapter: ArrayAdapter<String>
    private var selected = -1

    private val pickPdfs = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        for (uri in uris) {
            val tmp = File(cacheDir, "pdf_${System.nanoTime()}.pdf")
            PdfTools.copyUriToFile(this, uri, tmp)
            entries.add(Entry(uri.lastPathSegment ?: tmp.name, tmp))
        }
        refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_tool)
        findViewById<TextView>(R.id.txtTitle).text = "Gabung PDF"
        findViewById<TextView>(R.id.txtInfo).text = "Semua halaman tiap PDF ikut. Urutan daftar = urutan isi."
        findViewById<Button>(R.id.btnAddHistory).visibility = View.GONE
        findViewById<Button>(R.id.btnPreset).visibility = View.GONE
        val list = findViewById<ListView>(R.id.listItems)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        list.adapter = adapter
        list.setOnItemClickListener { _, _, pos, _ -> selected = pos }
        findViewById<Button>(R.id.btnAdd).setOnClickListener { pickPdfs.launch("application/pdf") }
        findViewById<Button>(R.id.btnUp).setOnClickListener { move(-1) }
        findViewById<Button>(R.id.btnDown).setOnClickListener { move(1) }
        findViewById<Button>(R.id.btnRemove).setOnClickListener {
            if (selected in entries.indices) { entries.removeAt(selected); selected = -1; refresh() }
        }
        findViewById<Button>(R.id.btnRun).setOnClickListener { runMerge() }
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

    private fun runMerge() {
        if (entries.size < 2) {
            Toast.makeText(this, "Pilih minimal 2 PDF", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val out = File(cacheDir, "CyraScan_Gabungan_${System.currentTimeMillis()}.pdf")
            withContext(Dispatchers.IO) { PdfTools.mergePdfs(this@MergeActivity, entries.map { it.file }, out) }
            val saved = withContext(Dispatchers.IO) { Downloads.saveFile(this@MergeActivity, out, out.name, "application/pdf") }
            Toast.makeText(this@MergeActivity, "Tersimpan: Downloads/$saved", Toast.LENGTH_LONG).show()
        }
    }
}
