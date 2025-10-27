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

    protected static class RegionParam {
        int yStart, yEnd, xStart, xEnd;
        int dyStart, dxStart;

        private RegionParam(int yStart, int yEnd, int xStart, int xEnd, int dyStart, int dxStart) {
            this.yStart = yStart;
            this.yEnd = yEnd;
            this.xStart = xStart;
            this.xEnd = xEnd;
            this.dyStart = dyStart;
            this.dxStart = dxStart;
        }
    }

    protected static final int EXTENDED_CHUNK_SIZE = (CHUNK_SIZE + 4);

    protected static final RegionParam EXTENDED_CHUNK_TOP_LEFT_REGION =  new RegionParam(CHUNK_SIZE - 2, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 0, 0     );
    protected static final RegionParam EXTENDED_CHUNK_TOP_REGION =       new RegionParam(CHUNK_SIZE - 2, CHUNK_SIZE, 0, CHUNK_SIZE, 0, 2                  );
    protected static final RegionParam EXTENDED_CHUNK_TOP_RIGHT_REGION = new RegionParam(CHUNK_SIZE - 2, CHUNK_SIZE, 0, 2, 0, EXTENDED_CHUNK_SIZE - 2);

    protected static final RegionParam EXTENDED_CHUNK_LEFT_REGION =   new RegionParam(0, CHUNK_SIZE, CHUNK_SIZE - 2, CHUNK_SIZE, 2, 0     );
    protected static final RegionParam EXTENDED_CHUNK_CENTER_REGION = new RegionParam(0, CHUNK_SIZE, 0, CHUNK_SIZE, 2, 2                  );
    protected static final RegionParam EXTENDED_CHUNK_RIGHT_REGION =  new RegionParam(0, CHUNK_SIZE, 0, 2, 2, EXTENDED_CHUNK_SIZE - 2);

    protected static final RegionParam EXTENDED_CHUNK_BOTTOM_LEFT_REGION =  new RegionParam(0, 2, CHUNK_SIZE - 2, CHUNK_SIZE, EXTENDED_CHUNK_SIZE - 2, 0     );
    protected static final RegionParam EXTENDED_CHUNK_BOTTOM_REGION =       new RegionParam(0, 2, 0, CHUNK_SIZE, EXTENDED_CHUNK_SIZE - 2, 2                  );
    protected static final RegionParam EXTENDED_CHUNK_BOTTOM_RIGHT_REGION = new RegionParam(0, 2, 0, 2, EXTENDED_CHUNK_SIZE - 2, EXTENDED_CHUNK_SIZE - 2);

    private static final int NW = -EXTENDED_CHUNK_SIZE - 1;
    private static final int N  = -EXTENDED_CHUNK_SIZE;
    private static final int NE = -EXTENDED_CHUNK_SIZE + 1;
    private static final int W  = -1;

    private static final int E  = 1;
    private static final int SW = EXTENDED_CHUNK_SIZE - 1;
    private static final int S  = EXTENDED_CHUNK_SIZE;
    private static final int SE = EXTENDED_CHUNK_SIZE + 1;

    private final int[] extendedChunk = new int[EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE]; // chunk's copy with halo
    private final boolean[] candidates = new boolean[EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE];
    private final byte[] lbs = new byte[EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE];

    protected int topLeftChunkOffset = 0;
    protected int topChunkOffset = 0;
    protected int topRightChunkOffset = 0;

    protected int leftChunkOffset = 0;
    protected int centerChunkOffset = 0;
    protected int rightChunkOffset = 0;

    protected int bottomLeftChunkOffset = 0;
    protected int bottomChunkOffset = 0;
    protected int bottomRightChunkOffset = 0;

    protected int candidatesBufferIndex = 0;

    protected final void fillOffsets(int centerChunkIndex, int chunkX, int chunkY, int width) {
        topLeftChunkOffset = ((chunkY - 1) * width + (chunkX - 1)) << FLAT_CHUNK_SIZE_LOG_2;
        topChunkOffset = ((chunkY - 1) * width + (chunkX)) << FLAT_CHUNK_SIZE_LOG_2;
        topRightChunkOffset = ((chunkY - 1) * width + (chunkX + 1)) << FLAT_CHUNK_SIZE_LOG_2;

        leftChunkOffset = ((chunkY) * width + (chunkX - 1)) << FLAT_CHUNK_SIZE_LOG_2;
        centerChunkOffset = centerChunkIndex << FLAT_CHUNK_SIZE_LOG_2;
        rightChunkOffset = ((chunkY) * width + (chunkX + 1)) << FLAT_CHUNK_SIZE_LOG_2;

        bottomLeftChunkOffset = ((chunkY + 1) * width + (chunkX - 1)) << FLAT_CHUNK_SIZE_LOG_2;
        bottomChunkOffset = ((chunkY + 1) * width + (chunkX)) << FLAT_CHUNK_SIZE_LOG_2;
        bottomRightChunkOffset = ((chunkY + 1) * width + (chunkX + 1)) << FLAT_CHUNK_SIZE_LOG_2;
    }

    protected final void fillExtendedChunkRegion(byte[] read, RegionParam param, int chunkOffset) {
        int yStart = param.yStart, yEnd = param.yEnd, xStart = param.xStart, xEnd = param.xEnd;
        int dyStart = param.dyStart, dxStart = param.dxStart;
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

    protected final void collectCandidates() {
        for (int y = 2; y < EXTENDED_CHUNK_SIZE - 2; y++) {
            int row = y * EXTENDED_CHUNK_SIZE;
            for (int x = 2; x < EXTENDED_CHUNK_SIZE - 2; x++) {
                int i = row + x;
                if (lbs[i] == 0) continue;
                candidates[i + NW] = true; candidates[i + N] = true; candidates[i + NE] = true;
                candidates[i + W ] = true; candidates[i    ] = true; candidates[i + E ] = true;
                candidates[i + SW] = true; candidates[i + S] = true; candidates[i + SE] = true;
            }
        }
    }

    protected final void processCandidates(byte[] read, byte[] back, boolean[] isDirty, byte[] table) {
        for (int y = 1; y < EXTENDED_CHUNK_SIZE - 1; y++) {
            int row = y * EXTENDED_CHUNK_SIZE;
            for (int x = 1; x < EXTENDED_CHUNK_SIZE - 1; x++) {
                int i = row + x;
                if (!candidates[i]) continue;

                int cellIndex = extendedChunk[i];

                byte nw = lbs[i + NW], n = lbs[i + N     ], ne = lbs[i + NE];
                byte w =  lbs[i + W ], c = read[cellIndex], e =  lbs[i + E ];
                byte sw = lbs[i + SW], s = lbs[i + S     ], se = lbs[i + SE];
                int index = ((c & 0xFF) << 8) | ((nw << 7) | (n << 6) | (ne << 5) | (w << 4) | (e << 3) | (sw << 2) | (s << 1) | se);
                byte nextState = table[index];

                int chunkIndex = cellIndex >> FLAT_CHUNK_SIZE_LOG_2;
                isDirty[chunkIndex] = true;

                back[cellIndex] = nextState;

                candidates[i] = false;
            }
        }

    }

}
