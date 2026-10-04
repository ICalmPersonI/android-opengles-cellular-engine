package com.calmperson.settings_fragment

import com.calmperson.resources.Text
import com.calmperson.resources.no_filter_array_adapter.NoFilterArrayAdapterItem

data class SpatialGridSizeSelectorItem(
    val value: Int,
    override val text: Text
) : NoFilterArrayAdapterItem