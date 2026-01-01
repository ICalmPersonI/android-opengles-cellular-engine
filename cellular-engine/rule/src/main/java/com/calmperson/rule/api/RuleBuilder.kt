package com.calmperson.rule.api

public interface RuleBuilder<T> {
    public fun plusSelf(): T
    public fun isIn(
        array: ByteArray,
        thenBranch: T,
        elseBranch: T? = null
    ): T
    public fun isEquals(
        arg: Byte,
        thenBranch: T,
        elseBranch: T? = null
    ): T
    public fun shl(arg: Byte): T
    public fun or(arg: Byte): T
    public fun and(arg: Byte): T

    public fun build(): Rule
}