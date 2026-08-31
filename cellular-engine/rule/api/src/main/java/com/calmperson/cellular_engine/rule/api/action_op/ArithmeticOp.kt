package com.calmperson.cellular_engine.rule.api.action_op

import kotlinx.serialization.Serializable

@Serializable
sealed class ArithmeticOp(override val symbol: String) : ActionOp {
    @Serializable data object Plus : ArithmeticOp("+")
    @Serializable data object Minus : ArithmeticOp("-")
    @Serializable data object Multiply : ArithmeticOp("*")
    @Serializable data object Divide : ArithmeticOp("/")
    @Serializable data object Mod : ArithmeticOp("%")
}