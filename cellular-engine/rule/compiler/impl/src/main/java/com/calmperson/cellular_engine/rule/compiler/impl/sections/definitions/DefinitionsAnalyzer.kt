package com.calmperson.cellular_engine.rule.compiler.impl.sections.definitions

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_RESERVED_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_PREFIX
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.ForbiddenDictionary.GLSL_SUFFIX
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.RuleSourceSymbolTable
import com.calmperson.cellular_engine.rule.compiler.impl.sections.expression.ExpressionAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class DefinitionsAnalyzer {

    fun validate(
        ctx: RuleDSLParser.DefinitionsSectionContext,
        symbolTable: RuleSourceSymbolTable
    ): List<RuleDiagnostic.Analization> {
        val diagnostics = mutableListOf<RuleDiagnostic.Analization>()
        val expressionAnalyzer = ExpressionAnalyzer(
            symbolTable = symbolTable,
            diagnostics = diagnostics
        )
        ctx.definition().forEach { def ->
            validateDefinition(def, diagnostics, symbolTable, expressionAnalyzer)
        }
        return diagnostics
    }

    private fun validateDefinition(
        ctx: RuleDSLParser.DefinitionContext,
        diagnostics: MutableList<RuleDiagnostic.Analization>,
        symbolTable: RuleSourceSymbolTable,
        expressionAnalyzer: ExpressionAnalyzer
    ) {
        val id = ctx.bindingDefinitionName()
        val name = id.text
        val body = ctx.definitionBody()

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

        if (symbolTable.definitions.containsKey(name)) {
            diagnostics += RuleDiagnostic.DuplicateDefinitionError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                definitionName = name
            )
        } else {
            val startOffset = id.start.startIndex
            val stopOffset = body.stop?.stopIndex ?: Int.MAX_VALUE
            symbolTable.definitions[name] = startOffset..stopOffset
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