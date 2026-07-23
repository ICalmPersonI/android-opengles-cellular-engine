package com.calmperson.rule_registry.rule_view_fragment.api

import android.app.Activity
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface RuleViewFragmentLauncher {

    object Args {
        const val RULE_ID = "rule_id"
    }
    @OptIn(ExperimentalUuidApi::class)
    fun launch(activity: Activity, ruleId: Uuid)
}