package com.calmperson.rule_registry.rule_list_fragment.create_rule_dialog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.rule_registry.rule_list_fragment.RuleListItem
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CreateRuleDialogFragmentViewModel @Inject constructor(
    private val ruleManager: RuleManager,
    private val ruleBuilderFactory: RuleBuilderFactory
) : ViewModel() {

    val ruleList = ruleManager.getAll()
        .map { list -> list.map { rule -> RuleListItem(rule.id, rule.name, rule.isValid) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _name: MutableStateFlow<String> = MutableStateFlow("")
    val name: StateFlow<String>
        get() = _name.asStateFlow()

    private val _baseRuleItem: MutableStateFlow<RuleListItem?> = MutableStateFlow(null)
    val baseRuleItem: StateFlow<RuleListItem?>
        get() = _baseRuleItem.asStateFlow()

    fun create() {
        val rule = baseRuleItem.value?.id?.let { id ->
            ruleManager.get(id)?.copy(name.value)
        } ?: ruleBuilderFactory.buildEmptyRule(name.value)
        ruleManager.put(rule)
    }

    fun setName(name: String) {
        _name.value = name
    }

    fun setItem(item: RuleListItem?) {
        _baseRuleItem.value = item
    }

}