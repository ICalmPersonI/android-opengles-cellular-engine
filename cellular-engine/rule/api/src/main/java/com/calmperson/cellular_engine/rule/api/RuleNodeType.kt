package com.calmperson.cellular_engine.rule.api

sealed class RuleNodeType(val dataType: DataType, val name: String) {

    companion object {

        fun fromName(name: String): RuleNodeType = when (name) {
            WithSelf::class.simpleName!! -> WithSelf()
            CountNeighbors::class.simpleName!! -> CountNeighbors()
            SumNeighbors::class.simpleName!! -> SumNeighbors()
            Returns::class.simpleName!! -> Returns()
            IsIn::class.simpleName!! -> IsIn()
            Equals::class.simpleName!! -> Equals()
            PlusSelf::class.simpleName!! -> PlusSelf()
            Shl::class.simpleName!! -> Shl()
            Shr::class.simpleName!! -> Shr()
            And::class.simpleName!! -> And()
            Or::class.simpleName!! -> Or()
            Xor::class.simpleName!! -> Xor()
            Not::class.simpleName!! -> Not()
            else -> throw IllegalStateException()
        }

    }
    enum class DataType {
        ARRAY, VALUE, NONE
    }

    sealed class Initialization(dataType: DataType, name: String) : RuleNodeType(dataType, name)
    sealed class Action(dataType: DataType, name: String) : RuleNodeType(dataType, name)
    sealed class Condition(dataType: DataType, name: String) : RuleNodeType(dataType, name)

    class WithSelf() : Initialization(DataType.NONE, WithSelf::class.simpleName!!)
    class CountNeighbors() : Initialization(DataType.NONE, CountNeighbors::class.simpleName!!)
    class SumNeighbors() : Initialization(DataType.NONE, SumNeighbors::class.simpleName!!)

    class IsIn() : Condition(DataType.ARRAY, IsIn::class.simpleName!!)
    class Equals() : Condition(DataType.VALUE, Equals::class.simpleName!!)

    class Returns() : Action(DataType.VALUE, Returns::class.simpleName!!)
    class PlusSelf() : Action(DataType.NONE, PlusSelf::class.simpleName!!)
    class Shl() : Action(DataType.VALUE, Shl::class.simpleName!!)
    class Shr() : Action(DataType.VALUE, Shr::class.simpleName!!)
    class And(): Action(DataType.VALUE, And::class.simpleName!!)
    class Or() : Action(DataType.VALUE, Or::class.simpleName!!)
    class Xor(): Action(DataType.VALUE, Xor::class.simpleName!!)
    class Not(): Action(DataType.NONE, Not::class.simpleName!!)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RuleNodeType

        if (dataType != other.dataType) return false
        if (name != other.name) return false

        return true
    }

    override fun hashCode(): Int {
        var result = dataType.hashCode()
        result = 31 * result + name.hashCode()
        return result
    }
}