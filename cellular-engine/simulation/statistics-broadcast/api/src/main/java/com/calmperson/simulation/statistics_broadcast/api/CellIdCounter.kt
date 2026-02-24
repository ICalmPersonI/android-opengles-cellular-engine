package com.calmperson.simulation.statistics_broadcast.api

import com.calmperson.uint8_buffer.api.Uint8Buffer

interface CellIdCounter {
    fun count(readBufferData: Uint8Buffer): IntArray
}