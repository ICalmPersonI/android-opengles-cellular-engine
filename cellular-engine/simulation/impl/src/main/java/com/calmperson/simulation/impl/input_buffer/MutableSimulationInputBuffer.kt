package com.calmperson.simulation.impl.input_buffer

import com.calmperson.simulation.api.simulation.input_buffer.SimulationInputBuffer

interface MutableSimulationInputBuffer : SimulationInputBuffer {
    fun put(x: Int, y: Int, value: Byte)
    fun clear()
}