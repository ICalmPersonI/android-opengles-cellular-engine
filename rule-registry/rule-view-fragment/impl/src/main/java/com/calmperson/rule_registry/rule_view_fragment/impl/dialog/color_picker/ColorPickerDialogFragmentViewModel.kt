package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.color_picker

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ColorPickerDialogFragmentViewModel : ViewModel() {

    private val _colorId: MutableStateFlow<Int?> = MutableStateFlow(null)
    val colorId: StateFlow<Int?>
        get() = _colorId

    private val _color: MutableStateFlow<Int?> = MutableStateFlow(null)
    val color: StateFlow<Int?>
        get() = _color

    fun setColorId(colorId: Int?) {
        _colorId.value = colorId
    }

    fun setColor(color: Int?) {
        _color.value = color
    }
}