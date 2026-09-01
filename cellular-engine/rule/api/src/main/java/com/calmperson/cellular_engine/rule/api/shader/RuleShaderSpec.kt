package com.calmperson.cellular_engine.rule.api.shader

object RuleShaderSpec {

    sealed interface Function {
        val name: String
        val args: List<Arg>

        sealed interface Arg {
            val name: String
            data object Target : Arg {
                override val name: String = "target"
            }
        }

        data object CountMoore : Function {
            override val name = "cm"
            override val args: List<Arg> = listOf(Arg.Target)
        }

        data object CountVonNeumann : Function {
            override val name = "cvn"
            override val args: List<Arg> = listOf(Arg.Target)
        }

        data object CountMooreLsb : Function {
            override val name = "cml"
            override val args: List<Arg> = emptyList()
        }

        data object CountVonNeumannLsb : Function {
            override val name = "cvnl"
            override val args: List<Arg> = emptyList()
        }

        data object SumMoore : Function {
            override val name = "sm"
            override val args: List<Arg> = emptyList()
        }

        data object SumVonNeumann : Function {
            override val name = "svn"
            override val args: List<Arg> = emptyList()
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