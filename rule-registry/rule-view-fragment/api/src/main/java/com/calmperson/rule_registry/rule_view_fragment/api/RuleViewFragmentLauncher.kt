package com.calmperson.rule_registry.rule_view_fragment.api

import android.app.Activity
import java.util.UUID

interface RuleViewFragmentLauncher {

    companion object {
        const val RULE_ID = "rule_id"
    }
    fun launch(activity: Activity, ruleId: UUID)
}