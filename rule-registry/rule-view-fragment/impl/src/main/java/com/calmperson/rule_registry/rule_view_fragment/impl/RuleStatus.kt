package com.calmperson.rule_registry.rule_view_fragment.impl

sealed class RuleStatus {
    class Valid : RuleStatus()
    class Invalid : RuleStatus()
    class LimitReached : RuleStatus()
}