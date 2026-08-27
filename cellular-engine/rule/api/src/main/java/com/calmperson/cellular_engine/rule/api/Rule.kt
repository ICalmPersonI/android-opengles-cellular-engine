package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface Rule {
    @OptIn(ExperimentalUuidApi::class)
    val id: Uuid
    val name: String
    val isValid: Boolean
    val nodeCount: Int
    val constants: Map<String, UByte>
    val view: RuleNodeView?
    val fragmentShader: String
    val cellStateColorTable: CellStateColorTable

    fun copy(name: String?): Rule
}