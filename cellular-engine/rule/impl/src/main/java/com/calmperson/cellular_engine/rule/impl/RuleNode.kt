package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.impl.RuleNodeIdGenerator.nextId

internal sealed class RuleNode(
    val id: Int = nextId(),
    var version: Int = 0,
    val template: String,
    val type: RuleNodeType,
    var left: RuleNode? = null,
    var right: RuleNode? = null
) {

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

    sealed class Initialization(
        id: Int,
        version: Int = 0,
        template: String,
        type: RuleNodeType,
        next: RuleNode? = null
    ) : RuleNode(
        id = id,
        version = version,
        template = template,
        type = type,
        left = next
    ) {
        var next: RuleNode?
            get() = left
            set(value) { left = value }
    }

    sealed class Action(
        id: Int,
        version: Int = 0,
        template: String,
        type: RuleNodeType,
        next: RuleNode? = null
    ) : RuleNode(
        id = id,
        version = version,
        template = template,
        type = type,
        left = next
    ) {
        var next: RuleNode?
            get() = left
            set(value) { left = value }
    }

    sealed class Condition(
        id: Int,
        version: Int = 0,
        condition: String,
        type: RuleNodeType,
        thenBranch: RuleNode? = null,
        elseBranch: RuleNode? = null,
    ) : RuleNode(
        id = id,
        version = version,
        template = "if ($condition) { %s } else { %s }",
        type = type,
        left = thenBranch,
        right = elseBranch
    ) {

        var thenBranch: RuleNode?
            get() = left
            set(value) { left = value }

        var elseBranch: RuleNode?
            get() = right
            set(value) { right = value }
    }

    class WithSelf(id: Int = nextId(), version: Int = 0) : Initialization(id = id, version = version, template = "result = self;", type = RuleNodeType.WithSelf())
    class CountNeighbors(id: Int = nextId(), version: Int = 0) : Initialization(id = id, version = version, template = "result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);", type = RuleNodeType.CountNeighbors())
    class SumNeighbors(id: Int = nextId(), version: Int = 0) : Initialization(id = id, version = version, template = "result = nw + n + ne + w + e + sw + s + se;", type = RuleNodeType.SumNeighbors())

    class IsIn(
        id: Int = nextId(),
        version: Int = 0,
        val args: List<UByte>,
        thenBranch: RuleNode? = null,
        elseBranch: RuleNode? = null
    ) : Condition(
        id = id,
        version = version,
        condition = buildCondition(args),
        type = RuleNodeType.IsIn(),
        thenBranch = thenBranch,
        elseBranch = elseBranch
    ) {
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
    class Equals(
        id: Int = nextId(),
        version: Int = 0,
        val arg: UByte,
        thenBranch: RuleNode? = null,
        elseBranch: RuleNode? = null
    ) : Condition(
        id = id,
        version = version,
        condition = "result == ${arg}u",
        type = RuleNodeType.Equals(),
        thenBranch = thenBranch,
        elseBranch = elseBranch
    )

    class Returns(id: Int = nextId(), version: Int = 0, val arg: UByte) : Action(id = id, version = version, template = "result = ${arg}u;", type = RuleNodeType.Returns())
    class PlusSelf(id: Int = nextId(), version: Int = 0) : Action(id = id, version = version, template = "result += self & 1u;", type = RuleNodeType.PlusSelf())
    class Shl(id: Int = nextId(), version: Int = 0, val arg: UByte) : Action(id = id, version = version, template = "result <<= ${arg}u;", type = RuleNodeType.Shl())
    class Shr(id: Int = nextId(), version: Int = 0, val arg: UByte) : Action(id = id, version = version, template = "result >>= ${arg}u;", type = RuleNodeType.Shr())
    class And(id: Int = nextId(), version: Int = 0, val arg: UByte): Action(id = id, version = version, template = "result &= ${arg}u;", type = RuleNodeType.And())
    class Or(id: Int = nextId(), version: Int = 0, val arg: UByte) : Action(id = id, version = version, template = "result |= ${arg}u;", type = RuleNodeType.Or())
    class Xor(id: Int = nextId(), version: Int = 0, val arg: UByte): Action(id = id, version = version, template = "result ^= ${arg}u;", type = RuleNodeType.Xor())
    class Not(id: Int = nextId(), version: Int = 0): Action(id = id, version = version, template = "result ~= result;", type = RuleNodeType.Not())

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
