package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNodeView
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.type
import com.calmperson.cellular_engine.rule.impl.rule_shader.RuleShaderGenerator
import com.calmperson.cellular_engine.rule.impl.validator.RuleTreeValidationReport
import com.calmperson.cellular_engine.rule.impl.validator.RuleTreeValidator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class RuleCompiler(
    private val treeValidator: RuleTreeValidator,
    private val shaderGenerator: RuleShaderGenerator
) {
    @OptIn(ExperimentalUuidApi::class)
    fun compile(
        id: Uuid,
        name: String,
        tree: RuleNode?,
        constants: Map<String, UByte>,
        cellStateColorTable: CellStateColorTable
    ): Rule {
        if (tree == null) {
            return RuleImpl(
                id = id,
                name = name,
                isValid = false,
                view = null,
                tree = null,
                constants = constants,
                cellStateColorTable = cellStateColorTable,
                shader = null
            )
        }

        val validationReport = treeValidator.validateTree(tree,constants.keys)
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
                shaderGenerator.create(constants, tree)
            } else {
                null
            }
        )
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
}