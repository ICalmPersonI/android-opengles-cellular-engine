package com.calmperson.rule

import java.util.concurrent.atomic.AtomicLong


private val counter = AtomicLong(1L)

fun nextId(): Long {
    return counter.getAndIncrement()
}

sealed class Node(
    val id: Long = nextId(),
    val template: String,
    var left: Node? = null,
    var right: Node? = null
) {

    sealed class Action(
        id: Long,
        template: String,
        next: Node? = null
    ) : Node(
        id = id,
        template = template,
        left = next
    ) {
        var next: Node?
            get() = left
            set(value) { left = value }
    }

    sealed class Condition(
        id: Long,
        condition: String,
        thenBranch: Node? = null,
        elseBranch: Node? = null,
    ) : Node(
        id = id,
        template = "if ($condition) { %s } else { %s }",
        left = thenBranch,
        right = elseBranch
    ) {

        var thenBranch: Node?
            get() = left
            set(value) { left = value }

        var elseBranch: Node?
            get() = right
            set(value) { right = value }
    }

}

class Returns(id: Long = nextId(), val arg: UByte) : Node.Action(id = id, template = "result = ${arg}u;")

class WithSelf(id: Long = nextId()) : Node.Action(id = id, template = "result = self;")
class CountNeighbors(id: Long = nextId()) : Node.Action(id = id, template = "result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);")
class SumNeighbors(id: Long = nextId()) : Node.Action(id = id, template = "result = nw + n + ne + w + e + sw + s + se;")

class IsIn(
    id: Long = nextId(),
    val args: List<UByte>,
    thenBranch: Node? = null,
    elseBranch: Node? = null
) : Node.Condition(
    id = id,
    condition = buildCondition(args),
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
    thenBranch: Node? = null,
    elseBranch: Node? = null
) : Node.Condition(
    id = id,
    condition = "result == ${arg}u",
    thenBranch = thenBranch,
    elseBranch = elseBranch
)

class PlusSelf(id: Long = nextId()) : Node.Action(id = id, template = "result += self & 1u;")
class Shl(id: Long = nextId(), val arg: UByte) : Node.Action(id = id, template = "result <<= ${arg}u;")
class Shr(id: Long = nextId(), val arg: UByte) : Node.Action(id = id, template = "result >>= ${arg}u;")
class And(id: Long = nextId(), val arg: UByte): Node.Action(id = id, template = "result &= ${arg}u;")
class Or(id: Long = nextId(), val arg: UByte) : Node.Action(id = id, template = "result |= ${arg}u;")
class Xor(id: Long = nextId(), val arg: UByte): Node.Action(id = id, template = "result ^= ${arg}u;")
class Not(id: Long = nextId()): Node.Action(id = id, template = "result ~= result;")

fun Node?.copy(): Node? = when (this) {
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