package com.calmperson.cellularengine.engine.grid;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.engine.core.CandidateSelector;
import com.calmperson.cellularengine.engine.grid.rule.GridRule;

public class GridRuleExecutor {

    public final void executeIntraChunks(GridRule rule, SpatialGrid grid, CandidateSelector selector, int start, int end, int step) {
        for (int chunkX = start; chunkX <= end; chunkX += step) {
            for (int chunkY = start; chunkY <= end; chunkY++) {
                ((GridCandidateSelector) selector).select(grid, chunkX, chunkY);
                rule.step(grid, selector.getBuffer(), selector.getBufferSize());
                selector.clear();
            }
        }
    }

    public final void executeChunkBoundary(GridRule rule, SpatialGrid grid, CandidateSelector selector, int start, int end) {
        for (int chunkX = start; chunkX <= end; chunkX++) {
            for (int chunkY = start; chunkY <= end; chunkY++) {
                ((GridCandidateSelector) selector).select(grid, chunkX, chunkY);
            }
        }
        rule.step(grid, selector.getBuffer(), selector.getBufferSize());
        selector.clear();
    }
}
