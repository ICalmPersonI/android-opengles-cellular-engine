package com.calmperson.api.cellstate

import com.calmperson.rule.Rule
import java.nio.ByteBuffer

public interface CellStateTransitionTable {
    public fun fill(rule: Rule)
    public fun getTable(): ByteBuffer
}