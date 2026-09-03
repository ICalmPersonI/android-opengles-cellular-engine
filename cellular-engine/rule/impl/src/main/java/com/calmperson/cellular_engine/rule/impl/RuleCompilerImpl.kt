package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.cellular_engine.rule.api.node.RuleNodeView
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec.Companion.copySpec
import com.calmperson.cellular_engine.rule.api.node.validator.RuleNodeValidationResult
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.type
import com.calmperson.cellular_engine.rule.impl.shader.RuleShaderGenerator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleCompilerImpl(
    private val ruleNodeValidator: RuleNodeValidator,
    private val shaderGenerator: RuleShaderGenerator
) : RuleCompiler {

    override fun compile(
        id: Uuid,
        name: String,
        preorder: List<RuleNodeSpec?>,
        constants: Map<String, UByte>,
        cellStateColorTable: CellStateColorTable
    ): Rule {
        val tree = preorder.iterator().assembleTree() ?: return RuleImpl(
            id = id,
            name = name,
            isValid = false,
            view = null,
            tree = null,
            constants = constants,
            cellStateColorTable = cellStateColorTable,
            shader = null
        )

        val validationReport = validateTree(tree, constants.keys)
        val isValid = validationReport.isValid

        return RuleImpl(
            id = id,
            name = name,
            isValid = isValid,
            view = tree.toView(validationReport),
            tree = tree,
            constants = constants,
            cellStateColorTable = cellStateColorTable,
            shader = if (isValid) {
                shaderGenerator.generate(constants, tree)
            } else {
                null
            }
        )
    }

    private fun Iterator<RuleNodeSpec?>.assembleTree(): RuleNode? {
        if (!hasNext()) return null

        val spec = next()?.copySpec() ?: return null
        val node = when (spec) {
            is RuleNodeSpec.Action -> RuleNode.Action(spec.id, spec.version, spec.op, spec.expression)
            is RuleNodeSpec.Condition -> RuleNode.Condition(spec.id, spec.version, spec.expression)
            is RuleNodeSpec.Set -> RuleNode.Set(spec.id, spec.version, spec.expression)
        }

        node.left = assembleTree()
        node.right = assembleTree()

        return node
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun RuleNode?.toView(validationReport: RuleTreeValidationReport): RuleNodeView? {
        if (this == null) return null

        return RuleNodeView(
            id = id,
            type = this.type(),
            version = version,
            expression = expression,
            op = when (this) {
                is RuleNode.Action -> op
                else -> null
            },
            validation = validationReport.getResult(id),
            left = left.toView(validationReport),
            right = right.toView(validationReport)
        )

    }

    @OptIn(ExperimentalUuidApi::class)
    private fun validateTree(tree: RuleNode, constants: Set<String>): RuleTreeValidationReport {
        val results = mutableMapOf<Uuid, RuleNodeValidationResult>()

        fun validate(node: RuleNode?, parent: RuleNode?) {
            if (node == null) return

            val result = ruleNodeValidator.validateNode(
                thisType = node.type(),
                parentType = parent?.type(),
                expression = node.expression,
                constants = constants
            )
            results[node.id] = result

            validate(node.left, node)
            validate(node.right, node)
        }

        validate(tree, null)
        return RuleTreeValidationReport(results)
    }

    @OptIn(ExperimentalUuidApi::class)
    private class RuleTreeValidationReport(
        val nodeResults: Map<Uuid, RuleNodeValidationResult>
    ) {
        val isValid: Boolean = nodeResults.values.all { it is RuleNodeValidationResult.Ok }

        fun getResult(nodeId: Uuid): RuleNodeValidationResult = nodeResults[nodeId] ?: RuleNodeValidationResult.Ok
    }
}