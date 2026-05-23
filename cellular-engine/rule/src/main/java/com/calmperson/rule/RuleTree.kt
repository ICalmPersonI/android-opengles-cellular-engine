package com.calmperson.rule

import java.util.UUID

sealed class Node(
    val id: UUID = UUID.randomUUID(),
    val template: String,
    var next: Node? = null
) {

    open class Action(
        template: String,
        next: Node? = null
    ) : Node(template = template, next = next)

    open class Condition(
        condition: String,
        var thenBranch: Node?,
        var elseBranch: Node?
    ) : Node(template = "if ($condition) { %s } else { %s }")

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