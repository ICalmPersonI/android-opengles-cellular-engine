package com.calmperson.spatial_grid_processor;

import java.nio.ByteBuffer;

public interface SpatialGridProcessor {
    void process(
            ByteBuffer read, ByteBuffer readIsStable, ByteBuffer back, ByteBuffer backIsDirty, ByteBuffer cellStateCount,
            long ruleHandle,
            int widthInChunk, int heightInChunks
    );
}