package id.cyrascan.app

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream

object Downloads {

    fun saveBitmap(ctx: Context, bitmap: Bitmap, name: String, png: Boolean): String {
        val ext = if (png) "png" else "jpg"
        val mime = if (png) "image/png" else "image/jpeg"
        val format = if (png) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        write(ctx, "$name.$ext", mime) { bitmap.compress(format, 92, it) }
        return "$name.$ext"
    }

    fun saveFile(ctx: Context, source: File, name: String, mime: String): String {
        write(ctx, name, mime) { out -> FileInputStream(source).use { it.copyTo(out) } }
        return name
    }

    private fun write(ctx: Context, fileName: String, mime: String, block: (OutputStream) -> Unit) {
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Gagal membuat file di Downloads")
            ctx.contentResolver.openOutputStream(uri)?.use(block)
        } else {
            @Suppress("DEPRECATION")
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            dir.mkdirs()
            File(dir, fileName).outputStream().use(block)
        }
    }
}
