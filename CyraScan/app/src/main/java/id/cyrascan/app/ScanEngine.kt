package id.cyrascan.app

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

enum class ScanMode { ORIGINAL, CLEAR, GRAYSCALE, FOTOCOPY }

object ScanEngine {

    fun detectCorners(bitmap: Bitmap): Array<Point>? {
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)
        val scale = 800.0 / max(mat.cols(), mat.rows())
        val small = Mat()
        Imgproc.resize(mat, small, Size(mat.cols() * scale, mat.rows() * scale))
        val gray = Mat()
        Imgproc.cvtColor(small, gray, Imgproc.COLOR_BGR2GRAY)
        Imgproc.GaussianBlur(gray, gray, Size(5.0, 5.0), 0.0)
        val edges = Mat()
        Imgproc.Canny(gray, edges, 50.0, 150.0)
        val kernel = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(5.0, 5.0))
        Imgproc.dilate(edges, edges, kernel)
        val contours = mutableListOf<MatOfPoint>()
        Imgproc.findContours(edges, contours, Mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)
        contours.sortByDescending { Imgproc.contourArea(it) }
        var result: Array<Point>? = null
        for (c in contours.take(5)) {
            val peri = Imgproc.arcLength(MatOfPoint2f(*c.toArray()), true)
            val approx = MatOfPoint2f()
            Imgproc.approxPolyDP(MatOfPoint2f(*c.toArray()), approx, 0.02 * peri, true)
            if (approx.rows() == 4) {
                val pts = approx.toArray().map { Point(it.x / scale, it.y / scale) }.toTypedArray()
                result = orderCorners(pts)
                break
            }
        }
        mat.release(); small.release(); gray.release(); edges.release()
        return result
    }

    fun orderCorners(pts: Array<Point>): Array<Point> {
        val bySum = pts.sortedBy { it.x + it.y }
        val byDiff = pts.sortedBy { it.y - it.x }
        return arrayOf(bySum.first(), byDiff.first(), bySum.last(), byDiff.last())
    }

    fun warp(bitmap: Bitmap, corners: Array<Point>): Bitmap {
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)
        val w = max(dist(corners[0], corners[1]), dist(corners[3], corners[2])).toInt().coerceAtLeast(1)
        val h = max(dist(corners[0], corners[3]), dist(corners[1], corners[2])).toInt().coerceAtLeast(1)
        val src = MatOfPoint2f(*corners)
        val dst = MatOfPoint2f(Point(0.0, 0.0), Point(w - 1.0, 0.0), Point(w - 1.0, h - 1.0), Point(0.0, h - 1.0))
        val m = Imgproc.getPerspectiveTransform(src, dst)
        val out = Mat()
        Imgproc.warpPerspective(mat, out, m, Size(w.toDouble(), h.toDouble()))
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(out, bmp)
        mat.release(); out.release()
        return bmp
    }

    fun applyMode(base: Bitmap, mode: ScanMode): Bitmap {
        if (mode == ScanMode.ORIGINAL) return base
        val mat = Mat()
        Utils.bitmapToMat(base, mat)
        val clear = clearShadow(mat)
        val result: Mat = when (mode) {
            ScanMode.CLEAR -> clear
            ScanMode.GRAYSCALE -> {
                val g = Mat()
                Imgproc.cvtColor(clear, g, Imgproc.COLOR_BGR2GRAY)
                clear.release()
                g
            }
            ScanMode.FOTOCOPY -> {
                val g = Mat()
                Imgproc.cvtColor(clear, g, Imgproc.COLOR_BGR2GRAY)
                clear.release()
                val bw = Mat()
                Imgproc.adaptiveThreshold(g, bw, 255.0, Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C, Imgproc.THRESH_BINARY, 51, 15.0)
                g.release()
                bw
            }
            ScanMode.ORIGINAL -> clear
        }
        val bmp = Bitmap.createBitmap(result.cols(), result.rows(), Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(result, bmp)
        mat.release(); result.release()
        return bmp
    }

    private fun clearShadow(mat: Mat): Mat {
        val lab = Mat()
        Imgproc.cvtColor(mat, lab, Imgproc.COLOR_BGR2Lab)
        val channels = mutableListOf<Mat>()
        Core.split(lab, channels)
        val l = channels[0]
        val bg = Mat()
        Imgproc.GaussianBlur(l, bg, Size(0.0, 0.0), 25.0)
        val lf = Mat()
        val bgf = Mat()
        l.convertTo(lf, CvType.CV_32F)
        bg.convertTo(bgf, CvType.CV_32F)
        val div = Mat()
        Core.divide(lf, bgf, div, 255.0)
        val lNew = Mat()
        div.convertTo(lNew, CvType.CV_8U)
        channels[0].release()
        channels[0] = lNew
        val merged = Mat()
        Core.merge(channels, merged)
        val out = Mat()
        Imgproc.cvtColor(merged, out, Imgproc.COLOR_Lab2BGR)
        lab.release(); bg.release(); lf.release(); bgf.release(); div.release(); merged.release()
        channels.forEach { it.release() }
        return out
    }

    fun rotate90(bitmap: Bitmap, clockwise: Boolean): Bitmap {
        val m = android.graphics.Matrix()
        m.postRotate(if (clockwise) 90f else -90f)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
    }

    private fun dist(a: Point, b: Point): Double {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return sqrt(dx * dx + dy * dy)
    }
}
