package com.calmperson.cellularautomaton

import android.app.Activity
import android.os.Bundle
import androidx.navigation.findNavController
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class RuleViewFragmentLauncherImpl : RuleViewFragmentLauncher {

    @OptIn(ExperimentalUuidApi::class)
    override fun launch(activity: Activity, ruleId: Uuid) {
        val args = Bundle().apply {
            putString(RuleViewFragmentLauncher.Args.RULE_ID, ruleId.toString())
        }
        activity.findNavController(R.id.nav_host_fragment).navigate(R.id.action_RuleListFragment_to_RuleViewFragment, args)
    }

}