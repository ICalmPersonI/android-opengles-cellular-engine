package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec
import org.antlr.v4.misc.OrderedHashMap

data class RuleSourceSymbolTable(
    val constants: HashSet<String> = HashSet(),
    val functions: HashMap<String, RuleSpec.FunctionDefinition> = HashMap(),
    val structFields: OrderedHashMap<String, Int> = OrderedHashMap(),
    val definitions: HashMap<String, IntRange> = HashMap(),
    val states: HashSet<String> = HashSet()
)