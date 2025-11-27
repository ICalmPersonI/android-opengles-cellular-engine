package com.calmperson.spatial_grid_processor;

import java.nio.ByteBuffer;

public interface SpatialGridProcessor {
    void process(
            ByteBuffer read, ByteBuffer readIsStable, ByteBuffer back, ByteBuffer backIsDirty, ByteBuffer cellStateCount,
            ByteBuffer transitionTable,
            int widthInChunk, int heightInChunks
    );
}