package com.calmperson.simulation.impl.state

import com.calmperson.simulation.api.state.SpatialGridState

data class SpatialGridStateImpl(
    override val field: ByteArray
) : SpatialGridState {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SpatialGridStateImpl

        if (!field.contentEquals(other.field)) return false

        return true
    }

    override fun hashCode(): Int {
        return field.contentHashCode()
    }


}