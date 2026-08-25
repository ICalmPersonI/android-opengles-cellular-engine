package com.calmperson.cellular_field_fragment.dialog.edit_create_simulation.selector_item

import com.calmperson.resources.no_filter_array_adapter.NoFilterArrayAdapterItem
import com.calmperson.resources.Text

data class HeightSelectorItem(
    val value: Int,
    override val text: Text
) : NoFilterArrayAdapterItem {
}