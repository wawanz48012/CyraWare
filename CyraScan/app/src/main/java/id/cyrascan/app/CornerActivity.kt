package id.cyrascan.app

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.PointF
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.opencv.core.Point
import java.io.File
import java.io.FileOutputStream

class CornerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_corner)
        val path = intent.getStringExtra("path") ?: run { finish(); return }
        val bitmap = BitmapFactory.decodeFile(path) ?: run {
            Toast.makeText(this, "Gambar tidak bisa dibaca", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val cornerView = findViewById<CornerView>(R.id.cornerView)
        lifecycleScope.launch {
            val detected = withContext(Dispatchers.Default) { ScanEngine.detectCorners(bitmap) }
            val initial = detected?.map { PointF(it.x.toFloat(), it.y.toFloat()) }?.toTypedArray()
            cornerView.setImage(bitmap, initial)
            if (detected == null) {
                Toast.makeText(this@CornerActivity, "Sudut otomatis tidak ketemu, geser manual ya", Toast.LENGTH_LONG).show()
            }
        }
        findViewById<Button>(R.id.btnConfirm).setOnClickListener {
            val pts = cornerView.imageCorners().map { Point(it.x.toDouble(), it.y.toDouble()) }.toTypedArray()
            lifecycleScope.launch {
                val warped = withContext(Dispatchers.Default) { ScanEngine.warp(bitmap, pts) }
                val out = File(cacheDir, "base.jpg")
                withContext(Dispatchers.IO) {
                    FileOutputStream(out).use { warped.compress(android.graphics.Bitmap.CompressFormat.JPEG, 95, it) }
                }
                startActivity(Intent(this@CornerActivity, PreviewActivity::class.java).putExtra("path", out.absolutePath))
            }
        }
    }
}
