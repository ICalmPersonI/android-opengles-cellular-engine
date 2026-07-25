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
    val cellStateColorTableArray: ByteArray,
    val ruleUUID: String
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SimulationEntity

        if (id != other.id) return false
        if (width != other.width) return false
        if (height != other.height) return false
        if (initPositionX != other.initPositionX) return false
        if (initPositionY != other.initPositionY) return false
        if (name != other.name) return false
        if (initFieldContent != other.initFieldContent) return false
        if (!cellStateColorTableArray.contentEquals(other.cellStateColorTableArray)) return false
        if (ruleUUID != other.ruleUUID) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + width
        result = 31 * result + height
        result = 31 * result + initPositionX
        result = 31 * result + initPositionY
        result = 31 * result + name.hashCode()
        result = 31 * result + initFieldContent.hashCode()
        result = 31 * result + cellStateColorTableArray.contentHashCode()
        result = 31 * result + ruleUUID.hashCode()
        return result
    }

}