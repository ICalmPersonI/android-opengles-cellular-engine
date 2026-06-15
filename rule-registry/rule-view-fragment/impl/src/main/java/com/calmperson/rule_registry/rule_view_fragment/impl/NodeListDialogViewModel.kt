package com.calmperson.rule_registry.rule_view_fragment.impl

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NodeListDialogViewModel : ViewModel() {

    private var _selectedNode: MutableStateFlow<String?> = MutableStateFlow(null)
    val selectedNode: StateFlow<String?>
        get() = _selectedNode

    val cache = hashMapOf<String, String>()

    fun selectNode(id: String) {
        _selectedNode.value = id
    }

}