package com.calmperson.arcfabmenu

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.Gravity
import android.widget.FrameLayout
import androidx.core.view.isGone
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.core.content.withStyledAttributes
import androidx.core.view.isInvisible
import com.calmperson.arcfabmenu.Utils.dpToPx

class ArcFabMenu @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {
    companion object {
        private val TAG = ArcFabMenu::class.simpleName

        internal const val MIN_SIZE = 250 //dp
        internal const val DEFAULT_BUTTON_SIZE = 56 //dp
        internal val DEFAULT_ARC_DIRECTION = ArcDirection.LeftToRight
    }

    private lateinit var openCloseButton: FloatingActionButton
    private lateinit var arcFabMenuLayout: ArcFabMenuLayout

    private var buttonSize: Int = DEFAULT_BUTTON_SIZE
    private var arcDirection: ArcDirection = DEFAULT_ARC_DIRECTION

    init {
        attrs?.let {
            context.withStyledAttributes(it, R.styleable.ArcFabMenu) {

                arcDirection = ArcDirection.get(
                    getInt(R.styleable.ArcFabMenu_arcDirection, 0)
                )
                buttonSize = getDimension(
                    R.styleable.ArcFabMenu_buttonSize, DEFAULT_BUTTON_SIZE.toFloat()
                ).toInt()

            }
        }

        initOpenCloseButton()
        addView(openCloseButton)

        initArcFabMenuLayout()
        addView(arcFabMenuLayout)

    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        val w = resolveSize(MIN_SIZE.dpToPx(context), widthMeasureSpec)
        val h = resolveSize(MIN_SIZE.dpToPx(context), heightMeasureSpec)

        setMeasuredDimension(w, h)
    }

    private fun initOpenCloseButton() {
        openCloseButton = FloatingActionButton(context).apply {
            layoutParams = LayoutParams(buttonSize, buttonSize).apply {
                gravity = if (arcDirection == ArcDirection.RightToLeft) {
                    Gravity.BOTTOM or Gravity.END
                } else {
                    Gravity.BOTTOM or Gravity.START
                }
            }
        }

        openCloseButton.setOnClickListener {
            with(arcFabMenuLayout) {
                if (isGone or isInvisible) open() else close()
            }
        }
    }

    private fun initArcFabMenuLayout() {
        arcFabMenuLayout = ArcFabMenuLayout(context).apply {
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
            visibility = INVISIBLE
            this.arcDirection = this@ArcFabMenu.arcDirection
        }
    }

    fun setButtons(buttonConfigs: List<ButtonConfig>) {
        val buttons = buttonConfigs.map { config ->
            createButton(config).apply {
                setOnClickListener {
                    openCloseButton.setImageDrawable(config.icon)
                    config.onClick()
                    arcFabMenuLayout.close()
                }
            }
        }

        arcFabMenuLayout.buttons = buttons.toTypedArray()
        arcFabMenuLayout.removeAllViews()
        buttons.forEach { arcFabMenuLayout.addView(it) }

        arcFabMenuLayout.requestLayout()
    }

    fun buttonCount(): Int = arcFabMenuLayout.buttons.size

    fun get(index: Int): FabButtonInfo? {
        if (index >= buttonCount()) return null
        val button = arcFabMenuLayout.buttons[index]
        return FabButtonInfo(
            icon = button.drawable,
            iconTint = button.imageTintList,
            backgroundTint = button.backgroundTintList,
            rippleColor = button.rippleColorStateList
        )
    }

    private fun createButton(config: ButtonConfig): FloatingActionButton {
        return FloatingActionButton(context).apply {
            layoutParams = LayoutParams(buttonSize, buttonSize)
            setImageDrawable(config.icon)
            imageTintList = config.iconTint
            backgroundTintList = config.backgroundTint
            setRippleColor(config.rippleColor)
        }
    }

}