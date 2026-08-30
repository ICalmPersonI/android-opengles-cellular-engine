package com.calmperson.cellular_engine.rule.impl.assembler

import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory
import com.calmperson.cellular_engine.rule.impl.RuleCompiler
import com.calmperson.cellular_engine.rule.impl.expression.ExpressionValidatorImpl
import com.calmperson.cellular_engine.rule.impl.expression.Int2UintExpressionReplacerImpl
import com.calmperson.cellular_engine.rule.impl.rule_shader.RuleShaderGenerator
import com.calmperson.cellular_engine.rule.impl.validator.RuleTreeValidator

object RuleAssemblerFactory {
    fun create(
        cellStateColorTableFactory: CellStateColorTableFactory
    ): RuleAssembler {
        val validator = RuleTreeValidator(ExpressionValidatorImpl())
        return RuleAssemblerImpl(
            cellStateColorTableFactory = cellStateColorTableFactory,
            ruleTreeValidator = validator,
            ruleCompiler = RuleCompiler(
                treeValidator = validator,
                shaderGenerator = RuleShaderGenerator(Int2UintExpressionReplacerImpl())
            )
        )
    }
}