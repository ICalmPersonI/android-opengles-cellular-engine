package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DraftRule constructor(
    override val id: Uuid,
    override val name: String,
    override val source: String,
    override val isDeletable: Boolean
) : Rule.Draft {
    override fun copy(id: Uuid, name: String): Rule = DraftRule(
        id = id,
        name = name,
        source = source,
        isDeletable
    )
}