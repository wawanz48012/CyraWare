package id.cyrascan.app

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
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

class ResizeActivity : AppCompatActivity() {

    private var source: File? = null
    private var sourceName: String = "file"
    private var isPdf = false
    private var preset = DpiPresets.all[2]

    private val pickFile = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val name = uri.lastPathSegment ?: "file"
            isPdf = name.lowercase().endsWith(".pdf")
            sourceName = name.substringBeforeLast(".")
            val tmp = File(cacheDir, "resize_source." + if (isPdf) "pdf" else "jpg")
            PdfTools.copyUriToFile(this, uri, tmp)
            source = tmp
            findViewById<TextView>(R.id.txtInfo).text = "File: $name"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_tool)
        findViewById<TextView>(R.id.txtTitle).text = "Resize DPI"
        findViewById<TextView>(R.id.txtInfo).text = "Satu file sekali proses. Hasilnya file baru di Downloads, aslinya tidak disentuh."
        findViewById<ListView>(R.id.listItems).visibility = View.GONE
        findViewById<Button>(R.id.btnUp).visibility = View.GONE
        findViewById<Button>(R.id.btnDown).visibility = View.GONE
        findViewById<Button>(R.id.btnRemove).visibility = View.GONE
        findViewById<Button>(R.id.btnAddHistory).visibility = View.GONE
        findViewById<Button>(R.id.btnAdd).setOnClickListener { pickFile.launch("*/*") }
        findViewById<Button>(R.id.btnPreset).setOnClickListener { showPresetPicker() }
        findViewById<Button>(R.id.btnRun).setOnClickListener { runResize() }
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

    private fun runResize() {
        val src = source ?: run {
            Toast.makeText(this, "Pilih file dulu", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val saved = withContext(Dispatchers.Default) {
                if (isPdf) {
                    val out = File(cacheDir, "${sourceName}_${preset.label}.pdf")
                    PdfTools.resizePdf(this@ResizeActivity, src, preset.dpi, out)
                    Downloads.saveFile(this@ResizeActivity, out, out.name, "application/pdf")
                } else {
                    val bmp = BitmapFactory.decodeFile(src.absolutePath)
                    val resized = PdfTools.resizeImage(bmp, preset.dpi)
                    Downloads.saveBitmap(this@ResizeActivity, resized, "${sourceName}_${preset.label}", false)
                }
            }
            Toast.makeText(this@ResizeActivity, "Tersimpan: Downloads/$saved", Toast.LENGTH_LONG).show()
        }
    }
}
