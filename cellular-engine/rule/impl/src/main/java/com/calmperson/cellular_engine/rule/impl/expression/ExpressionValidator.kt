package com.calmperson.cellular_engine.rule.impl.expression

import com.calmperson.cellular_engine.rule.api.validator.ExpressionError

interface ExpressionValidator {
    fun validate(expression: String, userConstants: Set<String>): List<ExpressionError>
}