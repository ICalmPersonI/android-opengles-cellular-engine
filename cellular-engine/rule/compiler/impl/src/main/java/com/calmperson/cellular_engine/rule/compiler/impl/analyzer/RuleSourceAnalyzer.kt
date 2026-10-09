package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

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

        val initialState = try {
            AnalyzationResult.Diagnostic(initialStateAnalyzer.analyze(tree.initialStateSection()))
        } catch (e: Exception) { AnalyzationResult.Exception(e) }
        val struct = try {
            AnalyzationResult.Diagnostic(structAnalyzer.analyze(tree.structSection(), symbolTable))
        } catch (e: Exception) { AnalyzationResult.Exception(e) }
        val definitions = try {
            AnalyzationResult.Diagnostic(definitionsAnalyzer.analyze(tree.definitionsSection(), symbolTable))
        } catch (e: Exception) { AnalyzationResult.Exception(e) }
        val states = try {
            AnalyzationResult.Diagnostic(statesAnalyzer.analyze(tree.statesSection(), symbolTable))
        } catch (e: Exception) { AnalyzationResult.Exception(e) }
        val output = try {
            AnalyzationResult.Diagnostic(outputAnalyzer.analyze(tree.outputSection(), symbolTable))
        } catch (e: Exception) { AnalyzationResult.Exception(e) }
        val colorScheme = try {
            AnalyzationResult.Diagnostic(colorSchemeAnalyzer.analyze(tree.colorSchemeSection(), symbolTable))
        } catch (e: Exception) { AnalyzationResult.Exception(e) }

        return RuleSourceAnalyzerResult(
            initialState = initialState,
            struct = struct,
            definitions = definitions,
            states = states,
            output = output,
            colorScheme = colorScheme,
            symbolTable = symbolTable
        )
    }
}