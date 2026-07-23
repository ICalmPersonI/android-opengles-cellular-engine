package com.calmperson.simulation.impl.state

import com.calmperson.simulation.api.state.SpatialGridState

data class SpatialGridStateImpl(
    override val id: Long,
    override val field: ByteArray,
    override val cellStateColorTable: IntArray
) : SpatialGridState {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SpatialGridStateImpl

        if (id != other.id) return false
        if (!field.contentEquals(other.field)) return false
        if (!cellStateColorTable.contentEquals(other.cellStateColorTable)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + field.contentHashCode()
        result = 31 * result + cellStateColorTable.contentHashCode()
        return result
    }


}