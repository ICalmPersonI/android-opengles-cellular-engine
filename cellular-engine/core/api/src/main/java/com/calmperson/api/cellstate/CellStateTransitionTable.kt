package com.calmperson.api.cellstate

import java.nio.ByteBuffer

public interface CellStateTransitionTable {
    public fun getTable(): ByteBuffer
    public fun getCellStateRegistry(): CellStateRegistry
}