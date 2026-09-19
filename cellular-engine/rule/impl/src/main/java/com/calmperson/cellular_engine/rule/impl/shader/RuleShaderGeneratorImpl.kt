package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition


class RuleShaderGeneratorImpl() : RuleShaderGenerator {

    companion object {

        private const val STRUCT_KEY = "//struct_block"
        private const val PACK_KEY = "//pack_block"
        private const val UNPACK_KEY = "//unpack_block"
        private const val DEFINITIONS_KEY = "//definitions_block"
        private const val STATES_KEY = "//states_block"
        private const val OUTPUT_KEY = "//output_block"

        private val SHADER_BODY = run {
            val path = "/rule_fragment_shader.glsl"
            val resource = object {}.javaClass.getResource(path)
                ?: throw IllegalArgumentException("Resource not found: $path")
            resource.readText()
        }
    }

    override fun generate(
        ruleDefinition: RuleDefinition
    ): String {
        return SHADER_BODY
            .replace(STRUCT_KEY, ruleDefinition.struct.compileStruct())
            .replace(PACK_KEY, generatePack(ruleDefinition.struct.fields))
            .replace(UNPACK_KEY, generateUnpack(ruleDefinition.struct.fields))
            .replace(DEFINITIONS_KEY, ruleDefinition.definitions.compileDefinitions())
            .replace(STATES_KEY, ruleDefinition.states.compileStates())
            .replace(OUTPUT_KEY, ruleDefinition.output.compileOutput())
    }

    private fun RuleDefinition.Struct.compileStruct(): String {
        return fields.joinToString(separator = "\n") { field ->
            "    uint ${field.name};"
        }
    }

    private fun RuleDefinition.Definitions.compileDefinitions(): String {
        val sb = StringBuilder()
        for ((name, def) in this.definitions) {
            when (def) {
                is RuleDefinition.Definitions.Definition.Body.Decision -> {
                    sb.append("uint $name;\n")
                    sb.append(def.compile(name))
                }
                is RuleDefinition.Definitions.Definition.Body.Formula -> {
                    sb.append("uint $name = ${def.expression};\n")
                }
            }
        }
        return sb.toString()
    }

    private fun RuleDefinition.States.compileStates(): String {
        return states.joinToString(separator = "\n") { (stateName, fields) ->
            "CellState $stateName;\n${
                fields.joinToString(separator = ";\n", postfix = ";\n") { (name, value) ->
                    when (value) {
                        is RuleDefinition.States.State.Field.Body.Decision -> {
                            value.compile("$stateName.$name")
                        }
                        is RuleDefinition.States.State.Field.Body.Formula -> {
                            "$stateName.$name = ${value.expression}"
                        }
                    }
                }
            }"
        }
    }

    private fun RuleDefinition.Output.compileOutput(): String {
        return when (val output = this.output) {
            is RuleDefinition.Output.Definition.Direct -> "result = ${output.state};\n"
            is RuleDefinition.Output.Definition.Conditional -> {
                if (output.cases.isEmpty()) {
                    return "result = ${output.defaultState};\n"
                }

                val first = output.cases.first()
                return "if (${first.condition} != 0u) { result = ${first.state}; }\n" +
                        output.cases.drop(1).joinToString(separator = "") { selection ->
                            "else if (${selection.condition} != 0u) { result = ${selection.state}; }\n"
                        } + "else { result = ${output.defaultState}; }\n"
            }
        }
    }

    private fun generateUnpack(fields: List<RuleDefinition.Struct.Field>): String {
        return "CellState unpackCellState(uint packedState) {\n" +
                "CellState state;\n" +
                fields.joinToString("\n") { field ->
                    "state.${field.name} = (packedState >> ${field.offset}u) & ${field.mask}u;"
                } + "\n" +
                "return state;\n" +
                "}\n"
    }

    private fun generatePack(fields: List<RuleDefinition.Struct.Field>): String {
        return "uint packCellState(CellState state) {\n" +
                "uint packedState = 0u;\n" +
                fields.joinToString("\n") { field ->
                    "packedState |= (state.${field.name} & ${field.mask}u) << ${field.offset}u;"
                } + "\n" +
                "return packedState;\n" +
                "}\n"
    }

    private fun RuleDefinition.Definitions.Definition.Body.Decision.compile(name: String): String {
        if (cases.isEmpty()) {
            return "$name = ${default};\n"
        }

        val first = cases.first()
        return "if (${first.condition} != 0u) { $name = ${first.value}; }\n" +
                cases.drop(1).joinToString(separator = "") { case -> "else if (${case.condition} != 0u) { $name = ${case.value}; }\n" } +
                "else { $name = ${default}; }\n"
    }

    private fun RuleDefinition.States.State.Field.Body.Decision.compile(name: String): String {
        if (cases.isEmpty()) {
            return "$name = ${default};\n"
        }

        val first = cases.first()
        return "if (${first.condition} != 0u) { $name = ${first.value}; }\n" +
                cases.drop(1).joinToString(separator = "") { case -> "else if (${case.condition} != 0u) { $name = ${case.value}; }\n" } +
                "else { $name = ${default}; }\n"
    }

}