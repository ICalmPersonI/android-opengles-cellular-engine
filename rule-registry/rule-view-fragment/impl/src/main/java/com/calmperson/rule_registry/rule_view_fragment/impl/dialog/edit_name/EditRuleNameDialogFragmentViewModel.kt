package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.edit_name

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class EditRuleNameDialogFragmentViewModel @Inject constructor(
) : ViewModel() {

    private val _name: MutableStateFlow<String> = MutableStateFlow("")
    val name: StateFlow<String>
        get() = _name.asStateFlow()

    fun setName(name: String) {
        _name.value = name
    }

}
