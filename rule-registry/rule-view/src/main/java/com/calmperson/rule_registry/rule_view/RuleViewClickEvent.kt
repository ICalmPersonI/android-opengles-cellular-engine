package com.calmperson.rule_registry.rule_view


sealed class RuleViewClickEvent(val nodeId: Long) {

    sealed class Structural(id: Long) : RuleViewClickEvent(id)
    sealed class Mutation(id: Long) : RuleViewClickEvent(id)

    class AddLeft(id: Long) : Mutation(id)
    class RootAddRight(id: Long): Mutation(id)
    class ActionNodeAddRight(id: Long) : Mutation(id)
    class ConditionNodeThenBranchAddRight(id: Long) : Mutation(id)
    class ConditionNodeElseBranchAddRight(id: Long) : Mutation(id)
    class Replace(id: Long) : Mutation(id)

    class Delete(id: Long) : Structural(id)
    class SwapBranches(id: Long) : Structural(id)

}