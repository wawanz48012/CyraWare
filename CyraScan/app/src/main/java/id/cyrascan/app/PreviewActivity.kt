package id.cyrascan.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PreviewActivity : AppCompatActivity() {

    private lateinit var base: Bitmap
    private var current: Bitmap? = null
    private var mode = ScanMode.CLEAR
    private var historyItem: HistoryItem? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preview)
        val path = intent.getStringExtra("path") ?: run { finish(); return }
        base = BitmapFactory.decodeFile(path) ?: run { finish(); return }
        val historyId = intent.getStringExtra("historyId")
        if (historyId != null) {
            historyItem = HistoryStore.list(this).firstOrNull { it.id == historyId }
        }

        findViewById<Button>(R.id.btnModeOriginal).setOnClickListener { setMode(ScanMode.ORIGINAL) }
        findViewById<Button>(R.id.btnModeClear).setOnClickListener { setMode(ScanMode.CLEAR) }
        findViewById<Button>(R.id.btnModeGray).setOnClickListener { setMode(ScanMode.GRAYSCALE) }
        findViewById<Button>(R.id.btnModeFoto).setOnClickListener { setMode(ScanMode.FOTOCOPY) }
        findViewById<Button>(R.id.btnRotate).setOnClickListener {
            base = ScanEngine.rotate90(base, true)
            setMode(mode)
        }
        findViewById<Button>(R.id.btnSave).setOnClickListener {
            lifecycleScope.launch {
                val item = withContext(Dispatchers.IO) { HistoryStore.add(this@PreviewActivity, base) }
                historyItem = item
                Toast.makeText(this@PreviewActivity, "Tersimpan di history: ${item.name}", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.btnExport).setOnClickListener { showExportDialog() }
        setMode(mode)
    }

    private fun setMode(m: ScanMode) {
        mode = m
        lifecycleScope.launch {
            val result = withContext(Dispatchers.Default) { ScanEngine.applyMode(base, m) }
            current = result
            findViewById<ImageView>(R.id.imgPreview).setImageBitmap(result)
        }
    }

    private fun showExportDialog() {
        val bmp = current ?: return
        AlertDialog.Builder(this)
            .setTitle("Ekspor ke Downloads")
            .setItems(arrayOf("JPG", "PNG")) { _, which ->
                val png = which == 1
                val name = historyItem?.name ?: "CyraScan_${System.currentTimeMillis()}"
                lifecycleScope.launch {
                    val saved = withContext(Dispatchers.IO) { Downloads.saveBitmap(this@PreviewActivity, bmp, name, png) }
                    Toast.makeText(this@PreviewActivity, "Tersimpan: Downloads/$saved", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }
}
