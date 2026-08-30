package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.dsl.builder.RuleBuilder
import com.calmperson.cellular_engine.rule.api.dsl.builder.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.api.dsl.RuleNodeValue
import com.calmperson.cellular_engine.rule.impl.RuleCompiler
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.cell_state_color_table.CellStateColorTableFactoryImpl
import com.calmperson.cellular_engine.rule.impl.expression.ExpressionValidatorImpl
import com.calmperson.cellular_engine.rule.impl.expression.Int2UintExpressionReplacerImpl
import com.calmperson.cellular_engine.rule.impl.rule_shader.RuleShaderGenerator
import com.calmperson.cellular_engine.rule.impl.validator.RuleTreeValidator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
object RuleBuilderFactoryImpl : RuleBuilderFactory {

    private val compiler = RuleCompiler(
        treeValidator = RuleTreeValidator(ExpressionValidatorImpl()),
        shaderGenerator = RuleShaderGenerator(Int2UintExpressionReplacerImpl())
    )

    override fun set(value: RuleNodeValue.Primitive): RuleBuilder {
        return RuleBuilderImpl(
            root = RuleNode.Initialization(expression = value.value),
            ruleCompiler = compiler
        )
    }

    override fun buildEmptyRule(name: String): Rule = compiler.compile(
        id = Uuid.random(),
        name = name,
        tree = null,
        constants = emptyMap(),
        cellStateColorTable = CellStateColorTableFactoryImpl.create()
    )

}