package com.calmperson.cellular_engine.rule.assembler.impl

import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory
import com.calmperson.cellular_engine.rule.assember.api.RuleAssembler

object RuleAssemblerFactory {
    fun create(
        cellStateColorTableFactory: CellStateColorTableFactory,
        ruleNodeValidator: RuleNodeValidator,
        ruleCompiler: RuleCompiler
    ): RuleAssembler {
        return RuleAssemblerImpl(
            cellStateColorTableFactory = cellStateColorTableFactory,
            ruleNodeValidator = ruleNodeValidator,
            ruleCompiler = ruleCompiler
        )
    }
}