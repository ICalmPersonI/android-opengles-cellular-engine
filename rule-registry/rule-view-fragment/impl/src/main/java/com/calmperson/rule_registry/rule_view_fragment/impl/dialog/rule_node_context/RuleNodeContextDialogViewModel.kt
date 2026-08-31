package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context

import androidx.lifecycle.ViewModel
import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.action_op.ArithmeticOp
import com.calmperson.cellular_engine.rule.api.action_op.BitwiseOp
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.resources.Text
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class RuleNodeContextDialogViewModel : ViewModel() {

    companion object {
        val ACTION_NODE_OPERATIONS = (
                ArithmeticOp::class.sealedSubclasses.map { it.objectInstance!! } +
                BitwiseOp::class.sealedSubclasses.map { it.objectInstance!! }
        ).map { op -> ActionNodeOperationSelectorItem(op, Text.String(op.symbol)) }
    }

    private val _nodeId: MutableStateFlow<Uuid?> = MutableStateFlow(null)
    val nodeId: StateFlow<Uuid?>
        get() = _nodeId.asStateFlow()

    private val _nodeType: MutableStateFlow<RuleNodeType?> = MutableStateFlow(null)
    val nodeType: StateFlow<RuleNodeType?>
        get() = _nodeType.asStateFlow()

    private val _expression: MutableStateFlow<String> = MutableStateFlow("")
    val expression: StateFlow<String>
        get() = _expression.asStateFlow()

    private val _actionNodeOp: MutableStateFlow<ActionNodeOperationSelectorItem?> = MutableStateFlow(null)
    val actionNodeOpItem: StateFlow<ActionNodeOperationSelectorItem?>
        get() = _actionNodeOp.asStateFlow()

    fun setNodeId(id: Uuid) {
        _nodeId.value = id
    }

    fun setNodeType(type: RuleNodeType) {
        _nodeType.value = type
    }

    fun setExpression(expression: String) {
        _expression.value = expression
    }

    fun setActionNodeOp(item: ActionOp?) {
        _actionNodeOp.value = item?.let { i -> ActionNodeOperationSelectorItem(i, Text.String(i.symbol)) }
    }

}