package com.calmperson.cellular_engine.rule.api


sealed interface RuleNodeSpec {

    data class Initialization(
        val expression: String
    ) : RuleNodeSpec

    data class Condition(
        val condition: String
    ) : RuleNodeSpec

    data class Action(
        val op: ActionOp,
        val expression: String
    ) : RuleNodeSpec

}