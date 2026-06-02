package com.calmperson.rule_registry.rule_view.tree.parser

import androidx.annotation.StringRes

internal interface StringProvider {
    fun getString(@StringRes resId: Int): String
    fun getString(@StringRes resId: Int, vararg formatArgs: Any): String
}