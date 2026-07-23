package com.calmperson.cellular_engine.rule.api

import kotlinx.serialization.Serializable

@Serializable
sealed class RuleNodeType() {
    abstract val dataType: DataType
    abstract val name: String

    companion object {

        fun fromName(name: String): RuleNodeType = when (name) {
            WithSelf::class.simpleName!! -> WithSelf
            CountNeighbors::class.simpleName!! -> CountNeighbors
            SumNeighbors::class.simpleName!! -> SumNeighbors
            Returns::class.simpleName!! -> Returns
            IsIn::class.simpleName!! -> IsIn
            Equals::class.simpleName!! -> Equals
            PlusSelf::class.simpleName!! -> PlusSelf
            Shl::class.simpleName!! -> Shl
            Shr::class.simpleName!! -> Shr
            And::class.simpleName!! -> And
            Or::class.simpleName!! -> Or
            Xor::class.simpleName!! -> Xor
            Not::class.simpleName!! -> Not
            else -> throw IllegalStateException()
        }

    }
    enum class DataType {
        ARRAY, VALUE, NONE
    }

    @Serializable
    sealed class Initialization() : RuleNodeType()
    @Serializable
    sealed class Action() : RuleNodeType()
    @Serializable
    sealed class Condition() : RuleNodeType()

    @Serializable
    data object WithSelf : Initialization() {
        override val dataType: DataType = DataType.NONE
        override val name: String = WithSelf::class.simpleName!!
    }
    @Serializable
    data object CountNeighbors : Initialization() {
        override val dataType: DataType = DataType.NONE
        override val name: String = CountNeighbors::class.simpleName!!
    }
    @Serializable
    data object SumNeighbors : Initialization(){
        override val dataType: DataType = DataType.NONE
        override val name: String = SumNeighbors::class.simpleName!!
    }

    @Serializable
    data object IsIn : Condition() {
        override val dataType: DataType = DataType.ARRAY
        override val name: String = IsIn::class.simpleName!!
    }
    @Serializable
    data object Equals : Condition() {
        override val dataType: DataType = DataType.VALUE
        override val name: String = Equals::class.simpleName!!
    }

    @Serializable
    data object Returns : Action() {
        override val dataType: DataType = DataType.VALUE
        override val name: String = Returns::class.simpleName!!
    }
    @Serializable
    data object PlusSelf : Action() {
        override val dataType: DataType = DataType.NONE
        override val name: String = PlusSelf::class.simpleName!!
    }
    @Serializable
    data object Shl : Action() {
        override val dataType: DataType = DataType.VALUE
        override val name: String = Shl::class.simpleName!!
    }
    @Serializable
    data object Shr : Action() {
        override val dataType: DataType = DataType.VALUE
        override val name: String = Shr::class.simpleName!!
    }
    @Serializable
    data object And : Action() {
        override val dataType: DataType = DataType.VALUE
        override val name: String = And::class.simpleName!!
    }
    @Serializable
    data object Or : Action() {
        override val dataType: DataType = DataType.VALUE
        override val name: String = Or::class.simpleName!!
    }
    @Serializable
    data object Xor : Action() {
        override val dataType: DataType = DataType.VALUE
        override val name: String = Xor::class.simpleName!!
    }
    @Serializable
    data object Not : Action() {
        override val dataType: DataType = DataType.NONE
        override val name: String = Not::class.simpleName!!
    }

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
