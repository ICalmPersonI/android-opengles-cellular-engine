package com.calmperson.cellular_engine.rule.api

interface RuleBuilder {
    fun plusSelf(): RuleBuilder

    fun isIn(
        args: List<UByte>,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder,
    ): RuleBuilder

    fun equals(
        arg: UByte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder
    ): RuleBuilder

    fun shl(arg: UByte): RuleBuilder

    fun or(arg: UByte): RuleBuilder

    fun and(arg: UByte): RuleBuilder

    fun build(name: String): Rule
}