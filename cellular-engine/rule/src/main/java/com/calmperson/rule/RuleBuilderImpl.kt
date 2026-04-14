package com.calmperson.rule

private val FRAGMENT_SHADER_BODY = run {
    val path = "/rule_fragment.glsl"
    val resource = object {}.javaClass.getResource(path) ?: throw IllegalArgumentException("Resource not found: $path")
    resource.readText()
}


private sealed class Node(
    val template: String,
    var next: Node? = null
)

private class EmptyNode : Node("")

private open class ConditionNode(
    condition: String,
    val thenBranch: RuleBuilder,
    val elseBranch: RuleBuilder? = null
) : Node("if ($condition) { %s }" + (elseBranch?.let { " else { %s }" } ?: ""))

private class Returns(arg: Byte) : Node("result = ${arg}u;")
private class WithSelf() : Node("result = self;")
private class CountNeighbors() : Node("result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);")
private class SumNeighbors() : Node("result = nw + n + ne + w + e + sw + s + se;")

private class IsIn(
    arr: ByteArray,
    thenBranch: RuleBuilder,
    elseBranch: RuleBuilder? = null
) : ConditionNode(buildCondition(arr), thenBranch, elseBranch) {
    companion object {
        private fun buildCondition(arr: ByteArray): String {
            val sb = StringBuilder()
            for (b in arr) {
                sb.append("result == ${b}u").append("||")
            }
            sb.setLength(sb.length - 2)
            return sb.toString()
        }
    }
}

private class IsEquals(
    arg: Byte,
    thenBranch: RuleBuilder,
    elseBranch: RuleBuilder? = null
) : ConditionNode("result == ${arg}u", thenBranch, elseBranch)

private class PlusSelf() : Node("result += self & 1u;")
private class Shl(arg: Byte) : Node("result <<= ${arg}u;")
private class Shr(arg: Byte) : Node("result >>= ${arg}u;")
private class Or(arg: Byte) : Node("result |= ${arg}u;")
private class And(arg: Byte): Node("result &= ${arg}u;")

class RuleBuilder {

    private val root: Node
    private var curr: Node

    constructor() {
        this.root = EmptyNode()
        this.curr = EmptyNode()
    }

    private constructor(root: Node) {
        this.root = root
        this.curr = root
    }
    
    companion object {

        fun withSelf(): RuleBuilder {
            return RuleBuilder(WithSelf())
        }

        fun countNeighbors(): RuleBuilder {
            return RuleBuilder(CountNeighbors())
        }

        fun sumNeighbors(): RuleBuilder {
            return RuleBuilder(SumNeighbors())
        }

        fun returns(value: Byte): RuleBuilder {
            return RuleBuilder(Returns(value))
        }
    }

    fun plusSelf(): RuleBuilder {
        curr.next = PlusSelf()
        curr = curr.next!!
        return this
    }

    fun isIn(
        array: ByteArray,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder?,
    ): RuleBuilder {
        curr.next = IsIn(
            arr = array,
            thenBranch = thenBranch,
            elseBranch = elseBranch
        )
        curr = curr.next!!
        return this
    }

    fun isEquals(
        arg: Byte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder?
    ): RuleBuilder {
        curr.next = IsEquals(
            arg = arg,
            thenBranch = thenBranch,
            elseBranch = elseBranch
        )
        curr = curr.next!!
        return this
    }

    fun shl(arg: Byte): RuleBuilder {
        curr.next = Shl(arg)
        curr = curr.next!!
        return this
    }

    fun or(arg: Byte): RuleBuilder {
        curr.next = Or(arg)
        curr = curr.next!!
        return this
    }

    fun and(arg: Byte): RuleBuilder {
        curr.next = And(arg)
        curr = curr.next!!
        return this
    }

    fun build(name: String): Rule {
        val shader = FRAGMENT_SHADER_BODY.replace("//rule_block", composeNodes(root))
        return object : Rule {
            override val id: Long = System.currentTimeMillis()
            override val name: String = name
            override val fragmentShader: String = shader
        }
    }


    private fun composeNodes(node: Node?): String {
        if (node == null) return ""
        if (node is ConditionNode) {
            val thenBranch: String = composeNodes(node.thenBranch.root)
            val elseBranch: String = composeNodes(node.elseBranch?.root)
            return String.format(node.template, thenBranch, elseBranch)
        }
        return node.template + composeNodes(node.next)
    }

}