package com.calmperson.cellularengine.engine.line;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.engine.line.rule.LineRule;

public class LineRuleExecutor {

    public void execute(LineRule rule, SpatialGrid gird, LineCandidateSelector selector, int start, int end, int worldY) {
        for (int chunkX = start; chunkX <= end; chunkX++) {
            selector.select(gird, chunkX, worldY >> CHUNK_SIZE_LOG_2, worldY);
        }
        rule.step(gird, selector.getBuffer(), selector.getBufferSize());
        selector.clear();
    }
}
