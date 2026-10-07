package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec
import com.calmperson.cellular_engine.rule.compiler.impl.sections.color_scheme.ColorSchemeAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.definitions.DefinitionsAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.output.OutputAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser
import com.calmperson.cellular_engine.rule.compiler.impl.sections.initial_state.InitialStateAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.states.StatesAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.struct.StructAnalyzer

class RuleSourceAnalyzer {

    private val initialStateAnalyzer = InitialStateAnalyzer()
    private val structAnalyzer = StructAnalyzer()
    private val definitionsAnalyzer = DefinitionsAnalyzer()
    private val statesAnalyzer = StatesAnalyzer()
    private val outputAnalyzer = OutputAnalyzer()

    private val colorSchemeAnalyzer = ColorSchemeAnalyzer()

    fun analyze(tree: RuleDSLParser.ParseContext): RuleSourceAnalyzerResult {
        val symbolTable = RuleSourceSymbolTable()

        RuleSpec.FUNCTIONS.forEach(symbolTable.functions::put)
        RuleSpec.CONSTANTS.forEach(symbolTable.constants::add)

        val diagnostic =
                initialStateAnalyzer.analyze(tree.initialStateSection()) +
                structAnalyzer.analyze(tree.structSection(), symbolTable) +
                definitionsAnalyzer.analyze(tree.definitionsSection(), symbolTable) +
                statesAnalyzer.analyze(tree.statesSection(), symbolTable) +
                outputAnalyzer.analyze(tree.outputSection(), symbolTable) +
                colorSchemeAnalyzer.analyze(tree.colorSchemeSection(), symbolTable)

        return RuleSourceAnalyzerResult(
            diagnostic = diagnostic,
            symbolTable = symbolTable
        )
    }
}