package com.calmperson.cellular_engine.rule.compiler.impl

import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.api.RuleToken
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.AnalyzationResult
import com.calmperson.cellular_engine.rule.compiler.impl.sections.color_scheme.ColorSchemeCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.sections.definitions.DefinitionsCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.sections.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.lexer.RuleLexer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.output.OutputCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleParser
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.RuleSourceAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.RuleSourceSymbolTable
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLLexer
import com.calmperson.cellular_engine.rule.compiler.impl.sections.initial_state.InitialStateCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.sections.states.StatesCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.sections.struct.StructCompiler
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.Token


class RuleCompilerImpl : RuleCompiler {

    private val expressionCompiler = ExpressionCompiler()

    private val initialStateCompiler = InitialStateCompiler()
    private val structCompiler = StructCompiler()
    private val definitionsCompiler = DefinitionsCompiler(expressionCompiler)
    private val statesCompiler = StatesCompiler(expressionCompiler)
    private val outputCompiler = OutputCompiler(expressionCompiler)
    private val colorSchemeCompiler = ColorSchemeCompiler()


    override fun compile(source: CharSequence): RuleCompilationResult {
        val lexer = RuleLexer(CharSequenceCharStream(source))
        val tokens = lexer.allTokens
        lexer.reset()

        val parser = RuleParser(CommonTokenStream(lexer))
        val tree = parser.parse()
        if (lexer.diagnostic.isNotEmpty() || parser.diagnostic.isNotEmpty()) {
            return RuleCompilationResult.Failure(
                tokens = tokens.mapNotNull { token -> token.map() },
                source = source.toString(),
                diagnostic = lexer.diagnostic + parser.diagnostic
            )
        }


        val analyzer = RuleSourceAnalyzer()
        val analyzationResult = analyzer.analyze(tree)

        analyzationResult.initialState.handle(
            source = source.toString(),
            tokens = tokens,
            symbolTable = analyzationResult.symbolTable
        )?.let { return it }
        analyzationResult.struct.handle(
            source = source.toString(),
            tokens = tokens,
            symbolTable = analyzationResult.symbolTable
        )?.let { return it }
        analyzationResult.definitions.handle(
            source = source.toString(),
            tokens = tokens,
            symbolTable = analyzationResult.symbolTable
        )?.let { return it }
        analyzationResult.states.handle(
            source = source.toString(),
            tokens = tokens,
            symbolTable = analyzationResult.symbolTable
        )?.let { return it }
        analyzationResult.output.handle(
            source = source.toString(),
            tokens = tokens,
            symbolTable = analyzationResult.symbolTable
        )?.let { return it }
        analyzationResult.colorScheme.handle(
            source = source.toString(),
            tokens = tokens,
            symbolTable = analyzationResult.symbolTable
        )?.let { return it }

        return RuleCompilationResult.Success(
            tokens = tokens.mapNotNull { token -> token.map(analyzationResult.symbolTable) },
            source = source.toString(),
            definition = RuleDefinition(
                initialState = initialStateCompiler.compile(tree.initialStateSection()),
                struct = structCompiler.compile(tree.structSection()),
                definitions = definitionsCompiler.compile(tree.definitionsSection()),
                states = statesCompiler.compile(tree.statesSection()),
                output = outputCompiler.compile(tree.outputSection()),
                colorScheme = colorSchemeCompiler.compile(tree.colorSchemeSection())
            )
        )
    }

    private fun Token.map(symbolTable: RuleSourceSymbolTable? = null): RuleToken? {
        val start = startIndex
        val endExclusive = stopIndex + 1
        val text = text
        return when (type) {

            RuleDSLLexer.LINE_COMMENT -> RuleToken.Comment(start, endExclusive)

            // Keywords
            RuleDSLLexer.INITIAL_STATE,
            RuleDSLLexer.STRUCT,
            RuleDSLLexer.DEFINITIONS,
            RuleDSLLexer.STATES,
            RuleDSLLexer.OUTPUT,
            RuleDSLLexer.DEFAULT,
            RuleDSLLexer.COLOR_SCHEME,
            RuleDSLLexer.COLORS,
            RuleDSLLexer.GRADIENT -> RuleToken.Keyword(start, endExclusive)

            // Functions
            RuleDSLLexer.EMPTY,
            RuleDSLLexer.RADIAL_WAVES,
            RuleDSLLexer.SQUARE,
            RuleDSLLexer.RANDOM,
            RuleDSLLexer.FILL,
            RuleDSLLexer.RANDOM_COLORS -> RuleToken.Function(start, endExclusive)

            // Identifiers / literals
            RuleDSLLexer.ID -> {
                val table = symbolTable ?: return RuleToken.Unknown(start, endExclusive)
                when {
                    table.constants.contains(text) -> RuleToken.Constant(start, endExclusive)
                    table.functions.contains(text) -> RuleToken.Function(start, endExclusive)
                    table.structFields.contains(text) -> RuleToken.StructField(start, endExclusive)
                    table.definitions.contains(text) -> RuleToken.Definition(start, endExclusive)
                    table.states.contains(text) -> RuleToken.State(start, endExclusive)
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

    private fun AnalyzationResult.handle(
        source: String,
        tokens: List<Token>,
        symbolTable: RuleSourceSymbolTable
    ): RuleCompilationResult.Failure? = when (this) {
        is AnalyzationResult.Exception -> throw this.exception
        is AnalyzationResult.Diagnostic -> if (this.diagnostic.isNotEmpty()) {
            RuleCompilationResult.Failure(
                tokens = tokens.mapNotNull { token -> token.map(symbolTable) },
                source = source,
                diagnostic = this.diagnostic
            )
        } else {
            null
        }
    }

}