package com.calmperson.rule_registry.rule_view_fragment.api

import android.app.Activity

interface RuleViewFragmentLauncher {

    companion object {
        const val RULE_ID = "rule_id"
    }
    fun launch(activity: Activity, ruleId: Long)
}