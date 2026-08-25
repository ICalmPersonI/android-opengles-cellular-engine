package com.calmperson.cellular_engine.rule.api



interface RuleBuilderFactory {
    fun set(value: RuleNodeValue.Primitive): RuleBuilder
    fun buildEmptyRule(name: String): Rule
}
