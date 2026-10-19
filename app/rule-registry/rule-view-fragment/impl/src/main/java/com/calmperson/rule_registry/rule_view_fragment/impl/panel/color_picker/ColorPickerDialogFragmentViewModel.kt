package com.calmperson.rule_registry.rule_view_fragment.impl.panel.color_picker

import android.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ColorPickerDialogFragmentViewModel : ViewModel() {

    private val _color: MutableStateFlow<Int> = MutableStateFlow(Color.valueOf(1f, 1f, 1f, 1f).toArgb())
    val color: StateFlow<Int>
        get() = _color

    fun setColor(color: Int) {
        _color.value = color
    }
}