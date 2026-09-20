package com.calmperson.cellular_engine.rule.compiler.api

data class RuleDefinition(
    val struct: Struct,
    val definitions: Definitions,
    val states: States,
    val output: Output,
    val colorScheme: ColorScheme,
    val source: String
) {

    data class Struct(
        val fields: List<Field>
    ) : RulePart {

        data class Field(
            val name: String,
            val bits: Int,
            val offset: Int,
            val mask: UInt
        )
    }

    data class Definitions(
        val definitions: List<Definition>
    ) : RulePart {

        data class Definition(
            val name: String,
            val body: Body
        ) {

            sealed interface Body {

                data class Formula(
                    val expression: String
                ) : Body

                data class Decision(
                    val cases: List<Case>,
                    val default: String
                ) : Body
            }

            data class Case(
                val condition: String,
                val value: String
            )
        }
    }

    data class States(
        val states: List<State>
    ) : RulePart {

        data class State(
            val name: String,
            val fields: List<Field>
        ) {

            data class Field(
                val name: String,
                val body: Body
            ) {

                sealed interface Body {

                    data class Formula(
                        val expression: String
                    ) : Body

                    data class Decision(
                        val cases: List<Case>,
                        val default: String
                    ) : Body
                }

                data class Case(
                    val condition: String,
                    val value: String
                )
            }
        }
    }

    data class Output(
        val output: Definition
    ) : RulePart {

        sealed interface Definition {

            data class Direct(
                val state: String
            ) : Definition

            data class Conditional(
                val cases: List<Case>,
                val defaultState: String
            ) : Definition
        }

        data class Case(
            val condition: String,
            val state: String
        )
    }

    data class ColorScheme(
        val operations: List<ColorOperation>
    ): RulePart {
        sealed interface ColorOperation {

            data class Fill(
                val indices: List<Int>,
                val color: Int
            ) : ColorOperation

            data class Gradient(
                val indices: List<Int>,
                val colors: List<Int>,
            ) : ColorOperation

            data class Set(
                val indices: List<Int>,
                val color: Int
            ) : ColorOperation

            data class Random(
                val indices: List<Int>,
                val seed: Int,
            ) : ColorOperation
        }
    }

}

sealed interface RulePart


