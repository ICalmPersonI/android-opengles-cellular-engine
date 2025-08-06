package com.calmperson.cellularengine.rule.gameoflife;

import com.calmperson.cellularengine.contoller.UpdateBuffer;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.Collector;
import com.calmperson.cellularengine.rule.RuleController;

public class GameOfLifeController implements RuleController {

    private final ChunkBorderCollector chunkBorderCollector;
    private final GameOfLife rule;

    public GameOfLifeController(UpdateBuffer updateBuffer) {
        this.chunkBorderCollector = new ChunkBorderCollector();
        this.rule  = new GameOfLife(updateBuffer);
    }

    @Override
    public void applyToChunks(SpatialGrid source, Collector collector, int start, int end, int step) {
        for (int chunkX = start; chunkX <= end; chunkX += step) {
            for (int chunkY = start; chunkY <= end; chunkY++) {
                collector.collect(source, chunkX, chunkY);
                rule.step(source, collector.getBuffer(), collector.getBufferSize());
                collector.clear();
            }
        }
    }

    @Override
    public void applyToChunksBorders(SpatialGrid source, int start, int end) {
        chunkBorderCollector.collect(source, start, end);
        rule.step(source, chunkBorderCollector.getBuffer(), chunkBorderCollector.getBufferSize());
        chunkBorderCollector.clear();
    }

}
