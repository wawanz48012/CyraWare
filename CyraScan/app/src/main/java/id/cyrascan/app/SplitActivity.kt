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

class SplitActivity : AppCompatActivity() {

    private var source: File? = null
    private var sourceName: String = "dokumen"

    private val pickPdf = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val tmp = File(cacheDir, "split_source.pdf")
            PdfTools.copyUriToFile(this, uri, tmp)
            source = tmp
            sourceName = (uri.lastPathSegment ?: "dokumen").substringBeforeLast(".")
            findViewById<TextView>(R.id.txtInfo).text = "File: $sourceName.pdf — semua halaman akan dipecah jadi file per halaman."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_tool)
        findViewById<TextView>(R.id.txtTitle).text = "Split PDF per Halaman"
        findViewById<TextView>(R.id.txtInfo).text = "Pilih satu PDF, semua halamannya jadi file sendiri-sendiri di Downloads."
        findViewById<ListView>(R.id.listItems).visibility = View.GONE
        findViewById<Button>(R.id.btnUp).visibility = View.GONE
        findViewById<Button>(R.id.btnDown).visibility = View.GONE
        findViewById<Button>(R.id.btnRemove).visibility = View.GONE
        findViewById<Button>(R.id.btnAddHistory).visibility = View.GONE
        findViewById<Button>(R.id.btnPreset).visibility = View.GONE
        findViewById<Button>(R.id.btnAdd).setOnClickListener { pickPdf.launch("application/pdf") }
        findViewById<Button>(R.id.btnRun).setOnClickListener { runSplit() }
    }

    private fun runSplit() {
        val src = source ?: run {
            Toast.makeText(this, "Pilih PDF dulu", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val parts = withContext(Dispatchers.IO) { PdfTools.splitPdf(this@SplitActivity, src, sourceName) }
            withContext(Dispatchers.IO) {
                for (part in parts) Downloads.saveFile(this@SplitActivity, part, part.name, "application/pdf")
            }
            Toast.makeText(this@SplitActivity, "${parts.size} file halaman tersimpan di Downloads", Toast.LENGTH_LONG).show()
        }
    }
}
