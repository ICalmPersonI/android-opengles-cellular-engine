package com.calmperson.rule_registry.rule_view


sealed class RuleViewClickEvent(
    val nodeId: Long,
    val isConditionNode: Boolean
) {
    class AddLeft(id: Long, isConditionNode: Boolean) : RuleViewClickEvent(id, isConditionNode)
    class RootAddRight(id: Long, isConditionNode: Boolean): RuleViewClickEvent(id, isConditionNode)
    class ActionNodeAddRight(id: Long, isConditionNode: Boolean) : RuleViewClickEvent(id, isConditionNode)
    class ConditionNodeThenBranchAddRight(id: Long, isConditionNode: Boolean) : RuleViewClickEvent(id, isConditionNode)
    class ConditionNodeElseBranchAddRight(id: Long, isConditionNode: Boolean) : RuleViewClickEvent(id, isConditionNode)
    class Edit(id: Long, isConditionNode: Boolean) : RuleViewClickEvent(id, isConditionNode)
    class Delete(id: Long, isConditionNode: Boolean) : RuleViewClickEvent(id, isConditionNode)
    class SwapBranches(id: Long, isConditionNode: Boolean) : RuleViewClickEvent(id, isConditionNode)

}