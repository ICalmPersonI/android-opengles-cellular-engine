package com.calmperson.cellularengine.rule.candidateselector;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public class ChunkBoundarySelector1D implements CandidateSelector {

    @Override
    public final void select(SpatialGrid grid, int chunkX, int chunkY) {

    }

    @Override
    public final long[] getBuffer() {
        return new long[0];
    }

    @Override
    public final int getBufferSize() {
        return 0;
    }

    @Override
    public final void clear() {

    }
}
