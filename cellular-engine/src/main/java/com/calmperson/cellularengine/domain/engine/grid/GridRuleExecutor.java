package com.calmperson.cellularengine.domain.engine.grid;

import com.calmperson.cellularengine.domain.engine.CandidateSelector;
import com.calmperson.cellularengine.domain.engine.grid.rule.GridRule;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;

public class GridRuleExecutor {

    public final void execute(
            GridRule rule, SpatialGrid grid, CandidateSelector selector
    ) {
        for (int chunkX = 0; chunkX < grid.getWidth(); chunkX++) {
            for (int chunkY = 0; chunkY < grid.getHeight(); chunkY++) {
                ((GridCandidateSelector) selector).select(grid, chunkX, chunkY);
                rule.step(grid, selector.getBuffer(), selector.getBufferSize());
                selector.clear();
            }
        }
    }

}
