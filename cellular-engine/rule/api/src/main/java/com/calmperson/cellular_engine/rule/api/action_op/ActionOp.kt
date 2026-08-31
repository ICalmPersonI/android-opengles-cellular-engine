package com.calmperson.cellular_engine.rule.api.action_op

import kotlinx.serialization.Serializable

@Serializable
sealed interface ActionOp {

    val symbol: String
}