package com.calmperson.cellular_engine.rule.api.node

import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
sealed interface RuleNodeSpec {

    companion object {
        fun RuleNodeSpec.copySpec(): RuleNodeSpec = when (this) {
            is Action -> copy()
            is Condition -> copy()
            is Set -> copy()
        }
    }

    val id: Uuid
    val version: Int
    val expression: String
    val nodeType: RuleNodeType

    @Serializable
    data class Set(
        override val id: Uuid,
        override val expression: String,
        override val version: Int = 0
    ) : RuleNodeSpec {
        override val nodeType: RuleNodeType = RuleNodeType.Set
    }

    @Serializable
    data class Condition(
        override val id: Uuid,
        override val expression: String,
        override val version: Int = 0
    ) : RuleNodeSpec {
        override val nodeType: RuleNodeType = RuleNodeType.Condition
    }

    @Serializable
    data class Action(
        override val id: Uuid,
        val op: ActionOp,
        override val expression: String,
        override val version: Int = 0
    ) : RuleNodeSpec {
        override val nodeType: RuleNodeType = RuleNodeType.Action
    }

}