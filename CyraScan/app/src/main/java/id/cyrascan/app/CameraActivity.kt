package id.cyrascan.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.io.File

class CameraActivity : AppCompatActivity() {

    private var imageCapture: ImageCapture? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)
        val previewView = findViewById<PreviewView>(R.id.previewView)
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val surfaceProvider = previewView.getSurfaceProvider()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(surfaceProvider) }
            val capture = ImageCapture.Builder().build()
            imageCapture = capture
            provider.unbindAll()
            provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
        }, ContextCompat.getMainExecutor(this))

        findViewById<Button>(R.id.btnCapture).setOnClickListener {
            val capture = imageCapture ?: return@setOnClickListener
            val out = File(cacheDir, "source.jpg")
            val options = ImageCapture.OutputFileOptions.Builder(out).build()
            capture.takePicture(options, ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    startActivity(Intent(this@CameraActivity, CornerActivity::class.java).putExtra("path", out.absolutePath))
                }
                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(this@CameraActivity, "Gagal jepret: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}
