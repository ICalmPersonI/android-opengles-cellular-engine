package com.calmperson.rule.expression.api


interface ExpressionCompiler {
    fun compile(expression: String): String
}