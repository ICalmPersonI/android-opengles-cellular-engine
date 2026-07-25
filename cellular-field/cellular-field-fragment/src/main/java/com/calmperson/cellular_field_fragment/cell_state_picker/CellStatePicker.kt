package com.calmperson.cellular_field_fragment.cell_state_picker

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.SoundEffectConstants
import android.view.View
import androidx.core.graphics.ColorUtils
import com.calmperson.resources.R
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable.Companion.STATES_NUMBER
import androidx.core.graphics.withClip
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable

class CellStatePicker @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    companion object {
        private const val ROWS = 3
        private val COLUMNS: Int = STATES_NUMBER / ROWS
    }

    private var rippleColor: Int = Color.DKGRAY
    private val gap = context.resources.getDimensionPixelSize(com.calmperson.cellular_field_fragment.R.dimen.cell_state_picker_item_gap)
    private val itemHeight = context.resources.getDimensionPixelSize(R.dimen.clickable_item_default_size)
    private val itemWidth = context.resources.getDimensionPixelSize(R.dimen.clickable_item_default_size)

    private val items = Array(STATES_NUMBER) { index ->
        val column = index / ROWS
        val row = index % ROWS

        val y = row * itemHeight
        val x = column * itemWidth

        CellStatePickerItem(
            id = index,
            color = Color.TRANSPARENT,
            bounds = CellStatePickerItemBounds(
                left = x,
                top = y,
                right = x + itemWidth,
                bottom = y + itemHeight
            )
        )
    }
    private val rect = Rect()
    private val paint = Paint().apply {
        isAntiAlias = true
    }

    private val font = context.resources.getFont(R.font.jost_medium)
    private val fontSize = context.resources.getDimension(R.dimen.text_title_large)

    private var onItemClickListener: (id: Int, color: Int) -> Unit = { _, _ -> }
    private var pressedItemIndex: Int? = null
    private var rippleAnimator: ValueAnimator? = null

    init {
        isClickable = false
        isFocusable = false

        isSoundEffectsEnabled = true
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val typedValue = TypedValue()
        context.theme.resolveAttribute(android.R.attr.colorControlHighlight, typedValue, true)
        rippleColor = typedValue.data
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val desiredWidth = itemWidth * COLUMNS
        val finalWidth = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredWidth, widthSize)
            MeasureSpec.UNSPECIFIED -> desiredWidth
            else -> desiredWidth
        }


        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredHeight = itemHeight * ROWS
        val finalHeight = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(desiredHeight, heightSize)
            MeasureSpec.UNSPECIFIED -> desiredHeight
            else -> desiredHeight
        }

        setMeasuredDimension(finalWidth, finalHeight)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (row in 0 until ROWS) {
            for (column in 0 until COLUMNS) {
                val index = column * ROWS + row
                val item = items[index]
                val bounds = item.bounds

                rect.set(bounds.left + gap, bounds.top + gap, bounds.right - gap, bounds.bottom - gap)

                paint.color = item.color
                canvas.drawRect(rect, paint)

                canvas.drawText(item)

                if (item.rippleProgress != 0f) {
                    paint.color = rippleColor

                    canvas.withClip(rect) {
                        val radius = itemWidth * item.rippleProgress
                        canvas.drawCircle(
                            bounds.getCenterX(),
                            bounds.getCenterY(),
                            radius,
                            paint
                        )
                    }

                }
            }
        }

    }


    private fun Canvas.drawText(item: CellStatePickerItem) {
        val isDark = ColorUtils.calculateLuminance(item.color) < 0.5
        val textColor = if (!isDark || item.color == Color.TRANSPARENT) Color.BLACK else Color.WHITE
        paint.color = textColor
        paint.typeface = font
        paint.textSize = fontSize

        val text = item.id.toString()
        val centerX = rect.left + rect.width() / 2f
        val centerY = rect.top + rect.height() / 2f

        val textWidth = paint.measureText(text)

        val fm = paint.fontMetrics

        val x = centerX - textWidth / 2f
        val y = centerY - (fm.ascent + fm.descent) / 2f

        drawText(text, x, y, paint)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val currentIndex = findItemAt(event.x, event.y)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                if (currentIndex == null) return true
                val item = items[currentIndex]
                startRippleAnimation(item)
                pressedItemIndex = currentIndex
            }

            MotionEvent.ACTION_UP -> {
                if (pressedItemIndex == null) return true
                performClick()
                resetRippleState()
                pressedItemIndex = null
            }

            else -> {
                resetRippleState()
                pressedItemIndex = null
            }
        }

        return true
    }

    override fun performClick(): Boolean {
        super.performClick()

        val currentIndex = pressedItemIndex ?: return false

        val item = items[currentIndex]
        onItemClickListener.invoke(item.id, item.color)
        finishRippleAnimation(item)

        playSoundEffect(SoundEffectConstants.CLICK)

        return true
    }

    private fun startRippleAnimation(item: CellStatePickerItem) {
        rippleAnimator?.cancel()

        rippleAnimator = ValueAnimator.ofFloat(item.rippleProgress, 1f).apply {
            duration = 200
            addUpdateListener {
                item.rippleProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun finishRippleAnimation(item: CellStatePickerItem) {
        rippleAnimator?.cancel()

        rippleAnimator = ValueAnimator.ofFloat(item.rippleProgress, 0f).apply {
            duration = 150
            addUpdateListener {
                item.rippleProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun resetRippleState() {
        rippleAnimator?.apply {
            removeAllUpdateListeners()
            cancel()
        }
        rippleAnimator = null
        items.forEach { it.rippleProgress = 0f }
        invalidate()
    }


    private fun findItemAt(x: Float, y: Float): Int? {
        val col = (x / itemWidth).toInt()
        val row = (y / itemHeight).toInt()

        val index = col * ROWS + row

        if (index !in 0 until STATES_NUMBER) return null

        return index
    }

    fun setOnItemClickListener(listener: (id: Int, color: Int) -> Unit) {
        onItemClickListener = listener
    }

    fun update(table: CellStateColorTable) {
        val colors = table.getAsArgb()
        for (i in 0 until colors.size) {
            this.items[i] = this.items[i].copy(id = i, color = colors[i])
        }
        invalidate()
    }

}