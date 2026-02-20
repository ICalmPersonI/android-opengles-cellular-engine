package com.calmperson.simulation.native_ops.api

import com.calmperson.uint8_buffer.api.Uint8Buffer

interface CellStateCounter {
    fun count(readBufferData: Uint8Buffer, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray
}