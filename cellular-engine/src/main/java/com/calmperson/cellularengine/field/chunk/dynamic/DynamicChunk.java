package com.calmperson.cellularengine.field.chunk.dynamic;

import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;
import com.calmperson.cellularengine.field.chunk.Chunk;

public interface DynamicChunk extends Chunk {
    void update(boolean[] state, CellDataHolder cellDataHolder, float cellSize);
}
