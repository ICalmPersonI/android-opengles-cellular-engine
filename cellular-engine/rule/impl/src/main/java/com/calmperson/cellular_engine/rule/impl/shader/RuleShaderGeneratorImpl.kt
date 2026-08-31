package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.rule.expression.api.Int2UintExpressionReplacer
import kotlin.collections.iterator

internal class RuleShaderGeneratorImpl(
    private val int2UintExpressionReplacer: Int2UintExpressionReplacer
) : RuleShaderGenerator {

    companion object {

        private const val CONSTANTS_KEY = "//constants_block"
        private const val BODY_KEY = "//rule_block"

        private val SHADER_BODY = run {
            val path = "/rule_fragment.glsl"
            val resource = object {}.javaClass.getResource(path)
                ?: throw IllegalArgumentException("Resource not found: $path")
            resource.readText()
        }
    }


    override fun generate(constants: Map<String, UByte>, tree: RuleNode?): String {
        return SHADER_BODY
            .replace(CONSTANTS_KEY, constants.assembleConstants())
            .replace(BODY_KEY, tree.assembleShaderBody())
    }

    private fun RuleNode?.assembleShaderBody(): String = when (this) {
        is RuleNode.Condition -> {
            val thenBranch: String = thenBranch?.assembleShaderBody() ?: ""
            val elseBranch: String = elseBranch?.assembleShaderBody() ?: ""
            String.format(template(), thenBranch, elseBranch)
        }
        is RuleNode.Action -> template() + next.assembleShaderBody()
        is RuleNode.Set -> template() + next.assembleShaderBody()
        else -> ""
    }

    private fun Map<String, UByte>.assembleConstants(): String {
        val sb = StringBuilder()
        for ((name, value) in this) {
            sb.append("const uint $name = ${value}u;\n")
        }
        return sb.toString()
    }

    private fun normalize(expression: String): String {
        return int2UintExpressionReplacer.replace(expression)
    }

    private fun RuleNode.template() = when (this) {
        is RuleNode.Action -> "acc ${op.symbol}= ${normalize(expression)};"
        is RuleNode.Condition -> "if (${normalize(expression)}) { %s } else { %s }"
        is RuleNode.Set -> "acc = ${normalize(expression)};"
    }

}