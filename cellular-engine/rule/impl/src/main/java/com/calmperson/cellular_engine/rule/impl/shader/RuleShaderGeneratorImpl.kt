package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.impl.RuleNode
import kotlin.collections.iterator

internal class RuleShaderGeneratorImpl(
    private val expressionCompiler: ExpressionCompiler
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
            .replace(CONSTANTS_KEY, constants.compileConstants())
            .replace(BODY_KEY, tree.compileShaderBody())
    }

    private fun Map<String, UByte>.compileConstants(): String {
        val sb = StringBuilder()
        for ((name, value) in this) {
            sb.append("const uint $name = ${value}u;\n")
        }
        return sb.toString()
    }

    private fun RuleNode?.compileShaderBody(): String = when (this) {
        is RuleNode.Condition -> {
            val thenBranch: String = thenBranch?.compileShaderBody() ?: ""
            val elseBranch: String = elseBranch?.compileShaderBody() ?: ""
            String.format(compile(), thenBranch, elseBranch)
        }
        is RuleNode.Action -> compile() + next.compileShaderBody()
        is RuleNode.Set -> compile() + next.compileShaderBody()
        else -> ""
    }

    private fun RuleNode.compile(): String {
        val compiledExp = expressionCompiler.compile(expression)
        return when (this) {
            is RuleNode.Action -> "acc ${op.symbol}= ${compiledExp};"
            is RuleNode.Condition -> "if ((${compiledExp}) >= 1u) { %s } else { %s }"
            is RuleNode.Set -> "acc = ${compiledExp};"
        }
    }

}