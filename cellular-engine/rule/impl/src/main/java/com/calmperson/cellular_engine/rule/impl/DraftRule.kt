package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DraftRule(
    override val id: Uuid,
    override val name: String,
    override val source: String,
    override val isDeletable: Boolean,
    override val timestamp: Long
) : Rule.Draft