package com.calmperson.cellularengine.domain.engine.line;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;

import com.calmperson.cellularengine.domain.engine.line.rule.LineRule;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;

public class LineRuleExecutor {

    private int worldY = 0;
    private int worldX = 0;
    private Direction direction = Direction.TOP;

    public void execute(LineRule rule, SpatialGrid gird, LineCandidateSelector selector, int start, int end) {
        if (direction == Direction.TOP || direction == Direction.BOTTOM) {
            executeHorizontally(rule, gird, selector, start, end);
        } else {
            executeVertically(rule, gird, selector, start, end);
        }
    }

    private void executeHorizontally(LineRule rule, SpatialGrid gird, LineCandidateSelector selector, int start, int end) {
        for (int chunkX = 0; chunkX < gird.getWidth(); chunkX++) {
            selector.selectHorizontally(gird, chunkX, worldY >> CHUNK_SIZE_LOG_2, worldY);
        }
        rule.step(gird, selector.getBuffer(), selector.getBufferSize(), direction);
        selector.clear();
        if (direction == Direction.TOP) {
            worldY++;
        } else {
            worldY--;
        }
    }

    private void executeVertically(LineRule rule, SpatialGrid gird, LineCandidateSelector selector, int start, int end) {
        for (int chunkY = 0; chunkY < gird.getHeight(); chunkY++) {
            selector.selectVertically(gird, worldX >> CHUNK_SIZE_LOG_2, chunkY, worldX);
        }
        rule.step(gird, selector.getBuffer(), selector.getBufferSize(), direction);
        selector.clear();
        if (direction == Direction.RIGHT) {
            worldX++;
        } else {
            worldX--;
        }
    }

    public void setStartPoint(int worldX, int worldY) {
        this.worldX = worldX;
        this.worldY = worldY;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

}
