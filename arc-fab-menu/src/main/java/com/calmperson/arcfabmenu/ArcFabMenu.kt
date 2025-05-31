package com.calmperson.arcfabmenu

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.core.content.withStyledAttributes
import com.calmperson.arcfabmenu.Utils.dpToPx
import androidx.core.view.isVisible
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

    private lateinit var openCloseButton: FloatingActionButton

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

        initOpenCloseButton()
        addView(openCloseButton)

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
        openCloseButton.measure(fabSpec, fabSpec)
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
            currentArcRadius = currentArcRadius
        ).forEachIndexed { i, (x, y) ->
            buttons[i].layout(
                (x - buttonRadius).toInt(),
                (y - buttonRadius).toInt(),
                (x + buttonRadius).toInt(),
                (y + buttonRadius).toInt()
            )
        }

        if (arcPosition == ArcPosition.Right) {
            openCloseButton.layout(left, bottom - buttonSize, left + buttonSize, bottom)
        } else {
            openCloseButton.layout(right - buttonSize, bottom - buttonSize, right, bottom)
        }
    }


    private fun initOpenCloseButton() {
        openCloseButton = FloatingActionButton(context).apply {
            layoutParams = LayoutParams(buttonSize, buttonSize)
            setOnClickListener {
                if (!isOpen) open() else close()
            }
        }
    }

    fun setButtons(buttonConfigs: List<ButtonConfig>) {
        buttons = buttonConfigs.map { config ->
            config.createFloatActionButton(context, buttonSize).apply {
                setOnClickListener {
                    openCloseButton.setImageDrawable(config.icon)
                    config.onClick()
                    close()
                }
                visibility = if (isOpen) VISIBLE else GONE
            }
        }.toTypedArray()

        removeAllViews()
        addView(openCloseButton)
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

    private fun open() {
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

    private fun close() {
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