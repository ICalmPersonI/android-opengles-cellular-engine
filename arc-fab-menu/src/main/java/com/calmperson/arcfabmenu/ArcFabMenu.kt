package com.calmperson.arcfabmenu

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.core.content.withStyledAttributes
import androidx.core.view.isVisible
import com.calmperson.arcfabmenu.Utils.dpToPx
import com.calmperson.arcfabmenu.ButtonConfig.Companion.createFloatActionButton

class ArcFabMenu @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {
    companion object {
        private val TAG = ArcFabMenu::class.simpleName

        internal const val MIN_SIZE = 250 //dp
        internal const val DEFAULT_BUTTON_SIZE = 56 //dp
        internal val DEFAULT_ARC_POSITION = ArcPosition.Right
    }

    private val helper: ArcFabMenuLayoutHelper = ArcFabMenuLayoutHelper()

    private var buttons: Array<FloatingActionButton> = emptyArray()

    private var buttonSize: Int = DEFAULT_BUTTON_SIZE.dpToPx(context)
    private var arcPosition: ArcPosition = DEFAULT_ARC_POSITION

    private var arcRadius: Float = 0f
    private var currentArcRadius: Float = 0f

    private var isOpen: Boolean = false

    private lateinit var rootButton: FloatingActionButton

    init {
        attrs?.let {
            context.withStyledAttributes(it, R.styleable.ArcFabMenu) {

                arcPosition = ArcPosition.get(
                    getInt(R.styleable.ArcFabMenu_arcPosition, 0)
                )
                buttonSize = getDimension(
                    R.styleable.ArcFabMenu_buttonSize, DEFAULT_BUTTON_SIZE.toFloat()
                ).toInt()

            }
        }

        initRootButton()
        addView(rootButton)

        clipToPadding = false // for buttons' shadows
        clipChildren = false
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val verticalPadding = paddingTop + paddingBottom
        val horizontalPadding = paddingStart + paddingEnd
        val width = resolveSize(MIN_SIZE.dpToPx(context) + horizontalPadding, widthMeasureSpec)
        val height = resolveSize(MIN_SIZE.dpToPx(context) + verticalPadding, heightMeasureSpec)
        setMeasuredDimension(width, height)

        arcRadius = helper.calculateArcRadius(
            width - horizontalPadding, height - verticalPadding, buttonSize
        )

        val fabSpec = MeasureSpec.makeMeasureSpec(buttonSize, MeasureSpec.EXACTLY)
        rootButton.measure(fabSpec, fabSpec)
        buttons.forEach { it.measure(fabSpec, fabSpec) }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val left = paddingStart
        val top = paddingTop
        val right = width - paddingEnd
        val bottom = height - paddingBottom

        val buttonRadius = buttonSize / 2
        helper.calculatePoints(
            left = left, top = top, right = right, bottom = bottom,
            arcPosition = arcPosition,
            buttonRadius = buttonRadius,
            buttonsNumber = buttons.size,
            arcRadius = arcRadius,
            currentArcRadius = currentArcRadius,
        ).forEachIndexed { i, (x, y) ->
            buttons[i].layout(
                (x - buttonRadius).toInt(),
                (y - buttonRadius).toInt(),
                (x + buttonRadius).toInt(),
                (y + buttonRadius).toInt()
            )
        }

        if (arcPosition == ArcPosition.Right) {
            rootButton.layout(left, bottom - buttonSize, left + buttonSize, bottom)
        } else {
            rootButton.layout(right - buttonSize, bottom - buttonSize, right, bottom)
        }
    }

    fun setButtons(buttonConfigs: List<ButtonConfig>) {
        buttons = buttonConfigs.map { config ->
            config.createFloatActionButton(context, buttonSize).apply {
                setOnClickListener {
                    config.onClick()
                }
                visibility = if (isOpen) VISIBLE else GONE
            }
        }.toTypedArray()

        removeAllViews()
        addView(rootButton)
        buttons.forEach { addView(it) }
        requestLayout()
    }

    fun buttonCount(): Int = buttons.size

    fun get(index: Int): ButtonInfo? {
        if (index >= buttonCount()) return null
        return buttons[index].run {
            ButtonInfo(drawable, imageTintList, backgroundTintList, rippleColorStateList)
        }
    }

    fun edit(index: Int, config: ButtonConfig) {
        if (index >= buttonCount()) throw IndexOutOfBoundsException()
        buttons[index] = config.createFloatActionButton(context, buttonSize)
        buttons[index].invalidate()
    }

    fun setRootButtonIcon(drawable: Drawable?) {
        rootButton.setImageDrawable(drawable)
    }

    fun setRootButtonIcon(@DrawableRes id: Int) {
        rootButton.setImageDrawable(ContextCompat.getDrawable(context, id))
    }

    private fun initRootButton() {
        rootButton = FloatingActionButton(context).apply {
            layoutParams = LayoutParams(buttonSize, buttonSize)
            setOnClickListener {
                if (!isOpen) open() else close()
            }
        }
    }

    fun open() {
        helper.startOpenAnimation(
            reverse = false,
            start = 0f,
            end = arcRadius,
            onStart = {
                buttons.forEach { it.visibility = VISIBLE }
                isOpen = true
            },
            onValueChange = { value ->
                currentArcRadius = value
                requestLayout()
            }
        )
    }

    fun close() {
        helper.startOpenAnimation(
            reverse = true,
            start = 0f,
            end = arcRadius,
            onEnd = {
                buttons.forEach { it.visibility = GONE }
                isOpen = false
            },
            onValueChange = { value ->
                currentArcRadius = value
                requestLayout()
            }
        )
    }
}