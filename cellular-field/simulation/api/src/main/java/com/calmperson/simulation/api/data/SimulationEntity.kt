package com.calmperson.simulation.api.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SimulationEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val width: Int,
    val height: Int,
    val initFieldContent: String,
    val initPositionX: Int,
    val initPositionY: Int,
    val ruleUUID: String
)