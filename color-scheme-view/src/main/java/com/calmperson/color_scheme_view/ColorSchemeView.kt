package com.calmperson.color_scheme_view

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.os.Bundle
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.SoundEffectConstants
import android.view.View
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import com.calmperson.resources.R
import androidx.core.graphics.withClip
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.calmperson.resources.utils.Utils.getColorFromAttr

class ColorSchemeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        private const val ROWS = 3
    }

    private val accessibilityHelper = CellStatePickerAccessibilityHelper()

    private val rippleColor: Int = context.getColorFromAttr(android.R.attr.colorControlHighlight)
    private val gap = context.resources.getDimensionPixelSize(R.dimen.spacing_3xs)
    private val itemHeight = context.resources.getDimensionPixelSize(R.dimen.clickable_item_default_size)
    private val itemWidth = context.resources.getDimensionPixelSize(R.dimen.clickable_item_default_size)

    private var columns = 0
    private var items = emptyArray<ColorSchemeViewItem>()
    private val rect = Rect()
    private val paint = Paint().apply {
        isAntiAlias = true
    }

    private val font = ResourcesCompat.getFont(context, R.font.jost_medium)
    private val fontSize = context.resources.getDimension(R.dimen.text_title_large)

    private var onItemClickListener: (id: Int, color: Int) -> Unit = { _, _ -> }
    private var pressedItemIndex: Int? = null
    private var rippleAnimator: ValueAnimator? = null

    init {
        isClickable = false
        isFocusable = false

        isSoundEffectsEnabled = true
        setPadding(gap, gap, gap, gap)

        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        ViewCompat.setAccessibilityDelegate(this, accessibilityHelper)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = paddingLeft + paddingRight + (columns * itemWidth)
        val desiredHeight = paddingTop + paddingBottom + (ROWS * itemHeight)

        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val finalWidth = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredWidth, widthSize)
            MeasureSpec.UNSPECIFIED -> desiredWidth
            else -> desiredWidth
        }


        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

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

        canvas.save()
        canvas.translate(paddingLeft.toFloat(), paddingTop.toFloat())

        for (row in 0 until ROWS) {
            for (column in 0 until columns) {
                val index = column * ROWS + row

                val item = items.getOrNull(index) ?: continue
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

        canvas.restore()

    }

    private fun Canvas.drawText(item: ColorSchemeViewItem) {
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
        val currentIndex = findItemIndexAt(event.x, event.y)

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

    private fun startRippleAnimation(item: ColorSchemeViewItem) {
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

    private fun finishRippleAnimation(item: ColorSchemeViewItem) {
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


    private fun findItemIndexAt(x: Float, y: Float): Int? {
        val col = (x / itemWidth).toInt()
        val row = (y / itemHeight).toInt()

        val index = col * ROWS + row

        if (index !in 0 until items.size) return null

        return index
    }

    fun setOnItemClickListener(listener: (id: Int, color: Int) -> Unit) {
        onItemClickListener = listener
    }

    fun update(colors: List<Int>) {
        val size = colors.size
        this.columns = (size + ROWS - 1) / ROWS

        prepareItems(size)

        for (i in 0 until size) {
            this.items[i] = this.items[i].copy(id = i, color = colors[i])
        }

        requestLayout()
        invalidate()
    }

    private fun prepareItems(size: Int) {
        if (this.items.size == size) return

        this.items = Array(size) { index ->
            val column = index / ROWS
            val row = index % ROWS

            val y = row * itemHeight
            val x = column * itemWidth

            ColorSchemeViewItem(
                id = index,
                color = Color.TRANSPARENT,
                bounds = ColorSchemeViewItemBounds(
                    left = x,
                    top = y,
                    right = x + itemWidth,
                    bottom = y + itemHeight
                )
            )
        }
    }

    inner class CellStatePickerAccessibilityHelper : ExploreByTouchHelper(this) {

        private val viewLocationOnScreen = IntArray(2)

        private val itemBounds = Rect()

        override fun getVirtualViewAt(x: Float, y: Float): Int {
            return findItemIndexAt(x, y) ?: INVALID_ID
        }

        override fun getVisibleVirtualViews(ids: MutableList<Int>) {
            ids.addAll(0 until items.size)
        }

        override fun onPopulateNodeForVirtualView(
            index: Int,
            nodeInfo: AccessibilityNodeInfoCompat
        ) {
            if (index == INVALID_ID) throw IllegalStateException("Unexpected INVALID_ID received.")

            val item = items[index]

            nodeInfo.isClickable = true
            nodeInfo.isFocusable = true
            nodeInfo.isScreenReaderFocusable = true
            nodeInfo.isVisibleToUser = true
            nodeInfo.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)

            this@ColorSchemeView.getLocationOnScreen(viewLocationOnScreen)
            val offsetX = viewLocationOnScreen[0]
            val offsetY = viewLocationOnScreen[1]

            val bounds = item.bounds
            itemBounds.set(
                bounds.left + offsetX,
                bounds.top + offsetY,
                bounds.right + offsetX,
                bounds.bottom + offsetY
            )
            nodeInfo.setBoundsInScreen(itemBounds)

            nodeInfo.contentDescription = resources.getString(R.string.cell_state_number, index)
        }

        override fun onPopulateEventForVirtualView(index: Int, event: AccessibilityEvent) {
            if (index == INVALID_ID) throw IllegalStateException("Unexpected INVALID_ID received.")

            super.onPopulateEventForVirtualView(index, event)

            val item = items[index]
            itemBounds.set(item.bounds.left, item.bounds.top, item.bounds.right, item.bounds.bottom)

            this@ColorSchemeView.requestRectangleOnScreen(itemBounds, false)
        }

        override fun onPerformActionForVirtualView(
            index: Int,
            action: Int,
            arguments: Bundle?
        ): Boolean {
            if (index == INVALID_ID) throw IllegalStateException("Unexpected INVALID_ID received.")

            return when (action) {
                AccessibilityNodeInfoCompat.ACTION_CLICK -> {
                    pressedItemIndex = index
                    performClick()
                    pressedItemIndex = null

                    sendEventForVirtualView(index, AccessibilityEvent.TYPE_VIEW_CLICKED)
                    true
                }

                else -> false
            }
        }
    }

    override fun dispatchHoverEvent(event: MotionEvent): Boolean {
        return accessibilityHelper.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        return accessibilityHelper.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        accessibilityHelper.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
    }

}