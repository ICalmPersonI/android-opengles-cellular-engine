package com.calmperson.simulation.native_ops

import com.calmperson.simulation.api.native_ops.CellStateCounter

class CellStateCounterImpl : CellStateCounter {

    companion object {
        init {
            System.loadLibrary("simulation_native_ops")
        }
    }

    external override fun count(textureDataPtr: Long, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray

}