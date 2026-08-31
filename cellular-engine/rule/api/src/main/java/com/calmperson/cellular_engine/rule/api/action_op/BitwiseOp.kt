package com.calmperson.cellular_engine.rule.api.action_op

import kotlinx.serialization.Serializable

@Serializable
sealed class BitwiseOp(override val symbol: String): ActionOp {
    @Serializable data object Shl : BitwiseOp("<<")
    @Serializable data object Shr : BitwiseOp(">>")
    @Serializable data object Or : BitwiseOp("|")
    @Serializable data object And : BitwiseOp("&")
    @Serializable data object Xor : BitwiseOp("^")
}