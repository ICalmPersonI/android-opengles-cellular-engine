package com.calmperson.cellular_engine.rule.impl.shader_generator

import com.calmperson.cellular_engine.rule.compiler.api.Body
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.spatial_grid.api.shader.transition.TransitionShader
import com.calmperson.spatial_grid.api.shader.transition.TransitionShaderFactory

class RuleTransitionShaderGeneratorImpl(
    private val transitionShaderFactory: TransitionShaderFactory
) : RuleTransitionShaderGenerator {

    companion object {

        private const val STRUCT_KEY = "//struct_block"
        private const val PACK_KEY = "//pack_block"
        private const val UNPACK_KEY = "//unpack_block"
        private const val DEFINITIONS_KEY = "//definitions_block"
        private const val STATES_KEY = "//states_block"
        private const val OUTPUT_KEY = "//output_block"

        private val SHADER_BODY = run {
            val path = "/rule_transition_fragment_shader.glsl"
            val resource = object {}.javaClass.getResource(path)
                ?: throw IllegalArgumentException("Resource not found: $path")
            resource.readText()
        }
    }

    override fun generate(
        ruleDefinition: RuleDefinition
    ): TransitionShader {
        return transitionShaderFactory.create(
            fragmentShader = SHADER_BODY
                .replace(STRUCT_KEY, ruleDefinition.struct.compileStruct())
                .replace(PACK_KEY, generatePack(ruleDefinition.struct.fields))
                .replace(UNPACK_KEY, generateUnpack(ruleDefinition.struct.fields))
                .replace(DEFINITIONS_KEY, ruleDefinition.definitions.compileDefinitions())
                .replace(STATES_KEY, ruleDefinition.states.compileStates())
                .replace(OUTPUT_KEY, ruleDefinition.output.compileOutput())
        )
    }

    private fun RuleDefinition.Struct.compileStruct(): String {
        val sb = StringBuilder()

        for (field in fields) {
            sb.append("    uint ${field.name};").append("\n")
        }

        return sb.toString()
    }

    private fun RuleDefinition.Definitions.compileDefinitions(): String {
        val sb = StringBuilder()

        for ((name, body) in definitions) {
            when (body) {
                is Body.Decision -> {
                    sb.append("uint $name;").append("\n")
                    sb.append(body.compile(name))
                }
                is Body.Formula -> {
                    sb.append("uint $name = ${body.expression};").append("\n")
                }
            }
        }

        return sb.toString()
    }

    private fun RuleDefinition.States.compileStates(): String {
        val sb = StringBuilder()

        for ((stateName, fields) in states) {
            sb.append("CellState $stateName;").append("\n")

            for ((name, body) in fields) {
                sb.append(when (body) {
                    is Body.Decision -> body.compile("$stateName.$name")
                    is Body.Formula -> "$stateName.$name = ${body.expression}"
                }).append(";\n")
            }

        }

        return sb.toString()
    }

    private fun RuleDefinition.Output.compileOutput(): String = when (val output = this.output) {
        is RuleDefinition.Output.Definition.Direct -> "result = ${output.state};\n"
        is RuleDefinition.Output.Definition.Conditional -> output.compile()
    }

    private fun generateUnpack(fields: List<RuleDefinition.Struct.Field>): String {
        val sb = StringBuilder()

        sb.append("CellState unpackCellState(uint packedState) {").append("\n")
        sb.append("CellState state;").append("\n")

        for (field in fields) {
            sb.append("state.${field.name} = (packedState >> ${field.offset}u) & ${field.mask}u;").append("\n")
        }

        sb.append("return state;").append("\n")
        sb.append("}").append("\n")

        return sb.toString()
    }

    private fun generatePack(fields: List<RuleDefinition.Struct.Field>): String {
        val sb = StringBuilder()

        sb.append("uint packCellState(CellState state) {").append("\n")
        sb.append("uint packedState = 0u;").append("\n")

        for (field in fields) {
            sb.append("packedState |= (state.${field.name} & ${field.mask}u) << ${field.offset}u;").append("\n")
        }

        sb.append("return packedState;").append("\n")
        sb.append("}").append("\n")

        return sb.toString()
    }

    private fun Body.Decision.compile(name: String): String {
        if (cases.isEmpty()) {
            return "$name = ${default};\n"
        }

        val sb = StringBuilder()

        val first = cases.first()
        sb.append("if (${first.condition} != 0u) { $name = ${first.value}; }")
        sb.append("\n")

        for (case in cases.drop(1)) {
            sb.append("else if (${case.condition} != 0u) { $name = ${case.value}; }")
            sb.append("\n")
        }

        sb.append("else { $name = ${default}; }")
        sb.append("\n")

        return sb.toString()
    }

    private fun RuleDefinition.Output.Definition.Conditional.compile(): String {
        if (cases.isEmpty()) {
            return "result = ${defaultState};\n"
        }

        val sb = StringBuilder()

        val first = cases.first()
        sb.append("if (${first.condition} != 0u) { result = ${first.state}; }")
        sb.append("\n")

        for (case in cases.drop(1)) {
            sb.append("else if (${case.condition} != 0u) { result = ${case.state}; }")
            sb.append("\n")
        }

        sb.append("else { result = ${defaultState}; }")
        sb.append("\n")

        return sb.toString()
    }

}