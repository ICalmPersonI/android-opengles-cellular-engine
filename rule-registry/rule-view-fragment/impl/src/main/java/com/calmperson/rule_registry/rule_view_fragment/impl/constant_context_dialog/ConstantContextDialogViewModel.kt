package com.calmperson.rule_registry.rule_view_fragment.impl.constant_context_dialog

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConstantContextDialogViewModel : ViewModel() {

    private val _name: MutableStateFlow<String> = MutableStateFlow("")
    val name: StateFlow<String>
        get() = _name.asStateFlow()

    private val _value: MutableStateFlow<UByte> = MutableStateFlow(0u)
    val value: StateFlow<UByte>
        get() = _value.asStateFlow()

    fun setName(name: String) {
        _name.value = name
    }

    fun setValue(value: Int) {
        _value.value = value.coerceIn(0, 255).toUByte()
    }
}