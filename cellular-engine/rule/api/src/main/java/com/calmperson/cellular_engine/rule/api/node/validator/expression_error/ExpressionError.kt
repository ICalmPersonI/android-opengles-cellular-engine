package com.calmperson.cellular_engine.rule.api.node.validator.expression_error

import kotlinx.serialization.Serializable


@Serializable
sealed interface ExpressionError {
    val line: Int
    val column: Int
}

@Serializable
data class SyntaxError(
    override val line: Int,
    override val column: Int,
    val errorType: Type,
    val badToken: String
) : ExpressionError {
    @Serializable
    sealed interface Type {
        @Serializable
        data object UnknownSymbol : Type
        @Serializable
        data object UnexpectedSymbol : Type
        @Serializable
        data object IncompleteExpression : Type
    }
}

@Serializable
data class UnknownFunctionError(
    override val line: Int,
    override val column: Int,
    val functionName: String
) : ExpressionError

@Serializable
data class ArgumentCountMismatchError(
    override val line: Int,
    override val column: Int,
    val functionName: String,
    val expectedCount: Int,
    val actualCount: Int
) : ExpressionError

@Serializable
data class UnknownConstantError(
    override val line: Int,
    override val column: Int,
    val constantName: String
) : ExpressionError

@Serializable
data class ValueOutOfRange(
    override val line: Int,
    override val column: Int,
    val value: Int
) : ExpressionError

@Serializable
data object CriticalError : ExpressionError {
    override val line: Int = 0
    override val column: Int = 0
}
