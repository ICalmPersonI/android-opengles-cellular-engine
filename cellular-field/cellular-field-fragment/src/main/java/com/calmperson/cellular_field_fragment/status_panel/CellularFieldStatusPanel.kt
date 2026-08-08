package com.calmperson.cellular_field_fragment.status_panel

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.setPadding
import com.calmperson.cellular_field_fragment.databinding.CellularFieldStatusPanelBinding
import com.calmperson.resources.R
import java.text.DecimalFormat
import kotlin.math.roundToInt

class CellularFieldStatusPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = CellularFieldStatusPanelBinding.inflate(LayoutInflater.from(context), this)
    private val formatter = DecimalFormat("0.#")

    init {
        val padding = resources.getDimensionPixelSize(R.dimen.spacing_2xs)
        setPadding(padding)

        updateScaleRatio(1f)
    }

    fun updateScaleRatio(zoom: Float) {
        val ratio = if (zoom >= 1f) zoom.roundToInt().toFloat() else zoom
        binding.scaleRatio.text = resources.getString(R.string.scale_ratio, formatter.format(ratio))
    }

}