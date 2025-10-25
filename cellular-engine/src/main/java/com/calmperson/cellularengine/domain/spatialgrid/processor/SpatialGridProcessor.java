package com.calmperson.cellularengine.domain.spatialgrid.processor;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;

public abstract class SpatialGridProcessor {

    protected final CellStateTransitionTable transitionTable;

    protected SpatialGridProcessor(CellStateTransitionTable transitionTable) {
        this.transitionTable = transitionTable;
    }

    protected static final int[][] NEIGHBOR_OFFSETS = new int[3][3];
    protected static final int HALO_CHUNK_SIZE = (CHUNK_SIZE + 4);

    private static final int FLAT_CHUNK_SIZE = CHUNK_SIZE * CHUNK_SIZE;

    private static final int NW = -HALO_CHUNK_SIZE - 1;
    private static final int N  = -HALO_CHUNK_SIZE;
    private static final int NE = -HALO_CHUNK_SIZE + 1;
    private static final int W  = -1;

    private static final int E  = 1;
    private static final int SW = HALO_CHUNK_SIZE - 1;
    private static final int S  = HALO_CHUNK_SIZE;
    private static final int SE = HALO_CHUNK_SIZE + 1;

    private final boolean[] processed = new boolean[HALO_CHUNK_SIZE * HALO_CHUNK_SIZE];
    private final int[] haloChunk = new int[HALO_CHUNK_SIZE * HALO_CHUNK_SIZE];
    private final int[] candidatesBuffer = new int[HALO_CHUNK_SIZE * HALO_CHUNK_SIZE];

    protected int candidatesBufferIndex = 0;

    protected final void fillOffsets(int chunkX, int chunkY, int width) {
        for (int i = -1; i < 2; i++) {
            int row = (chunkY + i) * width;
            for (int j = -1; j < 2; j++) {
                int chunkIndex = row + (chunkX + j);
                NEIGHBOR_OFFSETS[i + 1][j + 1] = chunkIndex * FLAT_CHUNK_SIZE;
            }
        }
    }

    protected final void fillRegion(
            int yStart, int yEnd, int xStart, int xEnd,
            int dyStart, int dxStart, int offset
    ) {
        for (int y = yStart, dy = dyStart; y < yEnd; y++, dy++) {
            for (int x = xStart, dx = dxStart; x < xEnd; x++, dx++) {
                int i = y * CHUNK_SIZE + x + offset;
                int di = dy * HALO_CHUNK_SIZE + dx;
                haloChunk[di] = i;
            }
        }
    }

    protected final void collectCandidates(byte[] read) {
        for (int y = 2; y < HALO_CHUNK_SIZE - 2; y++) {
            int row = y * HALO_CHUNK_SIZE;
            for (int x = 2; x < HALO_CHUNK_SIZE - 2; x++) {
                int i = row + x;
                int cellIndex = haloChunk[i];
                if ((read[cellIndex] & 1) == 0) continue;
                addCandidatesToBuffer(i);
            }
        }

    }


    protected final void addCandidatesToBuffer(int i) {
        if (!processed[i + NW]) { processed[i + NW] = true; candidatesBuffer[candidatesBufferIndex++] = i + NW; }
        if (!processed[i + N ]) { processed[i + N ] = true; candidatesBuffer[candidatesBufferIndex++] = i + N ; }
        if (!processed[i + NE]) { processed[i + NE] = true; candidatesBuffer[candidatesBufferIndex++] = i + NE; }
        if (!processed[i + W ]) { processed[i + W ] = true; candidatesBuffer[candidatesBufferIndex++] = i + W ; }
        if (!processed[i     ]) { processed[i     ] = true; candidatesBuffer[candidatesBufferIndex++] = i ; }
        if (!processed[i + E ]) { processed[i + E ] = true; candidatesBuffer[candidatesBufferIndex++] = i + E ; }
        if (!processed[i + SW]) { processed[i + SW] = true; candidatesBuffer[candidatesBufferIndex++] = i + SW; }
        if (!processed[i + S ]) { processed[i + S ] = true; candidatesBuffer[candidatesBufferIndex++] = i + S ; }
        if (!processed[i + SE]) { processed[i + SE] = true; candidatesBuffer[candidatesBufferIndex++] = i + SE; }
    }

    protected final void processCandidates(byte[] read, byte[] back, boolean[] isDirty, int chunkIndex) {
        int bufferSize = candidatesBufferIndex;
        for (int i = 0; i < bufferSize; i++) {
            int haloChunkCellIndex = candidatesBuffer[i];

            byte nextState = transitionTable.nextState(
                    read[haloChunk[haloChunkCellIndex + NW]], read[haloChunk[haloChunkCellIndex + N]], read[haloChunk[haloChunkCellIndex + NE]],
                    read[haloChunk[haloChunkCellIndex + W ]], read[haloChunk[haloChunkCellIndex    ]], read[haloChunk[haloChunkCellIndex + E ]],
                    read[haloChunk[haloChunkCellIndex + SW]], read[haloChunk[haloChunkCellIndex + S]], read[haloChunk[haloChunkCellIndex + SE]]
            );

            int cellIndex = haloChunk[haloChunkCellIndex];
            isDirty[chunkIndex] = true;
            back[cellIndex] = nextState;

            processed[haloChunkCellIndex] = false;
        }

    }

}
