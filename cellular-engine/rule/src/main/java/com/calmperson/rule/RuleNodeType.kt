package com.calmperson.rule

sealed class RuleNodeType() {
    sealed class Initialization() : RuleNodeType()
    sealed class Action() : RuleNodeType()
    sealed class Condition() : RuleNodeType()

    class WithSelf() : Initialization()
    class CountNeighbors() : Initialization()
    class SumNeighbors() : Initialization()

    class IsIn() : Condition()
    class Equals() : Condition()

    class Returns() : Action()
    class PlusSelf() : Action()
    class Shl() : Action()
    class Shr() : Action()
    class And(): Action()
    class Or() : Action()
    class Xor(): Action()
    class Not(): Action()
}