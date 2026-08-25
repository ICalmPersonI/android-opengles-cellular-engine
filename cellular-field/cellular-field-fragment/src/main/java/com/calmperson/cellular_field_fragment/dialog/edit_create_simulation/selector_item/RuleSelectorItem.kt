package com.calmperson.cellular_field_fragment.dialog.edit_create_simulation.selector_item

import com.calmperson.resources.no_filter_array_adapter.NoFilterArrayAdapterItem
import com.calmperson.resources.Text
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class RuleSelectorItem @OptIn(ExperimentalUuidApi::class) constructor(
    val id: Uuid,
    override val text: Text
) : NoFilterArrayAdapterItem