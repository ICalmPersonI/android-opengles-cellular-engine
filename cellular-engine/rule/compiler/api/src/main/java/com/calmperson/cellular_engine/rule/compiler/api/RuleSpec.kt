package com.calmperson.cellular_engine.rule.compiler.api

object RuleSpec {

    data class FunctionDefinition(
        val name: String,
        val argumentCount: ArgumentCount
    ) {

        sealed interface ArgumentCount {
            data class Exact(val count: Int) : ArgumentCount
            data object Any : ArgumentCount
        }

    }

    val CONSTANTS = hashSetOf(
        "x", "y",
        "self",
        "nw", "n", "ne",
        "w", "e",
        "sw", "s", "se",
        "u_transition"
    )

    val FUNCTIONS = mapOf(
        "random32" to FunctionDefinition(
            name = "random32",
            argumentCount = FunctionDefinition.ArgumentCount.Exact(1)
        ),
        "random8" to FunctionDefinition(
            name = "random8",
            argumentCount = FunctionDefinition.ArgumentCount.Exact(1)
        ),
        "randomChance" to FunctionDefinition(
            name = "randomChance",
            argumentCount = FunctionDefinition.ArgumentCount.Exact(2)
        ),
        "min" to FunctionDefinition(
            name = "min",
            argumentCount = FunctionDefinition.ArgumentCount.Exact(2)
        ),
        "max" to FunctionDefinition(
            name = "max",
            argumentCount = FunctionDefinition.ArgumentCount.Exact(2)
        ),
        "clamp" to FunctionDefinition(
            name = "clamp",
            argumentCount = FunctionDefinition.ArgumentCount.Exact(3)
        )
    )

}