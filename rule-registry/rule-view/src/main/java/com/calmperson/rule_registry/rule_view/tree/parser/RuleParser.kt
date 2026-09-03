package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.cellular_engine.rule.api.action_op.ArithmeticOp
import com.calmperson.cellular_engine.rule.api.action_op.BitwiseOp
import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.cellular_engine.rule.api.node.RuleNodeView
import com.calmperson.cellular_engine.rule.api.node.validator.RuleNodeValidationResult
import com.calmperson.resources.R
import com.calmperson.resources.Text
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ArgumentCountMismatchError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.CriticalError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ExpressionError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.SyntaxError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.UnknownConstantError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.UnknownFunctionError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ValueOutOfRange
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeEndNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.group.ActionNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.NodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.ConditionNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.SetNodeGroup
import com.calmperson.rule_registry.rule_view.tree.node.group.RootNodeGroup
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal object RuleParser {

    private val ROOT_DOMAIN_ID = Uuid.random()
    private val END_NODE_DOMAIN_ID = Uuid.random()

    private var level = 0

    private val buffer = ObjectArrayList<RuleTreeNode>()

    fun parse(rule: Rule?): RuleTree {
        buffer.clear()
        level = 0

        val groupsNumber = (rule?.nodeCount ?: 0) + 1
        val groups = Object2ObjectOpenHashMap<Uuid, NodeGroup>(groupsNumber)

        createRoot(groups)
        rule?.view?.parse(groups)

        return RuleTree(
            nodes = ObjectArrayList(buffer),
            groups = groups
        )
    }

    private fun createRoot(groups: Object2ObjectOpenHashMap<Uuid, NodeGroup>) {
        val group = RootNodeGroup.create(
            id = ROOT_DOMAIN_ID,
            text = Text.StringResource(R.string.begin_root)
        )

        val groupSize = group.nodes.size
        val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

        group.nodes.createAll(level, groupList)

        groups.put(ROOT_DOMAIN_ID, RootNodeGroup(groupList))
    }

    private fun RuleNodeView?.parse(groups: Object2ObjectOpenHashMap<Uuid, NodeGroup>) {
        if (this == null) {
            buffer.add(RuleTreeEndNode(id = END_NODE_DOMAIN_ID, index = buffer.size))
            return
        }

        val isValid = validation is RuleNodeValidationResult.Ok

        when (this.type) {

            is RuleNodeType.Set -> {
                val group = SetNodeGroup.create(
                    id = id,
                    text = Text.StringResource(R.string.op_set, expression),
                    error = validation.toText(),
                    isValid = isValid,
                    isErrorMessageClickable = validation is RuleNodeValidationResult.Invalid.Expression
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.nodes.createAll(level, groupList)
                left.parse(groups)

                groups.put(id, SetNodeGroup(version, groupList))
            }

            is RuleNodeType.Action -> {
                val group = ActionNodeGroup.create(
                    id = id,
                    text = Text.StringResource(
                        op?.resId() ?: throw IllegalStateException(),
                        expression
                    ),
                    error = validation.toText(),
                    isValid = isValid,
                    isErrorMessageClickable = validation is RuleNodeValidationResult.Invalid.Expression
                )

                val groupSize = group.nodes.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.nodes.createAll(level, groupList)
                left.parse(groups)

                groups.put(id, ActionNodeGroup(version, groupList))
            }

            is RuleNodeType.Condition -> {
                val group = ConditionNodeGroup.create(
                    id = id,
                    condition = Text.String(expression),
                    error = validation.toText(),
                    isValid = isValid,
                    isErrorMessageClickable = validation is RuleNodeValidationResult.Invalid.Expression
                )

                val groupSize = group.then.size + group.`else`.size
                val groupList = ObjectArrayList<RuleTreeNode>(groupSize)

                group.then.createAll(level, groupList)
                left.parse(groups)

                group.`else`.createAll(++level, groupList)
                right.parse(groups)

                groups.put(id, ConditionNodeGroup(version, groupList))
            }

        }
    }

    private fun List<RuleTreeNodeFactory>.createAll(
        level: Int,
        group: ObjectArrayList<RuleTreeNode>
    ) {
        var i = 0
        while (i < size) {
            val node = this[i++].create(level, buffer.size)
            buffer.add(node)
            group.add(node)
        }
    }

    private fun ActionOp.resId(): Int = when (this) {
        ArithmeticOp.Divide -> R.string.op_divide
        ArithmeticOp.Minus -> R.string.op_minus
        ArithmeticOp.Multiply -> R.string.op_multiply
        ArithmeticOp.Plus -> R.string.op_plus
        ArithmeticOp.Mod -> R.string.op_mod
        BitwiseOp.And -> R.string.op_and
        BitwiseOp.Or -> R.string.op_or
        BitwiseOp.Shl -> R.string.op_shl
        BitwiseOp.Shr -> R.string.op_shr
        BitwiseOp.Xor -> R.string.op_xor
    }

    private fun RuleNodeValidationResult.toText(): Text = when (this) {
        is RuleNodeValidationResult.Invalid.Expression -> if (errors.isNotEmpty()) {
            errors.first().toText()
        } else {
            throw IllegalStateException()
        }
        is RuleNodeValidationResult.Invalid.UnexpectedType -> Text.StringResource(
            R.string.expression_error_unexpected_type,
            expectedTypes.joinToString()
        )
        is RuleNodeValidationResult.Ok -> Text.String("")
    }

    private fun ExpressionError.toText(): Text {
        return when (this) {
            is SyntaxError -> when (this.errorType) {
                SyntaxError.Type.IncompleteExpression -> Text.StringResource(
                    R.string.expression_error_incomplete_expression, badToken
                )
                SyntaxError.Type.UnexpectedSymbol -> Text.StringResource(
                    R.string.expression_error_unexpected_symbol, badToken
                )
                SyntaxError.Type.UnknownSymbol -> Text.StringResource(
                    R.string.expression_error_unknown_symbol, badToken
                )
            }

            is UnknownFunctionError -> Text.StringResource(
                R.string.expression_error_unknown_function,
                functionName
            )

            is ArgumentCountMismatchError -> Text.StringResource(
                R.string.expression_error_argument_count,
                functionName,
                expectedCount,
                actualCount
            )

            is UnknownConstantError -> Text.StringResource(
                R.string.expression_error_unknown_constant,
                constantName
            )

            is ValueOutOfRange -> Text.StringResource(
                R.string.expression_value_out_of_range,
                value
            )

            CriticalError -> Text.StringResource(R.string.expression_error_critical)

        }
    }

}