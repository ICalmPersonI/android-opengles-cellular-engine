package com.calmperson.cellular_engine.rule.api.node

import kotlinx.serialization.Serializable

@Serializable
sealed interface RuleNodeType {

    companion object {
        fun fromSimpleClassName(simpleName: String): RuleNodeType? = when (simpleName) {
            Set::class.simpleName!! -> Set
            Action::class.simpleName!! -> Action
            Condition::class.simpleName!! -> Condition
            else -> null
        }
    }

    @Serializable
    data object Set : RuleNodeType
    @Serializable
    data object Action : RuleNodeType
    @Serializable
    data object Condition : RuleNodeType

}
