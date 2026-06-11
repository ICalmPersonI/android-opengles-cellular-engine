package com.calmperson.rule_registry.rule_view


sealed class RuleViewClickEvent(
    val id: Long
) {

    class AddLeft(id: Long) : RuleViewClickEvent(id)
    class RootAddRight(id: Long): RuleViewClickEvent(id)
    class ActionNodeAddRight(id: Long) : RuleViewClickEvent(id)
    class ConditionNodeThenBranchAddRight(id: Long) : RuleViewClickEvent(id)
    class ConditionNodeElseBranchAddRight(id: Long) : RuleViewClickEvent(id)
    class Edit(id: Long) : RuleViewClickEvent(id)
    class Delete(id: Long) : RuleViewClickEvent(id)

}