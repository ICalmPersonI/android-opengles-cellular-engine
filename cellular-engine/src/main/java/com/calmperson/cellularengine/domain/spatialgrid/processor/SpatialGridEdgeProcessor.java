package com.calmperson.cellularengine.domain.spatialgrid.processor;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

public class SpatialGridEdgeProcessor extends SpatialGridProcessor {

    public SpatialGridEdgeProcessor(CellStateTransitionTable transitionTable) {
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

        //top edge
        for (int chunkX = 0; chunkX < width; chunkX++) {
            int chunkY = 0;
            int chunkIndex = chunkX;

            fillOffsets(chunkX, chunkY, width);
            fillHaloChunk(chunkX, chunkY, width, height);

            candidatesBufferIndex = 0;
            collectCandidates(read);
            processCandidates(read, back, isDirty, chunkIndex);
        }


        //left edge
        for (int chunkY = 1; chunkY < height - 1; chunkY++) {
            int chunkX = 0;
            int chunkIndex = chunkY * width + chunkX;
            fillOffsets(chunkX, chunkY, width);
            fillHaloChunk(chunkX, chunkY, width, height);

            candidatesBufferIndex = 0;
            collectCandidates(read);
            processCandidates(read, back, isDirty, chunkIndex);
        }

        //right edge
        for (int chunkY = 1; chunkY < height - 1; chunkY++) {
            int chunkX = width - 1;
            int chunkIndex = chunkY * width + chunkX;
            fillOffsets(chunkX, chunkY, width);
            fillHaloChunk(chunkX, chunkY, width, height);

            candidatesBufferIndex = 0;
            collectCandidates(read);
            processCandidates(read, back, isDirty, chunkIndex);
        }

        //bottom edge
        for (int chunkX = 0; chunkX < width; chunkX++) {
            int chunkY = height - 1;
            int chunkIndex = chunkY * width + chunkX;

            fillOffsets(chunkX, chunkY, width);
            fillHaloChunk(chunkX, chunkY, width, height);

            candidatesBufferIndex = 0;
            collectCandidates(read);
            processCandidates(read, back, isDirty, chunkIndex);
        }

    }

    private void fillHaloChunk(int chunkX, int chunkY, int width, int height) {

        //top-left
        if (chunkY > 0 && chunkX > 0) {
            fillRegion(CHUNK_SIZE - 2, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 0, 0, NEIGHBOR_OFFSETS[0][0]);
        }
        //top
        if (chunkY > 0) {
            fillRegion(CHUNK_SIZE - 2, CHUNK_SIZE, 0, CHUNK_SIZE, 0, 2, NEIGHBOR_OFFSETS[0][1]);
        }
        //top-right
        if (chunkY > 0 && chunkX < width - 1) {
            fillRegion(CHUNK_SIZE - 2, CHUNK_SIZE, 0, 2, 0, HALO_CHUNK_SIZE - 2, NEIGHBOR_OFFSETS[0][2]);
        }

        //left
        if (chunkX > 0) {
            fillRegion(0, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 2, 0, NEIGHBOR_OFFSETS[1][0]);
        }
        //center
        fillRegion(0, CHUNK_SIZE, 0, CHUNK_SIZE, 2, 2, NEIGHBOR_OFFSETS[1][1]);
        //right
        if (chunkX < width - 1) {
            fillRegion(0, CHUNK_SIZE, 0, 2, 2, HALO_CHUNK_SIZE - 2, NEIGHBOR_OFFSETS[1][2]);
        }

        //bottom-left
        if (chunkY < height - 1 && chunkX > 0) {
            fillRegion(0, 2, CHUNK_SIZE - 2, CHUNK_SIZE, HALO_CHUNK_SIZE - 2, 0, NEIGHBOR_OFFSETS[2][0]);
        }
        //bottom
        if (chunkY < height - 1) {
            fillRegion(0, 2, 0, CHUNK_SIZE, HALO_CHUNK_SIZE - 2, 2, NEIGHBOR_OFFSETS[2][1]);
        }
        //bottom-right
        if (chunkY < height - 1 && chunkX < width - 1) {
            fillRegion(0, 2, 0, 2, HALO_CHUNK_SIZE - 2, HALO_CHUNK_SIZE - 2, NEIGHBOR_OFFSETS[2][2]);
        }
    }

}
