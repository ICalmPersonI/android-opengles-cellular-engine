package com.calmperson.cellular_engine.rule.compiler.api

interface RuleCompiler {
    fun compile(source: CharSequence): RuleCompilationResult
}