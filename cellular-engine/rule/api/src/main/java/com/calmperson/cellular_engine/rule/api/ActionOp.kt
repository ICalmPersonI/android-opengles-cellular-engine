package com.calmperson.cellular_engine.rule.api

import kotlinx.serialization.Serializable

@Serializable
sealed interface ActionOp {

    val symbol: String
}