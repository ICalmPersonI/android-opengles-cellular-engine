package com.calmperson.simulation.api.simulation.rule

interface RuleBuilder {

    fun withSelf(): RuleBuilder
    fun countNeighbors(): RuleBuilder
    fun sumNeighbors(): RuleBuilder
    fun returns(value: Byte): RuleBuilder

    fun plusSelf(): RuleBuilder
    fun isIn(
        array: ByteArray,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder? = null
    ): RuleBuilder
    fun isEquals(
        arg: Byte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder? = null
    ): RuleBuilder
    fun shl(arg: Byte): RuleBuilder
    fun or(arg: Byte): RuleBuilder
    fun and(arg: Byte): RuleBuilder

    fun build(): Rule
}