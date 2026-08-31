package com.calmperson.rule_registry.rule_view

import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
sealed class RuleViewClickEvent(val nodeId: Uuid) {

    sealed class Modification(id: Uuid) : RuleViewClickEvent(id)
    sealed class Expansion(id: Uuid) : RuleViewClickEvent(id)

    class AddNodeLeft(id: Uuid, val nodeType: RuleNodeType) : Expansion(id)

    class RootAddNodeRight(id: Uuid, val nodeType: RuleNodeType): Expansion(id)

    class ConditionNodeThenBranchAddNodeRight(id: Uuid, val nodeType: RuleNodeType) : Expansion(id)

    class ConditionNodeElseBranchAddNodeRight(id: Uuid, val nodeType: RuleNodeType) : Expansion(id)

    class AddNodeRight(id: Uuid, val nodeType: RuleNodeType): Expansion(id)

    class Edit(id: Uuid): Modification(id)
    class Delete(id: Uuid) : Modification(id)
    class SwapBranches(id: Uuid) : Modification(id)

}