package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition

class RuleInitialStateShaderGeneratorImpl : RuleInitialStateShaderGenerator {

    companion object {

        private const val CODE_BLOCK = "//code_block"

        private val SHADER_BODY = run {
            val path = "/rule_initial_state_fragment_shader.glsl"
            val resource = object {}.javaClass.getResource(path)
                ?: throw IllegalArgumentException("Resource not found: $path")
            resource.readText()
        }

    }

    override fun generate(
        initialState: RuleDefinition.InitialState,
        struct: RuleDefinition.Struct
    ): String {
        val body = when (initialState) {
            RuleDefinition.InitialState.Empty -> ""
            is RuleDefinition.InitialState.RadialWaves -> generateRadialWaves(initialState.seed, struct)
            is RuleDefinition.InitialState.Random -> generateRandomBody(initialState.seed, struct)
            is RuleDefinition.InitialState.Square -> generateSquare(initialState.seed, struct)
        }
        return SHADER_BODY.replace(CODE_BLOCK, body)
    }

    private fun generateRandomBody(seed: Int, struct: RuleDefinition.Struct): String {
        val sb = StringBuilder()

        sb.generateRandomValue(seed, struct)

        return sb.toString()
    }

    private fun generateRadialWaves(seed: Int, struct: RuleDefinition.Struct): String {
        val sb = StringBuilder()

        sb.append("float cx = float(u_sizeMask.x) / 2.0;").append("\n")
        sb.append("float cy = float(u_sizeMask.y) / 2.0;").append("\n")

        sb.append("float shx = float(coord.x) - cx;").append("\n")
        sb.append("float shy = float(coord.y) - cy;").append("\n")

        sb.append("float r = sqrt(shx * shx + shy * shy);").append("\n")
        sb.append("float angle = atan(shy, shx);").append("\n")

        sb.append("float value = sin(r / 20.0 + cos(angle * 3.0));").append("\n")

        sb.append("if (value > 0.9) {").append("\n")
        sb.generateRandomValue(seed, struct)
        sb.append("}").append("\n")

        return sb.toString()
    }

    private fun generateSquare(seed: Int, struct: RuleDefinition.Struct): String {
        val sb = StringBuilder()

        sb.append("float halfSize = float(min(u_sizeMask.x, u_sizeMask.y)) * 0.10 / 2.0;").append("\n")

        sb.append("float cx = float(u_sizeMask.x) / 2.0;").append("\n")
        sb.append("float cy = float(u_sizeMask.y) / 2.0;").append("\n")

        sb.append("float shx = float(coord.x) - cx;").append("\n")
        sb.append("float shy = float(coord.y) - cy;").append("\n")

        sb.append("if (abs(shx) <= halfSize && abs(shy) <= halfSize) {").append("\n")
        sb.generateRandomValue(seed, struct)
        sb.append("}").append("\n")

        return sb.toString()
    }

    private fun StringBuilder.generateRandomValue(seed: Int, struct: RuleDefinition.Struct) {
        val size = struct.fields.size
        val fields = struct.fields
        var i = 0
        while (i < size) {
            val field = fields[i]
            append("result |= (random(${seed}u + ${i}u, 0u, ${(1 shl field.bits) - 1}u) & ${field.mask}u) << ${field.offset}u;").append("\n")
            i++
        }
    }

}