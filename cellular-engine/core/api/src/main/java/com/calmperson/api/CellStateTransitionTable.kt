package com.calmperson.api

import java.nio.ByteBuffer

public interface CellStateTransitionTable {
    public fun getTable(): ByteBuffer
    public fun getCellStateRegistry(): CellStateRegistry
}