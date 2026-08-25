package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleBuilder
import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.api.RuleNodeValue
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleNode
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

object RuleBuilderFactoryImpl : RuleBuilderFactory {

    override fun set(value: RuleNodeValue.Primitive): RuleBuilder {
        return RuleBuilderImpl(RuleNode.Initialization(expression = value.value))
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun buildEmptyRule(name: String): Rule = RuleImpl(
        id = Uuid.random(),
        name = name,
        tree = null,
        constants = emptyMap()
    )

}