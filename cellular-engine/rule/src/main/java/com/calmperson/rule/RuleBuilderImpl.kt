package com.calmperson.rule

import com.calmperson.rule.api.Rule
import com.calmperson.rule.api.RuleBuilder

private const val FRAGMENT_SHADER_BODY = """#version 300 es
precision highp float;

out uvec4 fragColor;

uniform highp usampler2D u_values;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy) + ivec2(2, 2);

    uint self = texelFetch(u_values, ivec2(coord + ivec2(0, 0)), 0).r;

    uint nw = texelFetch(u_values, ivec2(coord + ivec2(-1, -1)), 0).r;
    uint n = texelFetch(u_values, ivec2(coord + ivec2(0, -1)), 0).r;
    uint ne = texelFetch(u_values, ivec2(coord + ivec2(1, -1)), 0).r;

    uint  w = texelFetch(u_values, ivec2(coord + ivec2(-1, 0)), 0).r;
    uint  e = texelFetch(u_values, ivec2(coord + ivec2(1, 0)), 0).r;

    uint sw = texelFetch(u_values, ivec2(coord + ivec2(-1, 1)), 0).r;
    uint  s = texelFetch(u_values, ivec2(coord + ivec2(0, 1)), 0).r;
    uint se = texelFetch(u_values, ivec2(coord + ivec2(1, 1)), 0).r;
    
    uint result = 0u;
    
    %s
    
    fragColor = uvec4(result & 0xFFu, 0u, 0u, 0u);
}
"""


private sealed class Node(
    val template: String,
    var next: Node? = null
)
private open class ConditionNode(
    condition: String,
    val thenBranch: RuleBuilderImpl,
    val elseBranch: RuleBuilderImpl? = null
) : Node("if ($condition) { %s }" + (elseBranch?.let { " else { %s }" } ?: ""))

private class Returns(arg: Byte) : Node("result = ${arg}u;")
private class WithSelf() : Node("result = self;")
private class CountNeighbors() : Node("result = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);")
private class SumNeighbors() : Node("result = nw + n + ne + w + e + sw + s + se;")

private class IsIn(
    arr: ByteArray,
    thenBranch: RuleBuilderImpl,
    elseBranch: RuleBuilderImpl? = null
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
    thenBranch: RuleBuilderImpl,
    elseBranch: RuleBuilderImpl? = null
) : ConditionNode("result == ${arg}u", thenBranch, elseBranch)

private class PlusSelf() : Node("result += self & 1u;")
private class Shl(arg: Byte) : Node("result <<= ${arg}u;")
private class Shr(arg: Byte) : Node("result >>= ${arg}u;")
private class Or(arg: Byte) : Node("result |= ${arg}u;")
private class And(arg: Byte): Node("result &= ${arg}u;")

public class RuleBuilderImpl : RuleBuilder<RuleBuilderImpl> {

    private val root: Node
    private var curr: Node

    private constructor(root: Node) {
        this.root = root
        this.curr = root
    }

    public companion object {
        public fun withSelf(): RuleBuilderImpl {
            return RuleBuilderImpl(WithSelf())
        }
        public fun countNeighbors(): RuleBuilderImpl {
            return RuleBuilderImpl(CountNeighbors())
        }
        public fun sumNeighbors(): RuleBuilderImpl {
            return RuleBuilderImpl(SumNeighbors())
        }
        public fun returns(value: Byte): RuleBuilderImpl {
            return RuleBuilderImpl(Returns(value))
        }
    }

    override fun plusSelf(): RuleBuilderImpl {
        curr.next = PlusSelf()
        curr = curr.next!!
        return this
    }

    override fun isIn(
        array: ByteArray,
        thenBranch: RuleBuilderImpl,
        elseBranch: RuleBuilderImpl?,
    ): RuleBuilderImpl {
        curr.next = IsIn(
            arr = array,
            thenBranch = thenBranch,
            elseBranch = elseBranch
        )
        curr = curr.next!!
        return this
    }

    override fun isEquals(
        arg: Byte,
        thenBranch: RuleBuilderImpl,
        elseBranch: RuleBuilderImpl?
    ): RuleBuilderImpl {
        curr.next = IsEquals(
            arg = arg,
            thenBranch = thenBranch,
            elseBranch = elseBranch
        )
        curr = curr.next!!
        return this
    }

    override fun shl(arg: Byte): RuleBuilderImpl {
        curr.next = Shl(arg)
        curr = curr.next!!
        return this
    }

    override fun or(arg: Byte): RuleBuilderImpl {
        curr.next = Or(arg)
        curr = curr.next!!
        return this
    }

    override fun and(arg: Byte): RuleBuilderImpl {
        curr.next = And(arg)
        curr = curr.next!!
        return this
    }

    override fun build(): Rule {
        val shader = String.format(FRAGMENT_SHADER_BODY, composeNodes(root))
        return object : Rule {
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