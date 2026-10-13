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
    override val isDeletable: Boolean,
    override val stateStruct: Rule.Commited.StateStruct,
    override val colorScheme: ColorScheme,
    override val initialStateShader: Rule.InitialStateShader,
    override val transitionShader: Rule.TransitionShader,
) : Rule.Commited {

    override fun copy(id: Uuid, name: String): Rule = CommitedRule(
        id = id,
        name = name,
        source = source,
        isDeletable = isDeletable,
        stateStruct = stateStruct,
        colorScheme = colorScheme,
        initialStateShader = initialStateShader,
        transitionShader = transitionShader
    )

}