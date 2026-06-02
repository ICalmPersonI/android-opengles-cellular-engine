package com.calmperson.rule_registry.rule_view

import java.util.UUID

sealed class RuleViewClickEvent(
    val id: UUID
) {

    class AddLeft(id: UUID) : RuleViewClickEvent(id)
    class RootAddRight(id: UUID): RuleViewClickEvent(id)
    class ActionNodeAddRight(id: UUID) : RuleViewClickEvent(id)
    class ConditionNodeThenBranchAddRight(id: UUID) : RuleViewClickEvent(id)
    class ConditionNodeElseBranchAddRight(id: UUID) : RuleViewClickEvent(id)
    class Edit(id: UUID) : RuleViewClickEvent(id)
    class Delete(id: UUID) : RuleViewClickEvent(id)

}