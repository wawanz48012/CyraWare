package id.cyrascan.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

data class DpiPreset(val label: String, val dpi: Int, val risky: Boolean)

object DpiPresets {
    val all = listOf(
        DpiPreset("Micro", 100, true),
        DpiPreset("Low", 150, false),
        DpiPreset("Normal", 200, false),
        DpiPreset("High", 300, false),
        DpiPreset("Mega", 400, true)
    )
    fun a4Pixels(dpi: Int): Pair<Int, Int> {
        val w = (210.0 / 25.4 * dpi).toInt()
        val h = (297.0 / 25.4 * dpi).toInt()
        return w to h
    }
}

object PdfTools {

    fun fitOnA4(image: Bitmap, dpi: Int): Bitmap {
        var (pw, ph) = DpiPresets.a4Pixels(dpi)
        if (image.width > image.height) {
            val t = pw; pw = ph; ph = t
        }
        val scale = min(pw.toFloat() / image.width, ph.toFloat() / image.height)
        val nw = (image.width * scale).toInt().coerceAtLeast(1)
        val nh = (image.height * scale).toInt().coerceAtLeast(1)
        val page = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(page)
        canvas.drawColor(Color.WHITE)
        val scaled = Bitmap.createScaledBitmap(image, nw, nh, true)
        canvas.drawBitmap(scaled, (pw - nw) / 2f, (ph - nh) / 2f, Paint(Paint.FILTER_BITMAP_FLAG))
        return page
    }

    fun createPdf(images: List<Bitmap>, dpi: Int, outFile: File) {
        val doc = PdfDocument()
        val (aw, ah) = DpiPresets.a4Pixels(dpi)
        for (img in images) {
            val pageBmp = fitOnA4(img, dpi)
            val pw = if (img.width > img.height) ah else aw
            val ph = if (img.width > img.height) aw else ah
            val info = PdfDocument.PageInfo.Builder(pw, ph, 1).create()
            val page = doc.startPage(info)
            page.canvas.drawBitmap(pageBmp, null, RectF(0f, 0f, pw.toFloat(), ph.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
            doc.finishPage(page)
        }
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
    }

    fun splitPdf(ctx: Context, source: File, baseName: String): List<File> {
        PDFBoxResourceLoader.init(ctx)
        val results = mutableListOf<File>()
        PDDocument.load(source).use { doc ->
            for (i in 0 until doc.numberOfPages) {
                val single = PDDocument()
                single.importPage(doc.getPage(i))
                val out = File(ctx.cacheDir, "${baseName}_halaman${i + 1}.pdf")
                single.save(out)
                single.close()
                results.add(out)
            }
        }
        return results
    }

    fun mergePdfs(ctx: Context, sources: List<File>, outFile: File) {
        PDFBoxResourceLoader.init(ctx)
        val merged = PDDocument()
        for (src in sources) {
            PDDocument.load(src).use { doc ->
                for (i in 0 until doc.numberOfPages) {
                    merged.importPage(doc.getPage(i))
                }
            }
        }
        merged.save(outFile)
        merged.close()
    }

    fun resizePdf(ctx: Context, source: File, dpi: Int, outFile: File) {
        val pfd = ParcelFileDescriptor.open(source, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)
        val images = mutableListOf<Bitmap>()
        for (i in 0 until renderer.pageCount) {
            val page = renderer.openPage(i)
            val scale = dpi / 72f
            val bmp = Bitmap.createBitmap((page.width * scale).toInt(), (page.height * scale).toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
            page.close()
            images.add(bmp)
        }
        renderer.close()
        pfd.close()
        createPdf(images, dpi, outFile)
    }

    fun resizeImage(image: Bitmap, dpi: Int): Bitmap = fitOnA4(image, dpi)

    fun copyUriToFile(ctx: Context, uri: Uri, outFile: File): File {
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { input.copyTo(it) }
        }
        return outFile
    }
}
