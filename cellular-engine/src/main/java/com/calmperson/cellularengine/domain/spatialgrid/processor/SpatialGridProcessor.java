package com.calmperson.cellularengine.domain.spatialgrid.processor;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE_LOG_2;

import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;


public abstract class SpatialGridProcessor {

    protected final CellStateTransitionTable transitionTable;

    protected SpatialGridProcessor(CellStateTransitionTable transitionTable) {
        this.transitionTable = transitionTable;
    }

    protected static final int EXTENDED_CHUNK_SIZE = (CHUNK_SIZE + 4);

    protected static final int[] EXTENDED_CHUNK_TOP_LEFT_REGION =  { CHUNK_SIZE - 2, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 0, 0 };
    protected static final int[] EXTENDED_CHUNK_TOP_REGION =       { CHUNK_SIZE - 2, CHUNK_SIZE, 0, CHUNK_SIZE, 0, 2              };
    protected static final int[] EXTENDED_CHUNK_TOP_RIGHT_REGION = { CHUNK_SIZE - 2, CHUNK_SIZE, 0, 2, 0, EXTENDED_CHUNK_SIZE - 2 };

    protected static final int[] EXTENDED_CHUNK_LEFT_REGION =   { 0, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 2, 0 };
    protected static final int[] EXTENDED_CHUNK_CENTER_REGION = { 0, CHUNK_SIZE, 0, CHUNK_SIZE, 2, 2              };
    protected static final int[] EXTENDED_CHUNK_RIGHT_REGION =  { 0, CHUNK_SIZE, 0, 2, 2, EXTENDED_CHUNK_SIZE - 2 };

    protected static final int[] EXTENDED_CHUNK_BOTTOM_LEFT_REGION =  { 0, 2, CHUNK_SIZE - 2, CHUNK_SIZE, EXTENDED_CHUNK_SIZE - 2, 0 };
    protected static final int[] EXTENDED_CHUNK_BOTTOM_REGION =       { 0, 2, 0, CHUNK_SIZE, EXTENDED_CHUNK_SIZE - 2, 2              };
    protected static final int[] EXTENDED_CHUNK_BOTTOM_RIGHT_REGION = { 0, 2, 0, 2, EXTENDED_CHUNK_SIZE - 2, EXTENDED_CHUNK_SIZE - 2 };

    private static final int NW = -EXTENDED_CHUNK_SIZE - 1;
    private static final int N  = -EXTENDED_CHUNK_SIZE;
    private static final int NE = -EXTENDED_CHUNK_SIZE + 1;
    private static final int W  = -1;

    private static final int E  = 1;
    private static final int SW = EXTENDED_CHUNK_SIZE - 1;
    private static final int S  = EXTENDED_CHUNK_SIZE;
    private static final int SE = EXTENDED_CHUNK_SIZE + 1;

    protected final int[][] neighborOffsets = new int[3][3];

    private final int[] extendedChunk = new int[EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE]; // chunk's copy with halo
    private final int[] candidatesBuffer = new int[EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE];
    private final byte[] lbs = new byte[EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE];
    private final boolean[] processed = new boolean[EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE];

    protected int candidatesBufferIndex = 0;

    protected final void fillOffsets(int centerChunkIndex, int chunkX, int chunkY, int width) {
        neighborOffsets[0][0] = ((chunkY - 1) * width + (chunkX - 1)) << FLAT_CHUNK_SIZE_LOG_2;
        neighborOffsets[0][1] = ((chunkY - 1) * width + (chunkX)) << FLAT_CHUNK_SIZE_LOG_2;
        neighborOffsets[0][2] = ((chunkY - 1) * width + (chunkX + 1)) << FLAT_CHUNK_SIZE_LOG_2;

        neighborOffsets[1][0] = ((chunkY) * width + (chunkX - 1)) << FLAT_CHUNK_SIZE_LOG_2;
        neighborOffsets[1][1] = centerChunkIndex << FLAT_CHUNK_SIZE_LOG_2;
        neighborOffsets[1][2] = ((chunkY) * width + (chunkX + 1)) << FLAT_CHUNK_SIZE_LOG_2;

        neighborOffsets[2][0] = ((chunkY + 1) * width + (chunkX - 1)) << FLAT_CHUNK_SIZE_LOG_2;
        neighborOffsets[2][1] = ((chunkY + 1) * width + (chunkX)) << FLAT_CHUNK_SIZE_LOG_2;
        neighborOffsets[2][2] = ((chunkY + 1) * width + (chunkX + 1)) << FLAT_CHUNK_SIZE_LOG_2;
    }

    protected final void fillExtendedChunkRegion(byte[] read, int[] regionParams, int chunkOffset) {
        int yStart = regionParams[0], yEnd = regionParams[1], xStart = regionParams[2], xEnd = regionParams[3];
        int dyStart = regionParams[4], dxStart = regionParams[5];
        for (int y = yStart, dy = dyStart; y < yEnd; y++, dy++) {
            int row = y << CHUNK_SIZE_LOG_2;
            int drow = dy * EXTENDED_CHUNK_SIZE;
            for (int x = xStart, dx = dxStart; x < xEnd; x++, dx++) {
                int i = row + x + chunkOffset;
                int di = drow + dx;
                extendedChunk[di] = i;
                lbs[di] = (byte) (read[i] & 1);
            }
        }
    }

    private static final int START_Y = 2; private static final int END_Y = EXTENDED_CHUNK_SIZE - 2;
    private static final int START_X = 2; private static final int END_X = EXTENDED_CHUNK_SIZE - 2;

    protected final void collectCandidates() {
        int cbi = candidatesBufferIndex;
        for (int y = START_Y; y < END_Y; y++) {
            int row = y * EXTENDED_CHUNK_SIZE;
            for (int x = START_X; x < END_X; x++) {
                int i = row + x;
                if (lbs[i] == 0) continue;
                if (!processed[i + NW]) { processed[i + NW] = true; candidatesBuffer[cbi++] = i + NW; }
                if (!processed[i + N ]) { processed[i + N ] = true; candidatesBuffer[cbi++] = i + N ; }
                if (!processed[i + NE]) { processed[i + NE] = true; candidatesBuffer[cbi++] = i + NE; }
                if (!processed[i + W ]) { processed[i + W ] = true; candidatesBuffer[cbi++] = i + W ; }
                if (!processed[i     ]) { processed[i     ] = true; candidatesBuffer[cbi++] = i     ; }
                if (!processed[i + E ]) { processed[i + E ] = true; candidatesBuffer[cbi++] = i + E ; }
                if (!processed[i + SW]) { processed[i + SW] = true; candidatesBuffer[cbi++] = i + SW; }
                if (!processed[i + S ]) { processed[i + S ] = true; candidatesBuffer[cbi++] = i + S ; }
                if (!processed[i + SE]) { processed[i + SE] = true; candidatesBuffer[cbi++] = i + SE; }
            }
        }
        candidatesBufferIndex = cbi;
    }

    protected final void processCandidates(byte[] read, byte[] back, boolean[] isDirty, byte[] table) {
        int bufferSize = candidatesBufferIndex;
        for (int i = 0; i < bufferSize; i++) {
            int extChunkCellInx = candidatesBuffer[i];

            byte nw = lbs[extChunkCellInx + NW],  n = lbs[extChunkCellInx + N            ], ne = lbs[extChunkCellInx + NE];
            byte w =  lbs[extChunkCellInx + W ],  c = read[extendedChunk[extChunkCellInx]], e = lbs[extChunkCellInx + E  ];
            byte sw = lbs[extChunkCellInx + SW],  s = lbs[extChunkCellInx + S            ], se = lbs[extChunkCellInx + SE];
            int index = ((c & 0xFF) << 8) | ((nw << 7) | (n << 6) | (ne << 5) | (w << 4) | (e << 3) | (sw << 2) | (s << 1) | se);
            byte nextState = table[index];

            int chunkCellInx = extendedChunk[extChunkCellInx];
            int chunkIndex = chunkCellInx >> FLAT_CHUNK_SIZE_LOG_2;
            isDirty[chunkIndex] = true;
            back[chunkCellInx] = nextState;

            processed[extChunkCellInx] = false;
        }
    }

}
