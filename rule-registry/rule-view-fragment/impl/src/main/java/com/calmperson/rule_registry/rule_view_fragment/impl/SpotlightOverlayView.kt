package com.calmperson.rule_registry.rule_view_fragment.impl

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt

class SpotlightOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColorFromAttr(com.google.android.material.R.attr.scrimBackground)
    }

    private val transparentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.TRANSPARENT
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        pathEffect = CornerPathEffect(8f)
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val targetPath = Path()
    private val targetRect = RectF()

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    fun setTarget(left: Int, top: Int, right: Int, bottom: Int, cornerRadius: Float) {
        transparentPaint.pathEffect = CornerPathEffect(cornerRadius)

        val location = IntArray(2)
        getLocationOnScreen(location)

        val localMatrix = Matrix()
        localMatrix.postTranslate(-location[0].toFloat(), -location[1].toFloat())

        targetRect.set(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
        localMatrix.mapRect(targetRect)

        targetPath.rewind()
        targetPath.addRect(targetRect, Path.Direction.CW)
        targetPath.close()

        invalidate()
    }

    fun setTarget(screenPoints: FloatArray, cornerRadius: Float) {
        transparentPaint.pathEffect = CornerPathEffect(cornerRadius)

        val location = IntArray(2)
        getLocationOnScreen(location)

        val localMatrix = Matrix()
        localMatrix.postTranslate(-location[0].toFloat(), -location[1].toFloat())

        val localPoints = screenPoints.copyOf()
        localMatrix.mapPoints(localPoints)

        targetPath.rewind()
        val size = localPoints.size
        if (size == 0 || size % 2 != 0) return
        targetPath.moveTo(localPoints[0], localPoints[1])

        var i = 2
        while (i < size - 1) {
            targetPath.lineTo(localPoints[i], localPoints[i + 1])
            i += 2
        }
        targetPath.close()

        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)
        canvas.drawPath(targetPath, transparentPaint)
    }

    @ColorInt
    private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
    }

}