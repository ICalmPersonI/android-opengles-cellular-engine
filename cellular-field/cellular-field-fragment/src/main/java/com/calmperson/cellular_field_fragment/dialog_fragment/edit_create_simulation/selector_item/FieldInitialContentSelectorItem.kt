package com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.selector_item

import com.calmperson.cellular_field_fragment.no_filter_array_adapter.NoFilterArrayAdapterItem
import com.calmperson.resources.R
import com.calmperson.resources.Text
import com.calmperson.spatial_grid.api.SpatialGridContent

class FieldInitialContentSelectorItem : NoFilterArrayAdapterItem {
    val entry: SpatialGridContent

    override val text: Text

    constructor(entry: SpatialGridContent) {
        this.entry = entry
        this.text = Text.StringResource(
            resId = when (entry) {
                SpatialGridContent.RADIAL_WAVE -> R.string.radial_waves
                SpatialGridContent.RANDOM -> R.string.random
            }
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as FieldInitialContentSelectorItem

        if (entry != other.entry) return false
        if (text != other.text) return false

        return true
    }

    override fun hashCode(): Int {
        var result = entry.hashCode()
        result = 31 * result + text.hashCode()
        return result
    }

}