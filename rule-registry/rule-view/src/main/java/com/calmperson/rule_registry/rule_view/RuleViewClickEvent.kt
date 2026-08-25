package com.calmperson.rule_registry.rule_view

import com.calmperson.cellular_engine.rule.api.RuleNodeType


sealed class RuleViewClickEvent(val nodeId: Int) {

    sealed class Modification(id: Int) : RuleViewClickEvent(id)
    sealed class Expansion(id: Int) : RuleViewClickEvent(id)

    class AddNodeLeft(id: Int, val nodeType: RuleNodeType) : Expansion(id)

    class RootAddNodeRight(id: Int, val nodeType: RuleNodeType): Expansion(id)

    class ConditionNodeThenBranchAddNodeRight(id: Int, val nodeType: RuleNodeType) : Expansion(id)

    class ConditionNodeElseBranchAddNodeRight(id: Int, val nodeType: RuleNodeType) : Expansion(id)

    class AddNodeRight(id: Int, val nodeType: RuleNodeType): Expansion(id)

    class Edit(id: Int): Modification(id)
    class Delete(id: Int) : Modification(id)
    class SwapBranches(id: Int) : Modification(id)

}