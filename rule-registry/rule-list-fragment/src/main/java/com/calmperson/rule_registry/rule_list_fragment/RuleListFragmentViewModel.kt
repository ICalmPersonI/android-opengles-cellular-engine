package com.calmperson.rule_registry.rule_list_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi

@HiltViewModel
class RuleListFragmentViewModel @Inject constructor(
    ruleManager: RuleRepository
) : ViewModel() {

    @OptIn(ExperimentalUuidApi::class)
    val rules = ruleManager.getAll()
        .map { list ->
            list.map { rule ->
                RuleListItem(rule.id, rule.name)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

}