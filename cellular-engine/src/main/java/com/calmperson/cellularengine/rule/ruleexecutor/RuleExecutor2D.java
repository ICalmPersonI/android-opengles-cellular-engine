package com.calmperson.cellularengine.rule.ruleexecutor;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.candidateselector.CandidateSelector;
import com.calmperson.cellularengine.rule.model.Rule;

public class RuleExecutor2D implements RuleExecutor {

    @Override
    public final void executeIntraChunks(Rule rule, SpatialGrid grid, CandidateSelector selector, int start, int end, int step) {
        for (int chunkX = start; chunkX <= end; chunkX += step) {
            for (int chunkY = start; chunkY <= end; chunkY++) {
                selector.select(grid, chunkX, chunkY);
                rule.step(grid, selector.getBuffer(), selector.getBufferSize());
                selector.clear();
            }
        }
    }

    @Override
    public final void executeChunkBoundary(Rule rule, SpatialGrid grid, CandidateSelector selector, int start, int end) {
        for (int chunkX = start; chunkX <= end; chunkX++) {
            for (int chunkY = start; chunkY <= end; chunkY++) {
                selector.select(grid, chunkX, chunkY);
            }
        }
        rule.step(grid, selector.getBuffer(), selector.getBufferSize());
        selector.clear();
    }
}
