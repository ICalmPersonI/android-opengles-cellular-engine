package com.calmperson.cellular_engine.rule.compiler.api

sealed interface RuleToken {

    val start: Int
    val endExclusive: Int

    data class Keyword(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken

    data class Constant(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
    data class Function(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken

    data class StructField(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
    data class Definition(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
    data class State(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken

    data class Number(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
    data class Comment(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
    data class Operator(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
    data class Punctuation(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
    data class Color(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken

    data class Unknown(
        override val start: Int,
        override val endExclusive: Int
    ) : RuleToken
}