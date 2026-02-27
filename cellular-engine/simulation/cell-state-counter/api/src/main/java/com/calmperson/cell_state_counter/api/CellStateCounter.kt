package com.calmperson.cell_state_counter.api

import com.calmperson.uint8_buffer.api.Uint8Buffer

interface CellStateCounter {
    fun Uint8Buffer.count(): IntArray?
}