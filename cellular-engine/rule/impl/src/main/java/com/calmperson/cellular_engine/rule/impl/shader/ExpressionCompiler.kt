package com.calmperson.cellular_engine.rule.impl.shader

interface ExpressionCompiler {
    fun compile(expression: String): String
}