package com.calmperson.rule_registry.rule_view_fragment.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.action_op.ArithmeticOp
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.cellular_engine.rule.api.node.validator.RuleNodeValidationResult
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.assember.api.RuleAssembler
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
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

@OptIn(ExperimentalUuidApi::class)
@HiltViewModel
class RuleViewFragmentViewModel @Inject constructor(
    private val ruleAssembler: RuleAssembler,
    private val ruleManager: RuleRepository
) : ViewModel() {

    companion object {
        private val TAG = RuleViewFragmentViewModel::class.simpleName!!
        const val MAX_NODES_LIMIT = 50
        const val DEFAULT_CONSTANT_NAME = "Const"
    }

    private val snapshotHolder = RuleSnapshotHolder(viewModelScope)

    private var rulePrimaryState: Rule? = null

    val rule: StateFlow<Rule?>
        get() = snapshotHolder.state
    val canUndo: StateFlow<Boolean>
        get() = snapshotHolder.canUndo
    val canRedo: StateFlow<Boolean>
        get() = snapshotHolder.canRedo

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
        if (ruleAssembler.name == name) return

        ruleAssembler.setName(name)
        commitChanges()
    }

    fun setCellStateTable(table: CellStateColorTable) {
        if (ruleAssembler.cellStateColorTable == table) return

        ruleAssembler.cellStateTable(table)
        commitChanges()
    }

    fun setRoot(nodeType: RuleNodeType) {
        ruleAssembler.setRoot(nodeType.createNodeSpec(), true)
        commitChanges()
    }

    fun insertFront(targetId: Uuid, nodeType: RuleNodeType) {
        ruleAssembler.insertFront(targetId, nodeType.createNodeSpec(), true)
        commitChanges()
    }

    fun insertLeft(targetId: Uuid, nodeType: RuleNodeType) {
        ruleAssembler.insertLeft(targetId, nodeType.createNodeSpec(), true)
        commitChanges()
    }

    fun insertRight(targetId: Uuid, nodeType: RuleNodeType) {
        ruleAssembler.insertRight(targetId, nodeType.createNodeSpec(), true)
        commitChanges()
    }

    fun remove(targetId: Uuid) {
        ruleAssembler.remove(targetId, true)
        commitChanges()
    }

    fun swapBranches(targetId: Uuid) {
        ruleAssembler.swapBranches(targetId)
        commitChanges()
    }

    fun removeConstant(name: String) {
        ruleAssembler.removeConstant(name)
        commitChanges()
    }

    fun putConstant(name: String, value: UByte) {
        if (name.isBlank()) return

        ruleAssembler.putConstant(name, value)
        commitChanges()
    }

    fun replace(targetId: Uuid, nodeType: RuleNodeType, expression: String, op: ActionOp? = null) {
        val actualType = ruleAssembler.getNodeType(targetId)
        val actualExpression = ruleAssembler.getNodeExpression(targetId)
        val actualOp = ruleAssembler.getActionNodeOp(targetId)
        if (nodeType == actualType && expression == actualExpression && op == actualOp) return

        ruleAssembler.replace(targetId, nodeType.createNodeSpec(expression, op), true)
        commitChanges()
    }

    fun getConstatValue(name: String): UByte {
        return ruleAssembler.constants.getValue(name)
    }

    fun createNewDefaultConstant() {
        var counter = 1
        val constants = ruleAssembler.constants
        while (constants.containsKey("$DEFAULT_CONSTANT_NAME$counter")) {
            counter++
        }
        ruleAssembler.putConstant("$DEFAULT_CONSTANT_NAME$counter", 0u)
        commitChanges()
    }

    fun getNodeType(targetId: Uuid): RuleNodeType = ruleAssembler.getNodeType(targetId)
    fun getNodeExpression(targetId: Uuid): String = ruleAssembler.getNodeExpression(targetId)
    fun getActionNodeOp(targetId: Uuid): ActionOp? = ruleAssembler.getActionNodeOp(targetId)
    fun getNodeValidationResult(targetId: Uuid): RuleNodeValidationResult = ruleAssembler.getValidationResult(targetId)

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

    private fun RuleNodeType.createNodeSpec(expression: String? = null, op: ActionOp? = null): RuleNodeSpec {
        return when (this) {
            RuleNodeType.Action -> RuleNodeSpec.Action(Uuid.random(), op ?: ArithmeticOp.Plus, expression ?: "0")
            RuleNodeType.Condition -> RuleNodeSpec.Condition(Uuid.random(), expression ?: "acc >= 0")
            RuleNodeType.Set -> RuleNodeSpec.Set(Uuid.random(), expression ?: "0")
        }
    }


}