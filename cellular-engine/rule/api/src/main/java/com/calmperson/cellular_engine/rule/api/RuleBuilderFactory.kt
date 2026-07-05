package com.calmperson.cellular_engine.rule.api

interface RuleBuilderFactory {
    fun withSelf(): RuleBuilder
    fun countNeighbors(): RuleBuilder
    fun sumNeighbors(): RuleBuilder
    fun returns(arg: UByte): RuleBuilder
    fun buildEmptyRule(name: String): Rule
}