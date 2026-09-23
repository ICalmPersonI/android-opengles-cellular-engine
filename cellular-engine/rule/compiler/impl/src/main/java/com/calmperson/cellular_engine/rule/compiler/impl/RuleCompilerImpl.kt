package com.calmperson.cellular_engine.rule.compiler.impl

import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec
import com.calmperson.cellular_engine.rule.compiler.api.RuleToken
import com.calmperson.cellular_engine.rule.compiler.api.RuleSuggestion
import com.calmperson.cellular_engine.rule.compiler.impl.color_scheme.ColorSchemeCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.color_scheme.ColorSchemeValidator
import com.calmperson.cellular_engine.rule.compiler.impl.color_scheme.StructInfo
import com.calmperson.cellular_engine.rule.compiler.impl.definitions.DefinitionsCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.definitions.DefinitionsValidator
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionValidator
import com.calmperson.cellular_engine.rule.compiler.impl.lexer.RuleLexer
import com.calmperson.cellular_engine.rule.compiler.impl.output.OutputCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.output.OutputValidator
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLLexer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleParser
import com.calmperson.cellular_engine.rule.compiler.impl.states.StatesCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.states.StatesValidator
import com.calmperson.cellular_engine.rule.compiler.impl.struct.StructCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.struct.StructValidator
import com.strumenta.antlr4c3.CodeCompletionCore
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.Token


class RuleCompilerImpl : RuleCompiler {

    private val validationContext = ValidationContext()

    private val expressionValidator = ExpressionValidator(validationContext)
    private val expressionCompiler = ExpressionCompiler()


    private val structValidator = StructValidator(validationContext)
    private val structCompiler = StructCompiler()

    private val definitionsValidator = DefinitionsValidator(validationContext, expressionValidator)
    private val definitionsCompiler = DefinitionsCompiler(expressionCompiler)

    private val statesValidator = StatesValidator(validationContext, expressionValidator)
    private val statesCompiler = StatesCompiler(expressionCompiler)

    private val outputValidator = OutputValidator(validationContext, expressionValidator)
    private val outputCompiler = OutputCompiler(expressionCompiler)

    private val colorSchemeValidator = ColorSchemeValidator()
    private val colorSchemeCompiler = ColorSchemeCompiler()

    override fun compile(source: CharSequence): RuleCompilationResult {
        val lexer = RuleLexer(CharSequenceCharStream(source))
        val tokens = lexer.allTokens
        lexer.reset()

        val parser = RuleParser(CommonTokenStream(lexer))
        val tree = parser.parse()
        if (lexer.diagnostic.isNotEmpty() || parser.diagnostic.isNotEmpty()) {
            return RuleCompilationResult.Failure(
                tokens = tokens.mapNotNull(::mapToken),
                source = source.toString(),
                diagnostic = lexer.diagnostic + parser.diagnostic
            )
        }

        validationContext.clear()
        RuleSpec.FUNCTIONS.forEach(validationContext.functions::put)
        RuleSpec.CONSTANTS.forEach(validationContext.constants::add)

        val diagnostic = structValidator.validate(tree.structSection()) +
                definitionsValidator.validate(tree.definitionsSection()) +
                statesValidator.validate(tree.statesSection()) +
                outputValidator.validate(tree.outputSection())
        if (diagnostic.isNotEmpty()) {
            return RuleCompilationResult.Failure(
                tokens = tokens.mapNotNull(::mapToken),
                source = source.toString(),
                diagnostic = diagnostic
            )
        }


        val struct = structCompiler.compile(tree.structSection())

        val colorSchemeValidationResult = colorSchemeValidator.validate(
            ctx = tree.colorSchemeSection(),
            structInfo = StructInfo(fields = struct.fields.map {
                StructInfo.FieldInfo(
                    it.name,
                    it.bits
                )
            })
        )
        if (colorSchemeValidationResult.isNotEmpty()) {
            return RuleCompilationResult.Failure(
                tokens = tokens.mapNotNull(::mapToken),
                source = source.toString(),
                diagnostic = colorSchemeValidationResult
            )
        }

        return RuleCompilationResult.Success(
            tokens = tokens.mapNotNull(::mapToken),
            source = source.toString(),
            definition = RuleDefinition(
                struct = struct,
                definitions = definitionsCompiler.compile(tree.definitionsSection()),
                states = statesCompiler.compile(tree.statesSection()),
                output = outputCompiler.compile(tree.outputSection()),
                colorScheme = colorSchemeCompiler.compile(tree.colorSchemeSection())
            )
        )
    }

    private fun mapToken(token: Token): RuleToken? {
        val start = token.startIndex
        val endExclusive = token.stopIndex + 1
        val text = token.text
        return when (token.type) {

            RuleDSLLexer.LINE_COMMENT -> RuleToken.Comment(start, endExclusive)

            // Keywords
            RuleDSLLexer.STRUCT,
            RuleDSLLexer.DEFINITIONS,
            RuleDSLLexer.STATES,
            RuleDSLLexer.OUTPUT,
            RuleDSLLexer.DEFAULT,
            RuleDSLLexer.COLOR_SCHEME,
            RuleDSLLexer.COLORS,
            RuleDSLLexer.FILL,
            RuleDSLLexer.RANDOM_COLORS,
            RuleDSLLexer.GRADIENT -> RuleToken.Keyword(start, endExclusive)

            // Identifiers / literals
            RuleDSLLexer.ID -> {
                when {
                    validationContext.constants.contains(text) -> RuleToken.Constant(start, endExclusive)
                    validationContext.functions.contains(text) -> RuleToken.Function(start, endExclusive)
                    validationContext.structFields.contains(text) -> RuleToken.StructField(start, endExclusive)
                    validationContext.definitions.contains(text) -> RuleToken.Definition(start, endExclusive)
                    validationContext.states.contains(text) -> RuleToken.State(start, endExclusive)
                    else -> RuleToken.Unknown(start, endExclusive)
                }
            }

            RuleDSLLexer.INT -> RuleToken.Number(start, endExclusive)

            RuleDSLLexer.COLOR -> RuleToken.Color(start, endExclusive)

            // Operators
            RuleDSLLexer.ARROW,
            RuleDSLLexer.LOGICAL_AND,
            RuleDSLLexer.LOGICAL_OR,
            RuleDSLLexer.SHIFT_LEFT,
            RuleDSLLexer.SHIFT_RIGHT,
            RuleDSLLexer.LTE,
            RuleDSLLexer.GTE,
            RuleDSLLexer.EQ,
            RuleDSLLexer.NEQ,
            RuleDSLLexer.NOT,
            RuleDSLLexer.BIT_AND,
            RuleDSLLexer.BIT_XOR,
            RuleDSLLexer.BIT_OR,
            RuleDSLLexer.PLUS,
            RuleDSLLexer.MINUS,
            RuleDSLLexer.MUL,
            RuleDSLLexer.DIV,
            RuleDSLLexer.MOD,
            RuleDSLLexer.LT,
            RuleDSLLexer.GT,
            RuleDSLLexer.ASSIGN -> RuleToken.Operator(start, endExclusive)

            // Punctuation
            RuleDSLLexer.LBRACK,
            RuleDSLLexer.RBRACK,
            RuleDSLLexer.DOT,
            RuleDSLLexer.COLON,
            RuleDSLLexer.COMMA,
            RuleDSLLexer.LPAREN,
            RuleDSLLexer.RPAREN,
            RuleDSLLexer.SEMI -> RuleToken.Punctuation(start, endExclusive)

            Token.EOF -> null

            else -> null
        }
    }

    override fun suggestTokensAt(source: CharSequence, caretOffset: Int): RuleSuggestion {
        val lexer = RuleLexer(CharSequenceCharStream(source))
        val tokenStream = CommonTokenStream(lexer)

        tokenStream.fill()

        val parser = RuleParser(tokenStream)
        val core = CodeCompletionCore(parser)

        core.ignoredTokens = setOf(
            RuleDSLLexer.WS,
            RuleDSLLexer.LINE_COMMENT,
            RuleDSLLexer.INT,
            RuleDSLLexer.COLOR,
            RuleDSLLexer.EOF
        )

        core.preferredRules = setOf(
            RuleDSLParser.RULE_bindingStructFieldName,
            RuleDSLParser.RULE_bindingDefinitionName,
            RuleDSLParser.RULE_bindingStateName,
            RuleDSLParser.RULE_integer,
            RuleDSLParser.RULE_colorValue,
            RuleDSLParser.RULE_memberName,
            RuleDSLParser.RULE_stateFieldName,
            RuleDSLParser.RULE_outputState
        )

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
            RuleDSLParser.RULE_stateFieldName -> return RuleSuggestion.Tokens(validationContext.structFields.toList())

            RuleDSLParser.RULE_outputState -> return RuleSuggestion.Tokens(validationContext.states.toList())
        }

        val suggestions = mutableListOf<String>()
        val vocabulary = parser.vocabulary

        for (tokenId in candidates.tokens.keys) {

            when (tokenId) {
                RuleDSLLexer.ID -> suggestions.addAll(
                    listOf(
                        validationContext.definitions.filter { (_, range) -> range.last < caretOffset }.keys,
                        validationContext.constants,
                        validationContext.functions.keys,
                    ).flatMap { it }
                )
                else -> suggestions.add(vocabulary.getDisplayName(tokenId))
            }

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