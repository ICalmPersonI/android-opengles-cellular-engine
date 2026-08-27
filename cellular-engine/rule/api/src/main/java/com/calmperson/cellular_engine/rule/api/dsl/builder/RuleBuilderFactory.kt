package com.calmperson.cellular_engine.rule.api.dsl.builder

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.dsl.RuleNodeValue


interface RuleBuilderFactory {
    fun set(value: RuleNodeValue.Primitive): RuleBuilder
    fun buildEmptyRule(name: String): Rule
}
