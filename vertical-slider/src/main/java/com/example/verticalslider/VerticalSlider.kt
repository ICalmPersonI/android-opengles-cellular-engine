package com.example.verticalslider

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.withStyledAttributes

class VerticalSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    companion object {
        private const val DEFAULT_CORNER_RADIUS = 25f
    }

    private val slider: VerticalSliderView
    private val valueTextView: TextView

    private var valueFormat: String = "2%d"

    init {
        orientation = VERTICAL

        var cornerRadius: Float = DEFAULT_CORNER_RADIUS
        var value = 0f
        var valueFrom = 20f
        var valueTo = 100f
        var step = 20f
        var fontFamily: String? = null
        var fontSize = 20f

        attrs?.let {
            context.withStyledAttributes(it, R.styleable.VerticalSlider) {
                cornerRadius = getDimension(R.styleable.VerticalSlider_cornerRadius, DEFAULT_CORNER_RADIUS)
                value = getFloat(R.styleable.VerticalSlider_value, 0f)
                valueFrom = getFloat(R.styleable.VerticalSlider_valueFrom, 20f)
                valueTo = getFloat(R.styleable.VerticalSlider_valueTo, 100f)
                step = getFloat(R.styleable.VerticalSlider_step, 20f)
                fontFamily = getString(R.styleable.VerticalSlider_fontFamily)
                fontSize = getDimension(R.styleable.VerticalSlider_fontSize, 50f)
            }
        }

        slider = VerticalSliderView(
            cornerRadius = cornerRadius,
            value = value,
            valueFrom = valueFrom,
            valueTo = valueTo,
            step = step,
            context = context
        ).apply {
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT, 0
            ).apply {
                weight = 1f
            }
        }
        valueTextView = TextView(context).apply {
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT
            ).apply {
                weight = 0.1f
            }
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
            fontFamily?.let {
                typeface = Typeface.create(it, Typeface.NORMAL)
            }
            text = valueFormat.format(value.toInt())
            textAlignment = TEXT_ALIGNMENT_CENTER
            gravity = Gravity.CENTER
        }

        addView(slider)
        addView(valueTextView)
    }

    fun setOnValueChangeListener(block: (Float) -> Unit) {
        slider.setOnValueChangeListener { value ->
            block(value)
            valueTextView.text = valueFormat.format(value.toInt())
        }
    }

    fun setValueFormat(format: String) {
        this.valueFormat = format
    }


}