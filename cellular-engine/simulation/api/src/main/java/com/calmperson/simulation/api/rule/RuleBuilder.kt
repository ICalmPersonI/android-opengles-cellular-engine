package com.calmperson.simulation.api.rule

public interface RuleBuilder {

    public fun withSelf(): RuleBuilder
    public fun countNeighbors(): RuleBuilder
    public fun sumNeighbors(): RuleBuilder
    public fun returns(value: Byte): RuleBuilder

    public fun plusSelf(): RuleBuilder
    public fun isIn(
        array: ByteArray,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder? = null
    ): RuleBuilder
    public fun isEquals(
        arg: Byte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder? = null
    ): RuleBuilder
    public fun shl(arg: Byte): RuleBuilder
    public fun or(arg: Byte): RuleBuilder
    public fun and(arg: Byte): RuleBuilder

    public fun build(): Rule
}