package com.calmperson.cellular_engine.rule.impl.assembler

import com.calmperson.cellular_engine.rule.api.RuleAssembler

object RuleAssemblerFactory {
    fun create(): RuleAssembler = RuleAssemblerImpl()
}