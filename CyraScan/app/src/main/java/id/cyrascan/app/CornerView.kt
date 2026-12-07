package id.cyrascan.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class CornerView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    var bitmap: Bitmap? = null
    val corners = Array(4) { PointF() }
    private var dragIndex = -1
    private val imgRect = RectF()
    private val linePaint = Paint().apply { color = Color.GREEN; strokeWidth = 5f; style = Paint.Style.STROKE }
    private val dotPaint = Paint().apply { color = Color.GREEN; style = Paint.Style.FILL }
    private val dotBorder = Paint().apply { color = Color.WHITE; strokeWidth = 4f; style = Paint.Style.STROKE }

    fun setImage(bmp: Bitmap, initial: Array<PointF>?) {
        bitmap = bmp
        post {
            computeRect()
            if (initial != null) {
                for (i in 0..3) corners[i].set(toView(initial[i]))
            } else {
                val insetX = imgRect.width() * 0.08f
                val insetY = imgRect.height() * 0.08f
                corners[0].set(imgRect.left + insetX, imgRect.top + insetY)
                corners[1].set(imgRect.right - insetX, imgRect.top + insetY)
                corners[2].set(imgRect.right - insetX, imgRect.bottom - insetY)
                corners[3].set(imgRect.left + insetX, imgRect.bottom - insetY)
            }
            invalidate()
        }
    }

    private fun computeRect() {
        val bmp = bitmap ?: return
        val scale = minOf(width.toFloat() / bmp.width, height.toFloat() / bmp.height)
        val w = bmp.width * scale
        val h = bmp.height * scale
        imgRect.set((width - w) / 2f, (height - h) / 2f, (width + w) / 2f, (height + h) / 2f)
    }

    private fun toView(p: PointF): PointF {
        val bmp = bitmap ?: return p
        val sx = imgRect.width() / bmp.width
        val sy = imgRect.height() / bmp.height
        return PointF(imgRect.left + p.x * sx, imgRect.top + p.y * sy)
    }

    fun imageCorners(): Array<PointF> {
        val bmp = bitmap ?: return corners
        val sx = bmp.width / imgRect.width()
        val sy = bmp.height / imgRect.height()
        return Array(4) { i -> PointF((corners[i].x - imgRect.left) * sx, (corners[i].y - imgRect.top) * sy) }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bmp = bitmap ?: return
        computeRect()
        canvas.drawBitmap(bmp, null, imgRect, null)
        for (i in 0..3) {
            val a = corners[i]
            val b = corners[(i + 1) % 4]
            canvas.drawLine(a.x, a.y, b.x, b.y, linePaint)
        }
        for (p in corners) {
            canvas.drawCircle(p.x, p.y, 26f, dotPaint)
            canvas.drawCircle(p.x, p.y, 26f, dotBorder)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                dragIndex = corners.indices.minByOrNull { hypot(corners[it].x - event.x, corners[it].y - event.y) } ?: -1
                if (dragIndex >= 0 && hypot(corners[dragIndex].x - event.x, corners[dragIndex].y - event.y) > 90f) dragIndex = -1
            }
            MotionEvent.ACTION_MOVE -> {
                if (dragIndex >= 0) {
                    corners[dragIndex].set(event.x.coerceIn(imgRect.left, imgRect.right), event.y.coerceIn(imgRect.top, imgRect.bottom))
                    invalidate()
                }
            }
            MotionEvent.ACTION_UP -> dragIndex = -1
        }
        return true
    }
}
