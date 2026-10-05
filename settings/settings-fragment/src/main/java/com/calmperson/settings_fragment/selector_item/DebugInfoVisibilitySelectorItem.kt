package com.calmperson.settings_fragment.selector_item

import com.calmperson.resources.R
import com.calmperson.resources.Text

sealed class DebugInfoVisibilitySelectorItem(text: Text, isChecked: Boolean) : SettingsItemOptionItem(text, isChecked){
    class Enabled(isChecked: Boolean) : DebugInfoVisibilitySelectorItem(Text.StringResource(R.string.enabled), isChecked)
    class Disabled(isChecked: Boolean) : DebugInfoVisibilitySelectorItem(Text.StringResource(R.string.disabled), isChecked)
}