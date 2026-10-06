package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec
import com.calmperson.cellular_engine.rule.compiler.impl.sections.color_scheme.ColorSchemeAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.definitions.DefinitionsAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.output.OutputAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser
import com.calmperson.cellular_engine.rule.compiler.impl.sections.states.StatesAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.struct.StructAnalyzer

class RuleSourceAnalyzer {

    private val structAnalyzer = StructAnalyzer()
    private val definitionsAnalyzer = DefinitionsAnalyzer()
    private val statesAnalyzer = StatesAnalyzer()
    private val outputAnalyzer = OutputAnalyzer()

    private val colorSchemeAnalyzer = ColorSchemeAnalyzer()

    fun analyze(tree: RuleDSLParser.ParseContext): RuleSourceAnalyzerResult {
        val symbolTable = RuleSourceSymbolTable()

        RuleSpec.FUNCTIONS.forEach(symbolTable.functions::put)
        RuleSpec.CONSTANTS.forEach(symbolTable.constants::add)

        val diagnostic = structAnalyzer.validate(tree.structSection(), symbolTable) +
                definitionsAnalyzer.validate(tree.definitionsSection(), symbolTable) +
                statesAnalyzer.validate(tree.statesSection(), symbolTable) +
                outputAnalyzer.validate(tree.outputSection(), symbolTable) +
                colorSchemeAnalyzer.validate(tree.colorSchemeSection(), symbolTable)

        return RuleSourceAnalyzerResult(
            diagnostic = diagnostic,
            symbolTable = symbolTable
        )
    }
}