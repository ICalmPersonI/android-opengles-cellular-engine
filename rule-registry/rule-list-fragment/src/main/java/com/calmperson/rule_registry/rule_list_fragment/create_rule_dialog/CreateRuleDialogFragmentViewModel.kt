package com.calmperson.rule_registry.rule_list_fragment.create_rule_dialog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.rule_registry.rule_list_fragment.RuleListItem
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@HiltViewModel
class CreateRuleDialogFragmentViewModel @Inject constructor(
    private val ruleRepository: RuleRepository,
    private val ruleFactory: RuleFactory
) : ViewModel() {

    @OptIn(ExperimentalUuidApi::class)
    val ruleList = ruleRepository.getAll()
        .map { list -> list.map { rule -> RuleListItem(rule.id, rule.name) } }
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

    @OptIn(ExperimentalUuidApi::class)
    suspend fun create() {
        val rule = baseRuleItem.value?.id?.let { id ->
            ruleRepository.get(id)?.copy(
                id = Uuid.random()
            )
        } ?: ruleFactory.createDraft(
            id = Uuid.random(),
            name = _name.value,
            source = ""
        )
        ruleRepository.put(rule)
    }

    fun setName(name: String) {
        _name.value = name
    }

    fun setItem(item: RuleListItem?) {
        _baseRuleItem.value = item
    }

}