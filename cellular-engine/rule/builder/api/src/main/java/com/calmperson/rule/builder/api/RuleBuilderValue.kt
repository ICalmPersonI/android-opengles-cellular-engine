package com.calmperson.rule.builder.api

import com.calmperson.cellular_engine.rule.api.shader.RuleShaderSpec

sealed class RuleBuilderValue(val value: String) {

    sealed class Primitive(value: String) : RuleBuilderValue(value)

    class Literal(val literal: UByte) : Primitive(literal.toString())

    class CountMoore(target: Primitive) : Primitive("${RuleShaderSpec.Function.CountMoore.name}(${target.value})")
    class CountVonNeumann(target: Primitive) : Primitive("${RuleShaderSpec.Function.CountVonNeumann.name}((${target.value})")
    object CountMooreLsb : Primitive("${RuleShaderSpec.Function.CountMooreLsb.name}()")
    object CountVonNeumannLsb : Primitive("${RuleShaderSpec.Function.CountVonNeumannLsb.name}()")

    object SumMoore : Primitive("${RuleShaderSpec.Function.SumMoore.name}()")
    object SumVonNeumann : Primitive("${RuleShaderSpec.Function.SumVonNeumann.name}()")

    class RawExp(expression: String) : Primitive(expression)


    sealed class Constant(val name: String) : Primitive(name) {

        sealed class BuiltIn(name: String) : Constant(name)

        object Self : BuiltIn(RuleShaderSpec.Constant.Self.name)
        object Acc : BuiltIn(RuleShaderSpec.Constant.Acc.name)

        object Nw : BuiltIn(RuleShaderSpec.Constant.Nw.name)
        object N : BuiltIn(RuleShaderSpec.Constant.N.name)
        object Ne : BuiltIn(RuleShaderSpec.Constant.Ne.name)
        object W : BuiltIn(RuleShaderSpec.Constant.W.name)
        object E : BuiltIn(RuleShaderSpec.Constant.E.name)
        object Sw : BuiltIn(RuleShaderSpec.Constant.Sw.name)
        object S : BuiltIn(RuleShaderSpec.Constant.S.name)
        object Se : BuiltIn(RuleShaderSpec.Constant.Se.name)

        class Declared(name: String) : Constant(name)
    }

    class Lbs(const: Constant) : Primitive("(${const.name} & 1)")


    sealed class Condition(val condition: String) : RuleBuilderValue(condition) {

        class Raw(condition: String) : Condition(condition)

        class Equals(value: Primitive) : Condition("${RuleShaderSpec.Constant.Acc.name} == ${value.value}")
        class NotEquals(value: Primitive) : Condition("${RuleShaderSpec.Constant.Acc.name} != ${value.value}")
        class Greater(value: Primitive) : Condition("${RuleShaderSpec.Constant.Acc.name} > ${value.value}")
        class Less(value: Primitive) : Condition("${RuleShaderSpec.Constant.Acc.name} < ${value.value}")
        class IsIn(values: List<Primitive>) : Condition(buildCondition(values)) {

            companion object {
                private fun buildCondition(values: List<Primitive>): String {
                    val sb = StringBuilder()
                    val or = " || "
                    for (value in values) {
                        sb.append("${RuleShaderSpec.Constant.Acc.name} == ${value.value}").append(or)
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