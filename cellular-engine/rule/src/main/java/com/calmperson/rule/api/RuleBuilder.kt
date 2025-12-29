package com.calmperson.rule.api

public interface RuleBuilder<T> {
    public fun plusSelf(): T
    public fun isIn(
        array: ByteArray,
        thenBranch: T,
        elseBranch: T
    ): T
    public fun shl(value: Byte): T
    public fun or(value: Byte): T

    public fun build(): Rule
}