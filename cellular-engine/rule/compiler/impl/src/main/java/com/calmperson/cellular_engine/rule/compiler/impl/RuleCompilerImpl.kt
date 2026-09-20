package com.calmperson.cellular_engine.rule.compiler.impl

import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec
import com.calmperson.cellular_engine.rule.compiler.api.RuleToken
import com.calmperson.cellular_engine.rule.compiler.impl.color_scheme.ColorSchemeCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.color_scheme.ColorSchemeValidator
import com.calmperson.cellular_engine.rule.compiler.impl.color_scheme.StructInfo
import com.calmperson.cellular_engine.rule.compiler.impl.definitions.DefinitionsCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.definitions.DefinitionsValidator
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.lexer.RuleLexer
import com.calmperson.cellular_engine.rule.compiler.impl.output.OutputCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.output.OutputValidator
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLLexer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleParser
import com.calmperson.cellular_engine.rule.compiler.impl.states.StatesCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.states.StatesValidator
import com.calmperson.cellular_engine.rule.compiler.impl.struct.StructCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.struct.StructValidator
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.Token



class RuleCompilerImpl : RuleCompiler {

    private val validationContext = ValidationContext()

    private val expressionCompiler = ExpressionCompiler()


    private val structValidator = StructValidator(validationContext)
    private val structCompiler = StructCompiler()

    private val definitionsValidator = DefinitionsValidator(validationContext)
    private val definitionsCompiler = DefinitionsCompiler(expressionCompiler)

    private val statesValidator = StatesValidator(validationContext)
    private val statesCompiler = StatesCompiler(expressionCompiler)

    private val outputValidator = OutputValidator(validationContext)
    private val outputCompiler = OutputCompiler(expressionCompiler)

    private val colorSchemeValidator = ColorSchemeValidator()
    private val colorSchemeCompiler = ColorSchemeCompiler()

    override fun compile(source: String): RuleCompilationResult {
        val lexer = RuleLexer(CharStreams.fromString(source))
        val tokens = lexer.allTokens
        lexer.reset()

        val parser = RuleParser(CommonTokenStream(lexer))
        val tree = parser.parse()
        if (lexer.diagnostic.isNotEmpty() || parser.diagnostic.isNotEmpty()) {
            return RuleCompilationResult.Failure(
                tokens = tokens.mapNotNull(::mapToken),
                source = source,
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
                source = source,
                diagnostic = diagnostic
            )
        }


        val struct = structCompiler.compile(tree.structSection())

        val colorSchemeValidationResult = colorSchemeValidator.validate(
            ctx = tree.colorSchemeSection(),
            structInfo = StructInfo(fields = struct.fields.map { StructInfo.FieldInfo(it.name, it.bits) })
        )
        if (colorSchemeValidationResult.isNotEmpty()) {
            return RuleCompilationResult.Failure(
                tokens = tokens.mapNotNull(::mapToken),
                source = source,
                diagnostic = colorSchemeValidationResult
            )
        }

        return RuleCompilationResult.Success(
            tokens = tokens.mapNotNull(::mapToken),
            source = source,
            definition = RuleDefinition(
                struct = struct,
                definitions = definitionsCompiler.compile(tree.definitionsSection()),
                states = statesCompiler.compile(tree.statesSection()),
                output = outputCompiler.compile(tree.outputSection()),
                colorScheme = colorSchemeCompiler.compile(tree.colorSchemeSection()),
                source = source
            )
        )
    }

    fun mapToken(token: Token): RuleToken? {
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
            RuleDSLLexer.UINT,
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

}