package com.calmperson.cellular_engine.rule.compiler.impl

import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec

data class ValidationContext(
    val constants: HashSet<String> = HashSet(),
    val functions: HashMap<String, RuleSpec.FunctionDefinition> = HashMap(),
    val structFields: HashSet<String> = HashSet(),
    val definitions: HashMap<String, IntRange> = HashMap(),
    val states: HashSet<String> = HashSet()
) {
    fun clear() {
        constants.clear()
        functions.clear()
        structFields.clear()
        definitions.clear()
        states.clear()
    }
}