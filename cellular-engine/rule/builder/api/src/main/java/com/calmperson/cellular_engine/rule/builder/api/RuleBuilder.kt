package com.calmperson.cellular_engine.rule.builder.api

import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.action_op.ArithmeticOp
import com.calmperson.cellular_engine.rule.api.action_op.BitwiseOp
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable

interface RuleBuilder {

    data class RuleConfig(
        val name: String,
        val constants: Map<RuleBuilderValue.Constant.Declared, RuleBuilderValue.Literal> = emptyMap(),
        val cellStateColorTable: CellStateColorTable
    )

    interface ConditionalBuilder {
        infix fun otherwise(
            branch: RuleBuilder.() -> RuleBuilder
        ): RuleBuilder
    }

    fun op(op: ActionOp, value: RuleBuilderValue.Primitive): RuleBuilder

    fun whenever(
        condition: RuleBuilderValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): ConditionalBuilder

    fun doIf(
        condition: RuleBuilderValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): RuleBuilder

    infix fun buildWith(config: RuleConfig): Rule

}

operator fun RuleBuilder.plus(v: RuleBuilderValue.Primitive) = op(ArithmeticOp.Plus, v)
operator fun RuleBuilder.minus(v: RuleBuilderValue.Primitive) = op(ArithmeticOp.Minus, v)
operator fun RuleBuilder.times(v: RuleBuilderValue.Primitive) = op(ArithmeticOp.Multiply, v)
operator fun RuleBuilder.div(v: RuleBuilderValue.Primitive) = op(ArithmeticOp.Divide, v)
operator fun RuleBuilder.rem(v: RuleBuilderValue.Primitive) = op(ArithmeticOp.Mod, v)

infix fun RuleBuilder.shl(v: RuleBuilderValue.Primitive): RuleBuilder = op(BitwiseOp.Shl, v)
infix fun RuleBuilder.shr(v: RuleBuilderValue.Primitive): RuleBuilder = op(BitwiseOp.Shr, v)
infix fun RuleBuilder.or(v: RuleBuilderValue.Primitive): RuleBuilder = op(BitwiseOp.Or, v)
infix fun RuleBuilder.and(v: RuleBuilderValue.Primitive): RuleBuilder = op(BitwiseOp.And, v)
infix fun RuleBuilder.xor(v: RuleBuilderValue.Primitive): RuleBuilder = op(BitwiseOp.Xor, v)
