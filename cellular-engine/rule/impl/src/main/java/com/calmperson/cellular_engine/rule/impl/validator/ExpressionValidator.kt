package com.calmperson.cellular_engine.rule.impl.validator

import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ExpressionError

interface ExpressionValidator {
    fun validate(
        expression: String,
        constants: Set<String>,
    ): List<ExpressionError>
}