package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Condition.Equals
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Condition.IsIn
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Condition.Less
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Condition.NotEquals
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Condition.Greater
import com.calmperson.cellular_engine.rule.api.RuleNodeValue.Constant.Declared

sealed class RuleNodeValue(val value: String) {
    
    sealed class Primitive(value: String) : RuleNodeValue(value)
    
    class Literal(val literal: UByte) : Primitive("${literal}u")
    
    class CountMoore(target: Primitive) : Primitive("countMoore(${target.value})")
    class CountVonNeumann(target: Primitive) : Primitive("countVonNeumann(${target.value})")
    object CountMooreLsb : Primitive("countMooreLsb()")
    object CountVonNeumannLsb : Primitive("countVonNeumannLsb()")
    
    object SumMoore : Primitive("sumMoore()")
    object SumVonNeumann : Primitive("sumVonNeumann()")
    
    class RawExp(expression: String) : Primitive(expression)

    
    sealed class Constant(val name: String) : Primitive(name) {
        
        sealed class BuiltIn(name: String) : Constant(name)
        
        object Self : BuiltIn("self")
        object Acc : BuiltIn("acc")
        
        object Nw : BuiltIn("nw")
        object N : BuiltIn("n")
        object Ne : BuiltIn("ne")
        object W : BuiltIn("w")
        object E : BuiltIn("e")
        object Sw : BuiltIn("sw")
        object S : BuiltIn("s")
        object Se : BuiltIn("se")
        
        class Declared(name: String) : Constant(name)
    }

    class Lbs(const: Constant) : Primitive("(${const.name} & 1u)")

    
    sealed class Condition(val condition: String) : RuleNodeValue(condition) {
        
        class Raw(condition: String) : Condition(condition)
        
        class Equals(value: Primitive) : Condition("acc == ${value.value}")
        class NotEquals(value: Primitive) : Condition("acc != ${value.value}")
        class Greater(value: Primitive) : Condition("acc > ${value.value}")
        class Less(value: Primitive) : Condition("acc < ${value.value}")
        class IsIn(values: List<Primitive>) : Condition(buildCondition(values)) {

            companion object {
                private fun buildCondition(values: List<Primitive>): String {
                    val sb = StringBuilder()
                    val or = " || "
                    for (value in values) {
                        sb.append("acc == ${value.value}").append(or)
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
            get() = Declared(this)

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

        fun eq(value: Primitive) = Equals(value)
        fun notEq(value: Primitive) = NotEquals(value)
        fun greater(value: Primitive) = Greater(value)
        fun less(value: Primitive) = Less(value)
        fun isIn(vararg values: Primitive) = IsIn(values.toList())
    }
}