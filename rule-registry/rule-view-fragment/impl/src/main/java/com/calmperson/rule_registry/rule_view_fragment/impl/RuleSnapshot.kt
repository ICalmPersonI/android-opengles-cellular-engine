package com.calmperson.rule_registry.rule_view_fragment.impl

import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult

data class RuleSnapshot(
    val compilationResult: RuleCompilationResult,
    var selectionStart: Int,
    var selectionEnd: Int = selectionStart
)