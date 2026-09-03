package com.calmperson.cellular_engine.rule.builder.api

import com.calmperson.cellular_engine.rule.api.Rule


interface RuleBuilderFactory {
    fun set(value: RuleBuilderValue.Primitive): RuleBuilder
    fun buildEmptyRule(name: String): Rule
}
