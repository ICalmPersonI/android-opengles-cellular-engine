package com.calmperson.rule

import java.util.UUID

sealed class Node(
    val id: UUID = UUID.randomUUID(),
    val template: String,
    var left: Node? = null,
    var right: Node? = null
) {

    open class Action(
        template: String,
        next: Node? = null
    ) : Node(template = template, left = next) {
        var next: Node?
            get() = left
            set(value) { left = value }
    }

    open class Condition(
        condition: String,
        thenBranch: Node? = null,
        elseBranch: Node? = null,
    ) : Node(template = "if ($condition) { %s } else { %s }", left = thenBranch, right = elseBranch) {

        var thenBranch: Node?
            get() = left
            set(value) { left = value }

        var elseBranch: Node?
            get() = right
            set(value) { right = value }
    }

}

class Returns(val arg: Byte) : Node.Action(template = "result = ${arg}u;")

class WithSelf() : Node.Action(template = "result = self;")
class CountNeighbors() : Node.Action(template = "result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);")
class SumNeighbors() : Node.Action(template = "result = nw + n + ne + w + e + sw + s + se;")

class IsIn(
    val arr: ByteArray,
    thenBranch: Node? = null,
    elseBranch: Node? = null
) : Node.Condition(buildCondition(arr), thenBranch, elseBranch) {
    companion object {
        fun buildCondition(arr: ByteArray): String {
            val sb = StringBuilder()
            for (b in arr) {
                sb.append("result == ${b}u").append("||")
            }
            sb.setLength(sb.length - 2)
            return sb.toString()
        }
    }
}
class Equals(
    val arg: Byte,
    thenBranch: Node? = null,
    elseBranch: Node? = null
) : Node.Condition("result == ${arg}u", thenBranch, elseBranch)

class PlusSelf() : Node.Action(template = "result += self & 1u;")
class Shl(val arg: Byte) : Node.Action(template = "result <<= ${arg}u;")
class Shr(val arg: Byte) : Node.Action(template = "result >>= ${arg}u;")
class And(val arg: Byte): Node.Action(template = "result &= ${arg}u;")
class Or(val arg: Byte) : Node.Action(template = "result |= ${arg}u;")
class Xor(val arg: Byte): Node.Action(template = "result ^= ${arg}u;")
class Not(): Node.Action(template = "result ~= result;")