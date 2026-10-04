package com.calmperson.cellular_field_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_field_fragment.rule_list.RuleListItem
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@HiltViewModel
@OptIn(ExperimentalUuidApi::class)
class CellularFieldFragmentViewModel @Inject constructor(
    private val ruleManager: RuleRepository,
    settingsStoreRepository: SettingsStoreRepository
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }

    sealed interface Mode {
        object Draw : Mode
        object Interaction : Mode
        object View : Mode
    }

    val isDebugInfoEnabled: StateFlow<Boolean> = settingsStoreRepository.isDebugInfoEnabledAsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val isGridEnabled: StateFlow<Boolean> = settingsStoreRepository.isGridEnabledAsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val ruleList: StateFlow<List<RuleListItem>> = ruleManager.getAll().map { list ->
        list.map { rule -> RuleListItem(ruleId = rule.id, ruleName = rule.name) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    private val _mode: MutableStateFlow<Mode> = MutableStateFlow(Mode.Interaction)
    val mode: StateFlow<Mode>
        get() = _mode.asStateFlow()

    private val _selectedRule: MutableStateFlow<Rule.Commited?> = MutableStateFlow(null)
    val selectedRule: StateFlow<Rule.Commited?>
        get() = _selectedRule.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val rule = ruleManager.getAll().first().first { rule -> rule is Rule.Commited }
            _selectedRule.value = rule as Rule.Commited
        }
    }

    fun selectRule(ruleId: Uuid) {
        viewModelScope.launch(Dispatchers.IO) {
            val rule = ruleManager.get(ruleId) ?: throw IllegalStateException()
            _selectedRule.value = rule as? Rule.Commited
        }
    }

    fun setMode(mode: Mode) {
        _mode.value = mode
    }

}