package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.color_scheme.ColorScheme
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
sealed interface Rule {

    data class InitialStateShader(val shader: String)
    data class TransitionShader(val shader: String)

    val id: Uuid
    val name: String
    val source: String
    val isDeletable: Boolean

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
        val initialStateShader: InitialStateShader
        val transitionShader: TransitionShader
    }

    fun copy(id: Uuid = this.id, name: String = this.name): Rule

}