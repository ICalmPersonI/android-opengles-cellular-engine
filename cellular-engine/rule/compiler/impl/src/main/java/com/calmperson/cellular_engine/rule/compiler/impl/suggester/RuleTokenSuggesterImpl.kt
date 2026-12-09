package com.calmperson.cellular_engine.rule.compiler.impl.suggester

import com.calmperson.cellular_engine.rule.compiler.api.RuleSuggestion
import com.calmperson.cellular_engine.rule.compiler.api.RuleTokenSuggester
import com.calmperson.cellular_engine.rule.compiler.impl.CharSequenceCharStream
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.RuleSourceAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.lexer.RuleLexer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLLexer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleParser
import com.strumenta.antlr4c3.CodeCompletionCore
import org.antlr.v4.runtime.CommonTokenStream

class RuleTokenSuggesterImpl : RuleTokenSuggester {

    private companion object {
        val TOKEN_PRIORITY = mapOf(
            RuleDSLLexer.DOT to 0,
            RuleDSLLexer.LPAREN to 1,
            RuleDSLLexer.RPAREN to 2,
            RuleDSLLexer.MUL to 3,
            RuleDSLLexer.DIV to 4,
            RuleDSLLexer.PLUS to 5,
            RuleDSLLexer.MINUS to 6,
            RuleDSLLexer.LOGICAL_AND to 7,
            RuleDSLLexer.LOGICAL_OR to 8,
        )

        private val IGNORED_TOKENS = setOf(
            RuleDSLLexer.WS,
            RuleDSLLexer.LINE_COMMENT,
            RuleDSLLexer.INT,
            RuleDSLLexer.COLOR,
            RuleDSLLexer.EOF
        )

        val PREFERRED_RULES = setOf(
            RuleDSLParser.RULE_bindingStructFieldName,
            RuleDSLParser.RULE_bindingDefinitionName,
            RuleDSLParser.RULE_bindingStateName,
            RuleDSLParser.RULE_integer,
            RuleDSLParser.RULE_colorValue,
            RuleDSLParser.RULE_memberName,
            RuleDSLParser.RULE_stateFieldName,
            RuleDSLParser.RULE_outputState
        )
    }

    override fun suggestTokensAt(source: CharSequence, caretOffset: Int): RuleSuggestion {
        val lexer = RuleLexer(CharSequenceCharStream(source))
        val tokenStream = CommonTokenStream(lexer)

        tokenStream.fill()

        val parser = RuleParser(tokenStream)
        val tree = parser.parse()

        val core = CodeCompletionCore(parser)

        val analyzer = RuleSourceAnalyzer()
        val analyzationResult = analyzer.analyze(tree)
        val symbolTable = analyzationResult.symbolTable

        core.ignoredTokens = IGNORED_TOKENS
        core.preferredRules = PREFERRED_RULES

        val tokenIndex = findTokenIndexAtPosition(tokenStream, caretOffset)

        val candidates = core.collectCandidates(tokenIndex, null)
        val matchedRule = core.preferredRules.firstOrNull { candidates.rules.containsKey(it) }
        when (matchedRule) {
            RuleDSLParser.RULE_bindingStructFieldName -> return RuleSuggestion.EnterStructFieldName
            RuleDSLParser.RULE_bindingDefinitionName -> return RuleSuggestion.EnterDefinitionName
            RuleDSLParser.RULE_bindingStateName -> return RuleSuggestion.EnterStateName
            RuleDSLParser.RULE_colorValue -> return RuleSuggestion.EnterColor
            RuleDSLParser.RULE_integer -> return RuleSuggestion.EnterInteger

            RuleDSLParser.RULE_memberName,
            RuleDSLParser.RULE_stateFieldName -> return RuleSuggestion.Tokens(symbolTable.structFields.keys.toList())

            RuleDSLParser.RULE_outputState -> return RuleSuggestion.Tokens(symbolTable.states.toList())
        }

        val suggestions = mutableListOf<String>()

        if (candidates.tokens.containsKey(RuleDSLLexer.ID)) {
            suggestions.addAll(
                symbolTable.definitions
                    .filter { (_, range) -> range.last < caretOffset }
                    .keys
            )
            suggestions.addAll(symbolTable.constants)
            suggestions.addAll(symbolTable.functions.keys)
        }

        val vocabulary = parser.vocabulary
        candidates.tokens.keys
            .filter { it != RuleDSLLexer.ID }
            .sortedBy {
                TOKEN_PRIORITY[it] ?: Int.MAX_VALUE
            }.forEach { tokenId ->
                suggestions.add(vocabulary.getDisplayName(tokenId))
            }

        return RuleSuggestion.Tokens(suggestions)
    }

    private fun findTokenIndexAtPosition(tokens: CommonTokenStream, position: Int): Int {
        val allTokens = tokens.tokens

        for (i in allTokens.indices) {
            val token = allTokens[i]
            if (token.startIndex >= position) {
                return token.tokenIndex
            }
        }

        return maxOf(0, allTokens.size - 1)
    }
}