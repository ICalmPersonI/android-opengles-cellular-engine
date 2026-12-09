package com.calmperson.rule_registry.rule_list_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@HiltViewModel
class RuleListFragmentViewModel @Inject constructor(
    private val ruleManager: RuleRepository,
    private val ruleFactory: RuleFactory
) : ViewModel() {

    companion object {
        private val EMPTY_RULE_TEMPLATE = run {
            val resource = object {}.javaClass.getResource("/empty_rule_template.rule") ?: throw IllegalArgumentException()
            resource.readText()
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    val rules = ruleManager.getAll()
        .map { list ->
            list.map { rule ->
                RuleListItem(rule.id, rule.name)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalUuidApi::class)
    suspend fun createNewRule(name: String): Unit = withContext(Dispatchers.IO) {
        val rule = ruleFactory.createDraft(
            id = Uuid.random(),
            name = name,
            isDeletable = true,
            source = EMPTY_RULE_TEMPLATE,
            timestamp = System.currentTimeMillis()
        )

        ruleManager.put(rule)
    }

}