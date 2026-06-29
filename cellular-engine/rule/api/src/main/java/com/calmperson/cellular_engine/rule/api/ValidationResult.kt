package com.calmperson.cellular_engine.rule.api

import kotlin.reflect.KClass

sealed class ValidationResult() {
    class Ok() : ValidationResult()
    class Error(val expectedTypes: List<KClass<out RuleNodeType>>) : ValidationResult()

}