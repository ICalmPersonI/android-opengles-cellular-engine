package com.calmperson.cellular_engine.rule.compiler.impl.sections.states

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_RESERVED_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_PREFIX
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_SUFFIX
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.RuleSourceSymbolTable
import com.calmperson.cellular_engine.rule.compiler.impl.sections.expression.ExpressionAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class StatesAnalyzer {

    fun validate(
        ctx: RuleDSLParser.StatesSectionContext,
        symbolTable: RuleSourceSymbolTable
    ): List<RuleDiagnostic.Analization> {
        val diagnostics = mutableListOf<RuleDiagnostic.Analization>()
        val expressionAnalyzer = ExpressionAnalyzer(
            symbolTable = symbolTable,
            diagnostics = diagnostics
        )
        ctx.stateDefinition().map { state ->
            validateState(state, diagnostics, symbolTable, expressionAnalyzer)
        }
        return diagnostics
    }

    private fun validateState(
        ctx: RuleDSLParser.StateDefinitionContext,
        diagnostics: MutableList<RuleDiagnostic.Analization>,
        symbolTable: RuleSourceSymbolTable,
        expressionAnalyzer: ExpressionAnalyzer
    ) {
        val id = ctx.bindingStateName()
        val name = id.text

        if (GLSL_KEYWORDS.contains(name) || GLSL_RESERVED_KEYWORDS.contains(name)) {
            diagnostics += RuleDiagnostic.ForbiddenWordError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                word = name,
            )
        }

        if (name.startsWith(GLSL_PREFIX) || GLSL_SUFFIX in name) {
            diagnostics += RuleDiagnostic.ForbiddenIdentifierError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                identifier = name,
            )
        }

        if (symbolTable.states.contains(name)) {
            diagnostics += RuleDiagnostic.DuplicateStateError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                stateName = name
            )
        } else {
            symbolTable.states.add(name)
        }

        val fieldsMemory = hashSetOf<String>()
        ctx.stateField().forEach { field ->
            validateStateField(field, fieldsMemory, diagnostics, symbolTable, expressionAnalyzer)
        }
    }

    private fun validateStateField(
        ctx: RuleDSLParser.StateFieldContext,
        fieldsMemory: HashSet<String>,
        diagnostics: MutableList<RuleDiagnostic.Analization>,
        symbolTable: RuleSourceSymbolTable,
        expressionAnalyzer: ExpressionAnalyzer
    ) {
        val id = ctx.stateFieldName()
        val name = id.text
        val body = ctx.stateFieldBody()

        if (!symbolTable.structFields.contains(name)) {
            diagnostics += RuleDiagnostic.UnknownStructFieldError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                fieldName = name
            )
        }

        if (fieldsMemory.contains(name)) {
            diagnostics += RuleDiagnostic.DuplicateStateFieldError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                fieldName = name
            )
        } else {
            fieldsMemory.add(name)
        }

        if (body.expr() != null) {
            expressionAnalyzer.analyze(body.expr())
        } else {
            body.caseClause().map { caseCtx ->
                val condition = caseCtx.expr(0)
                val value = caseCtx.expr(1)

                expressionAnalyzer.analyze(condition)
                expressionAnalyzer.analyze(value)
            }
            expressionAnalyzer.analyze(body.defaultClause().expr())
        }
    }
}