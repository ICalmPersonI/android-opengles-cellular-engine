package com.calmperson.cellular_engine.rule.builder.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilder
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class RuleBuilderFactoryImpl(
    private val cellStateColorTableFactory: CellStateColorTableFactory,
    private val ruleCompiler: RuleCompiler
) : RuleBuilderFactory {

    override fun set(value: RuleBuilderValue.Primitive): RuleBuilder {
        return RuleBuilderImpl(
            root = RuleNodeSpec.Set(id = Uuid.random(), expression = value.value),
            ruleCompiler = ruleCompiler
        )
    }

    override fun buildEmptyRule(name: String): Rule = ruleCompiler.compile(
        id = Uuid.random(),
        name = name,
        preorder = emptyList(),
        constants = emptyMap(),
        cellStateColorTable = cellStateColorTableFactory.create()
    )

}