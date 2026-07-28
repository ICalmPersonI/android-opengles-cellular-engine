package com.calmperson.rule_registry.rule_view_fragment.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@HiltViewModel
class RuleViewFragmentViewModel @Inject constructor(
    private val ruleAssembler: RuleAssembler,
    private val ruleManager: RuleRepository
) : ViewModel() {

    companion object {
        private val TAG = RuleViewFragmentViewModel::class.simpleName!!
        const val MAX_NODES_LIMIT = 100
    }

    private val snapshotHolder = RuleSnapshotHolder(viewModelScope)

    private var rulePrimaryState: Rule? = null

    val rule: StateFlow<Rule?>
        get() = snapshotHolder.state
    val canUndo: StateFlow<Boolean>
        get() = snapshotHolder.canUndo
    val canRedo: StateFlow<Boolean>
        get() = snapshotHolder.canRedo

    private val _ruleViewClickEvent: MutableStateFlow<RuleViewClickEvent.Mutation?> = MutableStateFlow(null)
    val ruleViewClickEvent: StateFlow<RuleViewClickEvent.Mutation?>
        get() = _ruleViewClickEvent.asStateFlow()

    private val _status: MutableStateFlow<RuleStatus> = MutableStateFlow(RuleStatus.Valid())
    val status: StateFlow<RuleStatus>
        get() = _status.asStateFlow()

    init {
        snapshotHolder.state
            .onEach(ruleAssembler::set)
            .launchIn(viewModelScope)
    }

    fun undo() = snapshotHolder.undo()
    fun redo() = snapshotHolder.redo()

    fun captureEvent(event: RuleViewClickEvent.Mutation?) {
        _ruleViewClickEvent.value = event
    }

    fun setStatus(status: RuleStatus) {
        _status.value = status
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun setRule(ruleId: Uuid) {
        val rule = withContext(Dispatchers.IO) { ruleManager.get(ruleId) } ?: throw IllegalStateException()
        rulePrimaryState = rule
        ruleAssembler.set(rule)
        snapshotHolder.clear()
        snapshotHolder.updateState(rule)
    }

    fun setName(name: String) {
        ruleAssembler.setName(name)
        commitChanges()
    }

    fun setRoot(type: RuleNodeType, value: List<UByte>) {
        ruleAssembler.setRoot(type, value, true)
        commitChanges()
    }

    fun insertFront(targetId: Int, type: RuleNodeType, value: List<UByte>) {
        ruleAssembler.insertFront(targetId, type, value, true)
        commitChanges()
    }

    fun insertLeft(targetId: Int, type: RuleNodeType, value: List<UByte>) {
        ruleAssembler.insertLeft(targetId, type, value, true)
        commitChanges()
    }

    fun insertRight(targetId: Int, type: RuleNodeType, value: List<UByte>) {
        ruleAssembler.insertRight(targetId, type, value, true)
        commitChanges()
    }

    fun replaceWith(targetId: Int, type: RuleNodeType, value: List<UByte>) {
        ruleAssembler.replace(targetId, type, value, true)
        commitChanges()
    }

    fun remove(targetId: Int) {
        ruleAssembler.remove(targetId, true)
        commitChanges()
    }

    fun swapBranches(targetId: Int) {
        ruleAssembler.swapBranches(targetId)
        commitChanges()
    }

    fun applyChanges() {
        val rule = ruleAssembler.assemble()
        viewModelScope.launch(Dispatchers.IO) {
            ruleManager.put(rule)
        }
        snapshotHolder.clear()
    }

    fun discardChanges() {
        snapshotHolder.clear()
        rulePrimaryState?.let { rule -> ruleAssembler.set(rule) }
    }

    private fun commitChanges() {
        val rule = ruleAssembler.assemble()
        snapshotHolder.updateState(rule)
    }


}