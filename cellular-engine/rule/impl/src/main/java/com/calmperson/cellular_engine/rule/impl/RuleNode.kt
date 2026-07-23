package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.impl.RuleNodeIdGenerator.nextId
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
internal sealed class RuleNode() {

    abstract val id: Int
    abstract var version: Int
    abstract val template: String
    abstract val nodeType: RuleNodeType
    abstract var left: RuleNode?
    abstract var right: RuleNode?

    val data: String
        get() = when (this) {
            is CountNeighbors -> ""
            is SumNeighbors -> ""
            is WithSelf -> ""
            is And -> arg.toString()
            is Not -> ""
            is Or -> arg.toString()
            is PlusSelf -> ""
            is Returns -> arg.toString()
            is Shl -> arg.toString()
            is Shr -> arg.toString()
            is Xor -> arg.toString()
            is Equals -> arg.toString()
            is IsIn -> args.joinToString()
        }

    @Serializable
    sealed class Initialization() : RuleNode() {
        var next: RuleNode?
            get() = left
            set(value) { left = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null
    }
    @Serializable
    sealed class Action() : RuleNode() {
        var next: RuleNode?
            get() = left
            set(value) { left = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null
    }
    @Serializable
    sealed class Condition() : RuleNode() {
        var thenBranch: RuleNode?
            get() = left
            set(value) { left = value }

        var elseBranch: RuleNode?
            get() = right
            set(value) { right = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null
    }

    @Serializable
    data class WithSelf(@Transient override val id: Int = nextId(), override var version: Int = 0) : Initialization() {
        override val template: String = "result = self;"
        override val nodeType: RuleNodeType = RuleNodeType.WithSelf
    }
    @Serializable
    data class CountNeighbors(@Transient override val id: Int = nextId(), override var version: Int = 0) : Initialization() {
        override val template: String = "result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);"
        override val nodeType: RuleNodeType = RuleNodeType.CountNeighbors
    }
    @Serializable
    data class SumNeighbors(@Transient override val id: Int = nextId(), override var version: Int = 0) : Initialization() {
        override val template: String = "result = nw + n + ne + w + e + sw + s + se;"
        override val nodeType: RuleNodeType = RuleNodeType.SumNeighbors
    }

    @Serializable
    data class IsIn(
        @Transient override val id: Int = nextId(),
        override var version: Int = 0,
        val args: List<UByte>
    ) : Condition() {

        override val template: String = "if (${buildCondition(args)}) { %s } else { %s }"
        override val nodeType: RuleNodeType = RuleNodeType.IsIn

        companion object {
            fun buildCondition(args: List<UByte>): String {
                val sb = StringBuilder()
                for (b in args) {
                    sb.append("result == ${b}u").append("||")
                }
                sb.setLength(sb.length - 2)
                return sb.toString()
            }
        }
    }
    @Serializable
    data class Equals(
        @Transient override val id: Int = nextId(),
        override var version: Int = 0,
        val arg: UByte
    ) : Condition() {
        override val template: String = "if (result == ${arg}u) { %s } else { %s }"
        override val nodeType: RuleNodeType = RuleNodeType.Equals
    }

    @Serializable
    data class Returns(@Transient override val id: Int = nextId(), override var version: Int = 0, val arg: UByte) : Action() {
        override val template: String = "result = ${arg}u;"
        override val nodeType: RuleNodeType = RuleNodeType.Returns
    }
    @Serializable
    data class PlusSelf(@Transient override val id: Int = nextId(), override var version: Int = 0) : Action() {
        override val template: String = "result += self & 1u;"
        override val nodeType: RuleNodeType = RuleNodeType.PlusSelf
    }
    @Serializable
    data class Shl(@Transient override val id: Int = nextId(), override var version: Int = 0, val arg: UByte) : Action() {
        override val template: String = "result <<= ${arg}u;"
        override val nodeType: RuleNodeType = RuleNodeType.Shl
    }
    @Serializable
    data class Shr(@Transient override val id: Int = nextId(), override var version: Int = 0, val arg: UByte) : Action() {
        override val template: String = "result >>= ${arg}u;"
        override val nodeType: RuleNodeType = RuleNodeType.Shr
    }
    @Serializable
    data class And(@Transient override val id: Int = nextId(), override var version: Int = 0, val arg: UByte): Action() {
        override val template: String = "result &= ${arg}u;"
        override val nodeType: RuleNodeType = RuleNodeType.And
    }
    @Serializable
    data class Or(@Transient override val id: Int = nextId(), override var version: Int = 0, val arg: UByte) : Action() {
        override val template: String = "result |= ${arg}u;"
        override val nodeType: RuleNodeType = RuleNodeType.Or
    }
    @Serializable
    data class Xor(@Transient override val id: Int = nextId(), override var version: Int = 0, val arg: UByte): Action() {
        override val template: String = "result ^= ${arg}u;"
        override val nodeType: RuleNodeType = RuleNodeType.Xor
    }
    @Serializable
    data class Not(@Transient override val id: Int = nextId(), override var version: Int = 0): Action() {
        override val template: String = "result ~= result;"
        override val nodeType: RuleNodeType = RuleNodeType.Not
    }

    internal companion object {

        fun RuleNode?.copyNode(id: Int? = null): RuleNode? = when (this) {
            is And -> And(id ?: this.id, version, arg)
            is CountNeighbors -> CountNeighbors(id ?: this.id, version)
            is Not -> Not(id ?: this.id, version)
            is Or -> Or(id ?: this.id, version, arg)
            is PlusSelf -> PlusSelf(id ?: this.id, version)
            is Returns -> Returns(id ?: this.id, version, arg)
            is Shl -> Shl(id ?: this.id, version, arg)
            is Shr -> Shr(id ?: this.id, version, arg)
            is SumNeighbors -> SumNeighbors(id ?: this.id, version)
            is WithSelf -> WithSelf(id ?: this.id, version)
            is Xor -> Xor(id ?: this.id, version, arg)
            is Equals -> Equals(id ?: this.id, version, arg)
            is IsIn -> IsIn(id ?: this.id, version, args)
            null -> null
        }

    }

}
