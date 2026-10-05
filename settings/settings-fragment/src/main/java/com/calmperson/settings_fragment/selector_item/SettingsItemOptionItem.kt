package com.calmperson.settings_fragment.selector_item

import com.calmperson.resources.Text

sealed class SettingsItemOptionItem(
    val name: Text,
    val isChecked: Boolean
)