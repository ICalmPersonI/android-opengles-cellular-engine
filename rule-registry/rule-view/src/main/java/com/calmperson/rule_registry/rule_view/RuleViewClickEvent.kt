package com.calmperson.rule_registry.rule_view

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
sealed class RuleViewClickEvent(val nodeId: Uuid) {

    sealed class Modification(id: Uuid) : RuleViewClickEvent(id)
    sealed class Expansion(id: Uuid) : RuleViewClickEvent(id)

    class AddNodeLeft(id: Uuid) : Expansion(id)

    class RootAddNodeRight(id: Uuid): Expansion(id)

    class ConditionNodeThenBranchAddNodeRight(id: Uuid) : Expansion(id)

    class ConditionNodeElseBranchAddNodeRight(id: Uuid) : Expansion(id)

    class AddNodeRight(id: Uuid): Expansion(id)

    class Edit(id: Uuid): Modification(id)
    class Delete(id: Uuid) : Modification(id)
    class SwapBranches(id: Uuid) : Modification(id)

}