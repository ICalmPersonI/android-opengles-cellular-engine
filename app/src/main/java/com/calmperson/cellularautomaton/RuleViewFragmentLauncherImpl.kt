package com.calmperson.cellularautomaton

import android.app.Activity
import android.os.Bundle
import androidx.navigation.findNavController
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher.Companion.RULE_ID

class RuleViewFragmentLauncherImpl : RuleViewFragmentLauncher {


    override fun launch(activity: Activity, ruleId: Long) {
        val args = Bundle().apply {
            putLong(RULE_ID, ruleId)
        }
        activity.findNavController(R.id.nav_host_fragment).navigate(R.id.action_RuleListFragment_to_RuleViewFragment, args)
    }

}