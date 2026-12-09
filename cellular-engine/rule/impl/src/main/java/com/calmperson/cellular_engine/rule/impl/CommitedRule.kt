package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorScheme
import com.calmperson.spatial_grid.api.shader.fill.FillShader
import com.calmperson.spatial_grid.api.shader.transition.TransitionShader
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class CommitedRule (
    override val id: Uuid,
    override val name: String,
    override val source: String,
    override val isDeletable: Boolean,
    override val timestamp: Long,
    override val stateStruct: Rule.Commited.StateStruct,
    override val colorScheme: ColorScheme,
    override val initialStateShader: FillShader,
    override val transitionShader: TransitionShader,
) : Rule.Commited