package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.impl.RuleNodeIdGenerator.nextId

internal sealed class RuleTreeNode(
    val id: Long = nextId(),
    val template: String,
    val type: RuleNodeType,
    var left: RuleTreeNode? = null,
    var right: RuleTreeNode? = null
) {

    sealed class Initialization(
        id: Long,
        template: String,
        type: RuleNodeType,
        next: RuleTreeNode? = null
    ) : RuleTreeNode(
        id = id,
        template = template,
        type = type,
        left = next
    ) {
        var next: RuleTreeNode?
            get() = left
            set(value) { left = value }
    }

    sealed class Action(
        id: Long,
        template: String,
        type: RuleNodeType,
        next: RuleTreeNode? = null
    ) : RuleTreeNode(
        id = id,
        template = template,
        type = type,
        left = next
    ) {
        var next: RuleTreeNode?
            get() = left
            set(value) { left = value }
    }

    sealed class Condition(
        id: Long,
        condition: String,
        type: RuleNodeType,
        thenBranch: RuleTreeNode? = null,
        elseBranch: RuleTreeNode? = null,
    ) : RuleTreeNode(
        id = id,
        template = "if ($condition) { %s } else { %s }",
        type = type,
        left = thenBranch,
        right = elseBranch
    ) {

        var thenBranch: RuleTreeNode?
            get() = left
            set(value) { left = value }

        var elseBranch: RuleTreeNode?
            get() = right
            set(value) { right = value }
    }

    class WithSelf(id: Long = nextId()) : Initialization(id = id, template = "result = self;", type = RuleNodeType.WithSelf())
    class CountNeighbors(id: Long = nextId()) : Initialization(id = id, template = "result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);", type = RuleNodeType.CountNeighbors())
    class SumNeighbors(id: Long = nextId()) : Initialization(id = id, template = "result = nw + n + ne + w + e + sw + s + se;", type = RuleNodeType.SumNeighbors())

    class IsIn(
        id: Long = nextId(),
        val args: List<UByte>,
        thenBranch: RuleTreeNode? = null,
        elseBranch: RuleTreeNode? = null
    ) : Condition(
        id = id,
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
        id: Long = nextId(),
        val arg: UByte,
        thenBranch: RuleTreeNode? = null,
        elseBranch: RuleTreeNode? = null
    ) : Condition(
        id = id,
        condition = "result == ${arg}u",
        type = RuleNodeType.Equals(),
        thenBranch = thenBranch,
        elseBranch = elseBranch
    )

    class Returns(id: Long = nextId(), val arg: UByte) : Action(id = id, template = "result = ${arg}u;", type = RuleNodeType.Returns())
    class PlusSelf(id: Long = nextId()) : Action(id = id, template = "result += self & 1u;", type = RuleNodeType.PlusSelf())
    class Shl(id: Long = nextId(), val arg: UByte) : Action(id = id, template = "result <<= ${arg}u;", type = RuleNodeType.Shl())
    class Shr(id: Long = nextId(), val arg: UByte) : Action(id = id, template = "result >>= ${arg}u;", type = RuleNodeType.Shr())
    class And(id: Long = nextId(), val arg: UByte): Action(id = id, template = "result &= ${arg}u;", type = RuleNodeType.And())
    class Or(id: Long = nextId(), val arg: UByte) : Action(id = id, template = "result |= ${arg}u;", type = RuleNodeType.Or())
    class Xor(id: Long = nextId(), val arg: UByte): Action(id = id, template = "result ^= ${arg}u;", type = RuleNodeType.Xor())
    class Not(id: Long = nextId()): Action(id = id, template = "result ~= result;", type = RuleNodeType.Not())

    internal companion object {

        fun RuleTreeNode?.copy(): RuleTreeNode? = when (this) {
            is And -> And(id, arg)
            is CountNeighbors -> CountNeighbors(id)
            is Not -> Not(id)
            is Or -> Or(id, arg)
            is PlusSelf -> PlusSelf(id)
            is Returns -> Returns(id, arg)
            is Shl -> Shl(id, arg)
            is Shr -> Shr(id, arg)
            is SumNeighbors -> SumNeighbors(id)
            is WithSelf -> WithSelf(id)
            is Xor -> Xor(id, arg)
            is Equals -> Equals(id, arg)
            is IsIn -> IsIn(id, args)
            null -> null
        }

    }

}
