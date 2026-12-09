package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.color_scheme.ColorScheme
import com.calmperson.spatial_grid.api.shader.fill.FillShader
import com.calmperson.spatial_grid.api.shader.transition.TransitionShader
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
sealed interface Rule {

    val id: Uuid
    val name: String
    val source: String
    val isDeletable: Boolean

    val timestamp: Long

    interface Draft : Rule
    interface Commited : Rule {

        class StateStruct(val fields: List<Field>) {
            data class Field(
                val name: String,
                val valueRange: IntRange,
                val mask: Int,
                val offset: Int
            )
        }

        val stateStruct: StateStruct
        val colorScheme: ColorScheme
        val initialStateShader: FillShader
        val transitionShader: TransitionShader
    }

}