package com.calmperson.rule

internal class Context(
    var oldState: Int = 0,
    var nw: Int = 0, var    n: Int = 0, var ne: Int = 0,
    var  w: Int = 0, var self: Int = 0, var  e: Int = 0,
    var sw: Int = 0, var    s: Int = 0, var se: Int = 0,
)

public sealed class Node(
    public var next: Node? = null
)
internal sealed class ConditionNode {
    abstract fun invoke(v2: Int): Boolean
}
internal sealed class ComputeNode : Node() {
    abstract fun invoke(v2: Int): Int
}
internal class Returns(val value: Int): Node()

internal class IfNode(
    val condition: ConditionNode,
    val thenBranch: Node,
    val elseBranch: Node,
) : Node()

internal class WithSelf(): Node()
internal class PlusSelf(): Node() {
    fun invoke(v1: Int, context: Context): Int = context.self + v1
}
internal class CountNeighbors(): Node() {
    internal fun invoke(context: Context): Int {
        return context.nw + context.n + context.ne + context.e + context.se + context.s + context.sw + context.w
    }
}

internal class Greater(val v1: Int) : ConditionNode() {
    override fun invoke(v2: Int): Boolean = v2 > v1
}
internal class Less(val v1: Int) : ConditionNode() {
    override fun invoke(v2: Int): Boolean = v2 < v1
}
internal class Equals(val v1: Int) : ConditionNode() {
    override fun invoke(v2: Int): Boolean = v2 == v1
}
internal class IsIn(val range: IntArray) : ConditionNode() {
    override fun invoke(v2: Int): Boolean = range.contains(v2)
}

internal class Plus(val v1: Int) : ComputeNode() {
    override fun invoke(v2: Int): Int = v2 + v1
}
internal class Minus(val v1: Int) : ComputeNode() {
    override fun invoke(v2: Int): Int = v2 - v1
}
internal class And(val v1: Int) : ComputeNode() {
    override fun invoke(v2: Int): Int = v2 and v1
}
internal class Or(val v1: Int) : ComputeNode() {
    override fun invoke(v2: Int): Int = v2 or v1
}
internal class Shr(val v1: Int) : ComputeNode() {
    override fun invoke(v2: Int): Int = v2 shr v1
}
internal class Shl(val v1: Int) : ComputeNode() {
    override fun invoke(v2: Int): Int = v2 shl v1
}

public class Rule(private val root: Node) {

    private val context = Context()

    public fun compute(
        oldState: Int,
        nw: Int,    n: Int, ne: Int,
         w: Int, self: Int,  e: Int,
        sw: Int,    s: Int, se: Int
    ): Byte {
        with(context) {
            this.oldState = oldState
            this.nw = nw; this.n = n;       this.ne = ne
            this.w = w;   this.self = self; this.e = e
            this.sw = sw; this.s = s;       this.se = se
        }
        return eval(root, 0).toByte()
    }

    private fun eval(node: Node?, curr: Int): Int {
        if (node == null) return curr
        return when (node) {
            is IfNode -> eval(if (node.condition.invoke(curr)) node.thenBranch else node.elseBranch, curr)
            is ComputeNode -> eval(node.next, node.invoke(curr))
            is WithSelf -> eval(node.next, context.self)
            is PlusSelf -> eval(node.next, node.invoke(curr, context))
            is CountNeighbors -> eval(node.next, node.invoke(context))
            is Returns -> return node.value
        }
    }

}