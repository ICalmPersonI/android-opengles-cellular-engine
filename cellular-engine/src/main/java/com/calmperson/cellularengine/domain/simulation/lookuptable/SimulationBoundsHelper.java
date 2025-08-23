package com.calmperson.cellularengine.domain.simulation.lookuptable;

import com.calmperson.cellularengine.domain.simulation.model.SimulationBounds;

public class SimulationBoundsHelper {

    public static int getStartBound(int centerChunkX, int widthInChunks) {
        return centerChunkX - (widthInChunks / 2);
    }

    public static int getTopBound(int bottomBound, int heighInChunks) {
        return bottomBound + heighInChunks - 1;
    }

    public static int getEndBound(int startBound, int widthInChunks) {
        return startBound + widthInChunks - 1;
    }

    public static int getBottomBound(int centerChunkY, int heighInChunks) {
        return centerChunkY - (heighInChunks / 2);
    }

    public static boolean isOverlapping(SimulationBounds bounds, int s2, int t2, int e2, int b2) {
        return isOverlapping(
                bounds.getStartChunk(), bounds.getTopChunk(), bounds.getEndChunk(), bounds.getBottomChunk(),
                s2, t2, e2, b2
        );
    }

    public static boolean isOverlapping(int s1, int t1, int e1, int b1, int s2, int t2, int e2, int b2) {
        return s1 <= e2 && e1 >= s2 && t1 >= b2 && b1 <= t2;
    }

    public static boolean isInBounds(
            SimulationBounds bounds,
            int s2, int t2, int e2, int b2
    ) {
        return isInBounds(
                bounds.getStartChunk(), bounds.getTopChunk(), bounds.getEndChunk(), bounds.getBottomChunk(),
                s2, t2, e2, b2
        );
    }

    public static boolean isInBounds(
            int s1, int t1, int e1, int b1,
            int s2, int t2, int e2, int b2
    ) {
        return s1 <= s2 && e1 >= e2 && b1 <= b2 && t1 >= t2;
    }

}
