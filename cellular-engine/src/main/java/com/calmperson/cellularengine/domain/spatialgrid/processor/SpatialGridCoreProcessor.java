package com.calmperson.cellularengine.domain.spatialgrid.processor;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

public class SpatialGridCoreProcessor extends SpatialGridProcessor {

    public SpatialGridCoreProcessor(CellStateTransitionTable transitionTable) {
        super(transitionTable);
    }

    public final void process(SpatialGridTripleBuffer tripleBuffer) {
        SpatialGrid readBuffer = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid backBuffer = tripleBuffer.getBack();

        int width = readBuffer.getWidthInChunks();
        int height = readBuffer.getHeightInChunks();

        byte[] read = readBuffer.getChunks();
        byte[] back = backBuffer.getChunks();
        boolean[] isDirty = backBuffer.getIsDirty();

        for (int chunkY = 1; chunkY < height - 1; chunkY++) {
            int row = chunkY * width;
            for (int chunkX = 1; chunkX < width - 1; chunkX++) {
                int chunkIndex = row + chunkX;
                //if (readBuffer.isChunkStable(chunkIndex)) continue;

                fillOffsets(chunkX, chunkY, width);
                fillHaloChunk();

                candidatesBufferIndex = 0;
                collectCandidates(read);
                processCandidates(read, back, isDirty, chunkIndex);
            }
        }

    }

    private void fillHaloChunk() {
        fillRegion(CHUNK_SIZE - 2, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 0, 0, NEIGHBOR_OFFSETS[0][0]);  // topLeft
        fillRegion(CHUNK_SIZE - 2, CHUNK_SIZE, 0, CHUNK_SIZE, 0, 2, NEIGHBOR_OFFSETS[0][1]);               // top
        fillRegion(CHUNK_SIZE - 2, CHUNK_SIZE, 0, 2, 0, HALO_CHUNK_SIZE - 2, NEIGHBOR_OFFSETS[0][2]); // topRight

        fillRegion(0, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 2, 0, NEIGHBOR_OFFSETS[1][0]);                // left
        fillRegion(0, CHUNK_SIZE, 0, CHUNK_SIZE, 2, 2, NEIGHBOR_OFFSETS[1][1]);                             // center
        fillRegion(0, CHUNK_SIZE, 0, 2, 2, HALO_CHUNK_SIZE - 2, NEIGHBOR_OFFSETS[1][2]);               // right

        fillRegion(0, 2, CHUNK_SIZE - 2, CHUNK_SIZE, HALO_CHUNK_SIZE - 2, 0, NEIGHBOR_OFFSETS[2][0]);  // bottomLeft
        fillRegion(0, 2, 0, CHUNK_SIZE, HALO_CHUNK_SIZE - 2, 2, NEIGHBOR_OFFSETS[2][1]);               // bottom
        fillRegion(0, 2, 0, 2, HALO_CHUNK_SIZE - 2, HALO_CHUNK_SIZE - 2, NEIGHBOR_OFFSETS[2][2]); // bottomRight
    }

}
