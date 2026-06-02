package com.calmperson.rule_registry.rule_view.tree.parser

internal interface NodeMeasurer {
    fun measureWidth(dummy: RuleTreeNodeDummy): Float
    fun measureHeight(dummy: RuleTreeNodeDummy): Float
}