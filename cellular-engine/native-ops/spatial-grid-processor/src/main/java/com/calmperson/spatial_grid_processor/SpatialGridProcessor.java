package com.calmperson.spatial_grid_processor;

import com.calmperson.rule.api.Rule;

import java.nio.ByteBuffer;

public interface SpatialGridProcessor {
    void process(
            ByteBuffer read, ByteBuffer readIsStable, ByteBuffer back, ByteBuffer backIsDirty, ByteBuffer cellStateCount,
            int widthInChunk, int heightInChunks,
            Rule rule
    );

    void destroy();
}