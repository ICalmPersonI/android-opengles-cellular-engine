package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec
import org.antlr.v4.misc.OrderedHashMap
import org.antlr.v4.runtime.misc.OrderedHashSet

data class RuleSourceSymbolTable(
    val constants: OrderedHashSet<String> = OrderedHashSet<String>().apply { addAll(RuleSpec.CONSTANTS) },
    val functions: OrderedHashMap<String, RuleSpec.FunctionDefinition> = OrderedHashMap<String, RuleSpec.FunctionDefinition>().apply { putAll(RuleSpec.FUNCTIONS) },
    val structFields: OrderedHashMap<String, Int> = OrderedHashMap(),
    val definitions: OrderedHashMap<String, IntRange> = OrderedHashMap(),
    val states: OrderedHashSet<String> = OrderedHashSet()
)