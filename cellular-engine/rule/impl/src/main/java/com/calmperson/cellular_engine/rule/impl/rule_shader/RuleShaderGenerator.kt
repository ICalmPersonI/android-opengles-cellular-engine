package com.calmperson.cellular_engine.rule.impl.rule_shader

import com.calmperson.cellular_engine.rule.api.RuleShader
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.expression.Int2UintExpressionReplacer

internal class RuleShaderGenerator(
    private val int2UintExpressionReplacer: Int2UintExpressionReplacer
) {

    companion object {

        val FUNCTIONS = mapOf(
            "cm" to 1,
            "cvn" to 1,
            "cml" to 0,
            "cvnl" to 0,
            "sm" to 0,
            "svn" to 0
        )

        val CONSTANTS = setOf(
            "acc",
            "self",
            "nw", "n", "ne",
            "w", "e",
            "sw", "s", "se"
        )

        private const val CONSTANTS_KEY = "//constants_block"
        private const val BODY_KEY = "//rule_block"

        private val SHADER_BODY = run {
            val path = "/rule_fragment.glsl"
            val resource = object {}.javaClass.getResource(path)
                ?: throw IllegalArgumentException("Resource not found: $path")
            resource.readText()
        }
    }


    fun create(constants: Map<String, UByte>, tree: RuleNode?): RuleShader {
        return RuleShaderImpl(
            raw = SHADER_BODY
                .replace(CONSTANTS_KEY, constants.assembleConstants())
                .replace(BODY_KEY, tree.assembleShaderBody())
        )
    }

    private fun RuleNode?.assembleShaderBody(): String = when (this) {
        is RuleNode.Condition -> {
            val thenBranch: String = thenBranch?.assembleShaderBody() ?: ""
            val elseBranch: String = elseBranch?.assembleShaderBody() ?: ""
            String.format(template(), thenBranch, elseBranch)
        }
        is RuleNode.Action -> template() + next.assembleShaderBody()
        is RuleNode.Initialization -> template() + next.assembleShaderBody()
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
        is RuleNode.Initialization -> "acc = ${normalize(expression)};"
    }

}