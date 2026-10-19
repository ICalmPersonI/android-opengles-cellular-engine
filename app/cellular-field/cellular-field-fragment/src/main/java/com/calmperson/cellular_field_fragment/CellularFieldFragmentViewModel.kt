package com.calmperson.cellular_field_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_field_fragment.rule_list.RuleListItem
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@HiltViewModel
@OptIn(ExperimentalUuidApi::class, ExperimentalCoroutinesApi::class)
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
        object NoSelectedRule : Mode
    }

    val isDebugInfoEnabled: StateFlow<Boolean> =
        settingsStoreRepository.isDebugInfoEnabledAsFlow().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val isGridEnabled: StateFlow<Boolean> = settingsStoreRepository.isGridEnabledAsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val ruleList: StateFlow<List<RuleListItem>> = ruleManager.getAll()
        .map { list ->
            list.filterIsInstance<Rule.Commited>().map { rule ->
                RuleListItem(ruleId = rule.id, ruleName = rule.name)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _mode: MutableStateFlow<Mode> = MutableStateFlow(Mode.Interaction)
    val mode: StateFlow<Mode>
        get() = _mode.asStateFlow()

    private val selectedRuleId: MutableStateFlow<Uuid?> = MutableStateFlow(null)
    private val _selectedRule: MutableStateFlow<Rule.Commited?> = MutableStateFlow(null)
    val selectedRule: StateFlow<Rule.Commited?>
        get() = _selectedRule

    init {
        selectedRuleId.flatMapLatest { id ->
            if (id == null) {
                flowOf(null)
            } else {
                ruleManager.observe(id)
            }
        }.map { rule -> rule as? Rule.Commited }
            .onEach { rule ->
                if (rule == null) {
                    _mode.value = Mode.NoSelectedRule
                } else {
                    _mode.value = Mode.Interaction
                }
            }.onEach { rule -> _selectedRule.value = rule }
            .launchIn(viewModelScope)
    }

    fun selectRule(ruleId: Uuid) {
        selectedRuleId.value = ruleId
    }

    fun setMode(mode: Mode) {
        _mode.value = mode
    }

}