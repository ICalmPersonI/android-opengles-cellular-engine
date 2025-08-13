package com.calmperson.cellularengine.domain.engine.grid;

import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.engine.core.CandidateSelector;
import com.calmperson.cellularengine.domain.engine.grid.rule.GridRule;

public class GridRuleExecutor {

    public final void executeIntraChunks(
            GridRule rule, SpatialGrid grid, CandidateSelector selector,
            int startX, int endX, int stepX,
            int startY, int endY
    ) {
        for (int chunkX = startX; chunkX <= endX; chunkX += stepX) {
            for (int chunkY = startY; chunkY <= endY; chunkY++) {
                ((GridCandidateSelector) selector).select(grid, chunkX, chunkY);
                rule.step(grid, selector.getBuffer(), selector.getBufferSize());
                selector.clear();
            }
        }
    }

    public final void executeChunkBoundary(
            GridRule rule, SpatialGrid grid, CandidateSelector selector,
            int startX, int endX,
            int startY, int endY
    ) {
        for (int chunkX = startX; chunkX <= endX; chunkX++) {
            for (int chunkY = startY; chunkY <= endY; chunkY++) {
                ((GridCandidateSelector) selector).select(grid, chunkX, chunkY);
            }
        }
        rule.step(grid, selector.getBuffer(), selector.getBufferSize());
        selector.clear();
    }
}
