package com.calmperson.rule.expression.api


interface ExpressionValidator {
    fun validate(
        expression: String,
        constants: Set<String>,
    ): List<ExpressionError>
}