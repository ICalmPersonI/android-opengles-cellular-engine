package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.cellular_engine.rule.api.node.RuleNodeValidationResult

interface RuleNodeValidator {
    fun validateNode(
        thisType: RuleNodeType, parentType: RuleNodeType?,
        expression: String, constants: Set<String>
    ): RuleNodeValidationResult
}