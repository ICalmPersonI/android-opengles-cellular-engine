package com.calmperson.cellular_field_fragment.bottom_sheet_panel

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import androidx.core.view.doOnLayout
import com.calmperson.resources.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_COLLAPSED
import com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_HIDDEN

abstract class BottomSheetPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    init {
        orientation = VERTICAL

        val padding = resources.getDimensionPixelSize(R.dimen.spacing_surface)
        setPadding(padding, padding, padding, padding)

        doOnLayout {
            val behavior = BottomSheetBehavior.from(this)
            behavior.isFitToContents = true
            behavior.isDraggable = true
            behavior.isHideable = false
        }
    }

    fun show() = doOnLayout {
        val behavior = BottomSheetBehavior.from(this)
        behavior.isHideable = false
        behavior.state = STATE_COLLAPSED
    }

    fun hide() = doOnLayout {
        val behavior = BottomSheetBehavior.from(this)
        behavior.isHideable = true
        behavior.state = STATE_HIDDEN
    }

    fun lockDrag() = doOnLayout {
        val behavior = BottomSheetBehavior.from(this)
        behavior.isDraggable = false
    }

    fun unlockDrag() = doOnLayout {
        val behavior = BottomSheetBehavior.from(this)
        behavior.isDraggable = true
    }

}