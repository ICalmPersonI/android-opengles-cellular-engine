package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.dsl.builder.RuleBuilder
import com.calmperson.cellular_engine.rule.api.dsl.builder.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.api.dsl.RuleNodeValue
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.cell_state_color_table.CellStateColorTableFactoryImpl
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
object RuleBuilderFactoryImpl : RuleBuilderFactory {

    override fun set(value: RuleNodeValue.Primitive): RuleBuilder {
        return RuleBuilderImpl(RuleNode.Initialization(expression = value.value))
    }

    override fun buildEmptyRule(name: String): Rule = RuleImpl(
        id = Uuid.random(),
        name = name,
        tree = null,
        constants = emptyMap(),
        cellStateColorTable = CellStateColorTableFactoryImpl.create()
    )

}