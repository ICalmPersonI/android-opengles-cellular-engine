package com.calmperson.rule

sealed class Node(
    val template: String,
    var next: Node? = null
)
open class ConditionNode(
    condition: String,
    val thenBranch: Node,
    val elseBranch: Node? = null
) : Node("if ($condition) { %s }" + (elseBranch?.let { " else { %s }" } ?: ""))

class Returns(val arg: Byte) : Node("result = ${arg}u;")

class WithSelf() : Node("result = self;")
class CountNeighbors() : Node("result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);")
class SumNeighbors() : Node("result = nw + n + ne + w + e + sw + s + se;")

class IsIn(
    val arr: ByteArray,
    thenBranch: Node,
    elseBranch: Node? = null
) : ConditionNode(buildCondition(arr), thenBranch, elseBranch) {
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
    thenBranch: Node,
    elseBranch: Node? = null
) : ConditionNode("result == ${arg}u", thenBranch, elseBranch)

class PlusSelf() : Node("result += self & 1u;")
class Shl(val arg: Byte) : Node("result <<= ${arg}u;")
class Shr(val arg: Byte) : Node("result >>= ${arg}u;")
class And(val arg: Byte): Node("result &= ${arg}u;")
class Or(val arg: Byte) : Node("result |= ${arg}u;")
class Xor(val arg: Byte): Node("result ^= ${arg}u;")
class Not(arg: Byte): Node("result ~= ${arg}u;")