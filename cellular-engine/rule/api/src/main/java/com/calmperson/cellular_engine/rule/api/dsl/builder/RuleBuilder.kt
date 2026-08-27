package com.calmperson.cellular_engine.rule.api.dsl.builder

import com.calmperson.cellular_engine.rule.api.ActionOp
import com.calmperson.cellular_engine.rule.api.ArithmeticOp
import com.calmperson.cellular_engine.rule.api.BitwiseOp
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.dsl.RuleNodeValue

interface RuleBuilder {

    data class RuleConfig(
        val name: String,
        val constants: Map<RuleNodeValue.Constant.Declared, RuleNodeValue.Literal> = emptyMap(),
        val cellStateColorTable: CellStateColorTable
    )

    interface ConditionalBuilder {
        infix fun otherwise(
            branch: RuleBuilder.() -> RuleBuilder
        ): RuleBuilder
    }

    fun op(op: ActionOp, value: RuleNodeValue.Primitive): RuleBuilder

    fun whenever(
        condition: RuleNodeValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): ConditionalBuilder

    fun doIf(
        condition: RuleNodeValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): RuleBuilder

    infix fun buildWith(config: RuleConfig): Rule

}

operator fun RuleBuilder.plus(v: RuleNodeValue.Primitive) = op(ArithmeticOp.Plus, v)
operator fun RuleBuilder.minus(v: RuleNodeValue.Primitive) = op(ArithmeticOp.Minus, v)
operator fun RuleBuilder.times(v: RuleNodeValue.Primitive) = op(ArithmeticOp.Multiply, v)
operator fun RuleBuilder.div(v: RuleNodeValue.Primitive) = op(ArithmeticOp.Divide, v)
operator fun RuleBuilder.rem(v: RuleNodeValue.Primitive) = op(ArithmeticOp.Mod, v)

infix fun RuleBuilder.shl(v: RuleNodeValue.Primitive): RuleBuilder = op(BitwiseOp.Shl, v)
infix fun RuleBuilder.shr(v: RuleNodeValue.Primitive): RuleBuilder = op(BitwiseOp.Shr, v)
infix fun RuleBuilder.or(v: RuleNodeValue.Primitive): RuleBuilder = op(BitwiseOp.Or, v)
infix fun RuleBuilder.and(v: RuleNodeValue.Primitive): RuleBuilder = op(BitwiseOp.And, v)
infix fun RuleBuilder.xor(v: RuleNodeValue.Primitive): RuleBuilder = op(BitwiseOp.Xor, v)
