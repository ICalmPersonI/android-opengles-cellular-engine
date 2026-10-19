package com.calmperson.settings_fragment.selector_item

import com.calmperson.resources.Text

class SpatialGridSizeSelectorItem(
    isChecked: Boolean,
    val size: Int
) : SettingsItemOptionItem(
    Text.String("${size}x${size}"),
    isChecked
)
