package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorScheme
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class CommitedRule (
    override val id: Uuid,
    override val name: String,
    override val source: String,
    override val colorScheme: ColorScheme,
    override val shader: String,
) : Rule.Commited {

    override fun copy(id: Uuid, name: String): Rule = CommitedRule(
        id = id,
        name = name,
        source = source,
        colorScheme = colorScheme,
        shader = shader
    )
}