package com.calmperson.cellular_engine.rule.builder.api

import com.calmperson.cellular_engine.rule.api.node.RuleNodeExpressionSpec

sealed class RuleBuilderValue(val value: String) {

    sealed class Primitive(value: String) : RuleBuilderValue(value)

    class Literal(val literal: UByte) : Primitive(literal.toString())

    class CountMoore(target: Primitive) : Primitive("${RuleNodeExpressionSpec.Function.CountMoore.name}(${target.value})")
    class CountVonNeumann(target: Primitive) : Primitive("${RuleNodeExpressionSpec.Function.CountVonNeumann.name}((${target.value})")
    object CountMooreLsb : Primitive("${RuleNodeExpressionSpec.Function.CountMooreLsb.name}()")
    object CountVonNeumannLsb : Primitive("${RuleNodeExpressionSpec.Function.CountVonNeumannLsb.name}()")

    object SumMoore : Primitive("${RuleNodeExpressionSpec.Function.SumMoore.name}()")
    object SumVonNeumann : Primitive("${RuleNodeExpressionSpec.Function.SumVonNeumann.name}()")

    class RawExp(expression: String) : Primitive(expression)


    sealed class Constant(val name: String) : Primitive(name) {

        sealed class BuiltIn(name: String) : Constant(name)

        object Self : BuiltIn(RuleNodeExpressionSpec.Constant.Self.name)
        object Acc : BuiltIn(RuleNodeExpressionSpec.Constant.Acc.name)

        object Nw : BuiltIn(RuleNodeExpressionSpec.Constant.Nw.name)
        object N : BuiltIn(RuleNodeExpressionSpec.Constant.N.name)
        object Ne : BuiltIn(RuleNodeExpressionSpec.Constant.Ne.name)
        object W : BuiltIn(RuleNodeExpressionSpec.Constant.W.name)
        object E : BuiltIn(RuleNodeExpressionSpec.Constant.E.name)
        object Sw : BuiltIn(RuleNodeExpressionSpec.Constant.Sw.name)
        object S : BuiltIn(RuleNodeExpressionSpec.Constant.S.name)
        object Se : BuiltIn(RuleNodeExpressionSpec.Constant.Se.name)

        class Declared(name: String) : Constant(name)
    }

    class Lbs(const: Constant) : Primitive("(${const.name} & 1)")


    sealed class Condition(val condition: String) : RuleBuilderValue(condition) {

        class Raw(condition: String) : Condition(condition)

        class Equals(value: Primitive) : Condition("${RuleNodeExpressionSpec.Constant.Acc.name} == ${value.value}")
        class NotEquals(value: Primitive) : Condition("${RuleNodeExpressionSpec.Constant.Acc.name} != ${value.value}")
        class Greater(value: Primitive) : Condition("${RuleNodeExpressionSpec.Constant.Acc.name} > ${value.value}")
        class Less(value: Primitive) : Condition("${RuleNodeExpressionSpec.Constant.Acc.name} < ${value.value}")
        class IsIn(values: List<Primitive>) : Condition(buildCondition(values)) {

            companion object {
                private fun buildCondition(values: List<Primitive>): String {
                    val sb = StringBuilder()
                    val or = " || "
                    for (value in values) {
                        sb.append("${RuleNodeExpressionSpec.Constant.Acc.name} == ${value.value}").append(or)
                    }
                    sb.setLength(sb.length - or.length)
                    return sb.toString()
                }
            }
        }

    }

    companion object {
        val Constant.lsb
            get() = Lbs(this)

        val Int.lit: Literal
            get() {
                require(this in 0..255) { "Literal value must be between 0 and 255, got $this" }
                return Literal(this.toUByte())
            }

        val String.const
            get() = Constant.Declared(this)

        val String.exp
            get() = RawExp(this)

        val String.cond
            get() = Condition.Raw(this)

        fun cm(target: Primitive): Primitive = CountMoore(target)
        fun cvn(target: Primitive): Primitive = CountVonNeumann(target)

        fun cmLsb(): Primitive = CountMooreLsb
        fun cvnLsb(): Primitive = CountVonNeumannLsb

        fun sm(): Primitive = SumMoore
        fun svn(): Primitive = SumVonNeumann

        fun eq(value: Primitive) = Condition.Equals(value)
        fun notEq(value: Primitive) = Condition.NotEquals(value)
        fun greater(value: Primitive) = Condition.Greater(value)
        fun less(value: Primitive) = Condition.Less(value)
        fun isIn(vararg values: Primitive) = Condition.IsIn(values.toList())
    }
}