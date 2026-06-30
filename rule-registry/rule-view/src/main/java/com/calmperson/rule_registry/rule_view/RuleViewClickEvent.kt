package com.calmperson.rule_registry.rule_view


sealed class RuleViewClickEvent(val nodeId: Int) {

    sealed class Structural(id: Int) : RuleViewClickEvent(id)
    sealed class Mutation(id: Int) : RuleViewClickEvent(id)

    class AddLeft(id: Int) : Mutation(id)
    class RootAddRight(id: Int): Mutation(id)
    class ActionNodeAddRight(id: Int) : Mutation(id)
    class ConditionNodeThenBranchAddRight(id: Int) : Mutation(id)
    class ConditionNodeElseBranchAddRight(id: Int) : Mutation(id)
    class Replace(id: Int) : Mutation(id)

    class Delete(id: Int) : Structural(id)
    class SwapBranches(id: Int) : Structural(id)

}