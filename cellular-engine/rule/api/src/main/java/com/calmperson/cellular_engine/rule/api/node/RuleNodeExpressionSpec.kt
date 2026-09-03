package com.calmperson.cellular_engine.rule.api.node

object RuleNodeExpressionSpec {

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

    sealed interface Operator {
        val name: String

        sealed interface Arithmetic : Operator {

            data object Plus : Arithmetic {
                override val name = "+"
            }

            data object Minus : Arithmetic {
                override val name = "-"
            }

            data object Multiply : Arithmetic {
                override val name = "*"
            }

            data object Divide : Arithmetic {
                override val name = "/"
            }

            data object Modulo : Arithmetic {
                override val name = "%"
            }

        }
        sealed interface Comparison : Operator {

            data object Less : Comparison {
                override val name = "<"
            }

            data object LessEqual : Comparison {
                override val name = "<="
            }

            data object Greater : Comparison {
                override val name = ">"
            }

            data object GreaterEqual : Comparison {
                override val name = ">="
            }

            data object Equal : Comparison {
                override val name = "=="
            }

            data object NotEqual : Comparison {
                override val name = "!="
            }

        }
        sealed interface Logical : Operator {

            data object LogicalAnd : Logical {
                override val name = "&&"
            }

            data object LogicalOr : Logical {
                override val name = "||"
            }

        }
        sealed interface Bitwise : Operator {

            data object And : Bitwise {
                override val name = "&"
            }

            data object Xor : Bitwise {
                override val name = "^"
            }

            data object Or : Bitwise {
                override val name = "|"
            }

            data object BitwiseNot : Bitwise {
                override val name = "~"
            }

            data object ShiftLeft : Bitwise {
                override val name = "<<"
            }

            data object ShiftRight : Bitwise {
                override val name = ">>"
            }

        }

    }

}