package id.cyrascan.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class DocMgmtActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_docmgmt)
        findViewById<Button>(R.id.btnCreatePdf).setOnClickListener { startActivity(Intent(this, CreatePdfActivity::class.java)) }
        findViewById<Button>(R.id.btnSplit).setOnClickListener { startActivity(Intent(this, SplitActivity::class.java)) }
        findViewById<Button>(R.id.btnMerge).setOnClickListener { startActivity(Intent(this, MergeActivity::class.java)) }
        findViewById<Button>(R.id.btnResize).setOnClickListener { startActivity(Intent(this, ResizeActivity::class.java)) }
    }
}
