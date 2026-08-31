package com.calmperson.cellular_engine.rule.api.shader

object RuleShaderSpec {

    sealed interface Function {
        val name: String
        val args: Int

        data object CountMoore : Function {
            override val name = "cm"
            override val args = 1
        }

        data object CountVonNeumann : Function {
            override val name = "cvn"
            override val args = 1
        }

        data object CountMooreLsb : Function {
            override val name = "cml"
            override val args = 0
        }

        data object CountVonNeumannLsb : Function {
            override val name = "cvnl"
            override val args = 0
        }

        data object SumMoore : Function {
            override val name = "sm"
            override val args = 0
        }

        data object SumVonNeumann : Function {
            override val name = "svn"
            override val args = 0
        }
    }

    sealed interface Constant {
        val name: String

        data object Acc : Constant {
            override val name = "acc"
        }

        data object Self : Constant {
            override val name = "self"
        }

        data object Nw : Constant {
            override val name = "nw"
        }

        data object N : Constant {
            override val name = "n"
        }

        data object Ne : Constant {
            override val name = "ne"
        }

        data object W : Constant {
            override val name = "w"
        }

        data object E : Constant {
            override val name = "e"
        }

        data object Sw : Constant {
            override val name = "sw"
        }

        data object S : Constant {
            override val name = "s"
        }

        data object Se : Constant {
            override val name = "se"
        }
    }

}