package com.calmperson.cellularengine.field.chunk.dynamic;

import com.calmperson.cellularengine.field.chunk.Chunk;

public interface DynamicChunk extends Chunk {
    void update(long[] state, float cellSize);
}
