package com.calmperson.cellularengine.domain.spatialgrid.processor;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;

public class ExtendedChunk {

    static final int EXTENDED_CHUNK_SIZE = (CHUNK_SIZE + 4);
    static final int FLAT_EXTENDED_CHUNK_SIZE = EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE;


    private static final int TL_00 = 0 * EXTENDED_CHUNK_SIZE + 0;
    private static final int TL_01 = 0 * EXTENDED_CHUNK_SIZE + 1;
    private static final int TL_10 = 1 * EXTENDED_CHUNK_SIZE + 0;
    private static final int TL_11 = 1 * EXTENDED_CHUNK_SIZE + 1;

    private static final int TR_00 = 0 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    private static final int TR_01 = 0 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;
    private static final int TR_10 = 1 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    private static final int TR_11 = 1 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;;

    private static final int BL_00 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + 0;
    private static final int BL_01 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + 1;
    private static final int BL_10 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + 0;
    private static final int BL_11 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + 1;

    private static final int BR_00 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    private static final int BR_01 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;
    private static final int BR_10 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    private static final int BR_11 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;


    private static final int TL_VAL_00 = (CHUNK_SIZE - 2) * CHUNK_SIZE + CHUNK_SIZE - 2;
    private static final int TL_VAL_01 = (CHUNK_SIZE - 2) * CHUNK_SIZE + CHUNK_SIZE - 1;
    private static final int TL_VAL_10 = (CHUNK_SIZE - 1) * CHUNK_SIZE + CHUNK_SIZE - 2;
    private static final int TL_VAL_11 = (CHUNK_SIZE - 1) * CHUNK_SIZE + CHUNK_SIZE - 1;

    private static final int TR_VAL_00 = (CHUNK_SIZE - 2) * CHUNK_SIZE + 0;
    private static final int TR_VAL_01 = (CHUNK_SIZE - 2) * CHUNK_SIZE + 1;
    private static final int TR_VAL_10 = (CHUNK_SIZE - 1) * CHUNK_SIZE + 0;
    private static final int TR_VAL_11 = (CHUNK_SIZE - 1) * CHUNK_SIZE + 1;

    private static final int BL_VAL_00 = 0 * CHUNK_SIZE + CHUNK_SIZE - 2;
    private static final int BL_VAL_01 = 0 * CHUNK_SIZE + CHUNK_SIZE - 1;
    private static final int BL_VAL_10 = 1 * CHUNK_SIZE + CHUNK_SIZE - 2;
    private static final int BL_VAL_11 = 1 * CHUNK_SIZE + CHUNK_SIZE - 1;

    private static final int BR_VAL_00 = 0 * CHUNK_SIZE + 0;
    private static final int BR_VAL_01 = 0 * CHUNK_SIZE + 1;
    private static final int BR_VAL_10 = 1 * CHUNK_SIZE + 0;
    private static final int BR_VAL_11 = 1 * CHUNK_SIZE + 1;


    private static final int TOP_ROW_M2 = (CHUNK_SIZE - 2) << CHUNK_SIZE_LOG_2;
    private static final int TOP_ROW_M1 = (CHUNK_SIZE - 1) << CHUNK_SIZE_LOG_2;
    private static final int BOTTOM_ROW_0 = 0 << CHUNK_SIZE_LOG_2;
    private static final int BOTTOM_ROW_1 = 1 << CHUNK_SIZE_LOG_2;

    private static final int EXT_ROW_TOP_0 = 0 * EXTENDED_CHUNK_SIZE;
    private static final int EXT_ROW_TOP_1 = 1 * EXTENDED_CHUNK_SIZE;
    private static final int EXT_ROW_BOTTOM_M2 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE;
    private static final int EXT_ROW_BOTTOM_M1 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE;

    private static final int EXT_COL_LEFT_M2 = CHUNK_SIZE - 2;
    private static final int EXT_COL_LEFT_M1 = CHUNK_SIZE - 1;
    private static final int EXT_COL_RIGHT_M2 = EXTENDED_CHUNK_SIZE - 2;
    private static final int EXT_COL_RIGHT_M1 = EXTENDED_CHUNK_SIZE - 1;

    static final int NW = -EXTENDED_CHUNK_SIZE - 1;
    static final int N  = -EXTENDED_CHUNK_SIZE;
    static final int NE = -EXTENDED_CHUNK_SIZE + 1;
    static final int W  = -1;

    static final int E  = 1;
    static final int SW = EXTENDED_CHUNK_SIZE - 1;
    static final int S  = EXTENDED_CHUNK_SIZE;
    static final int SE = EXTENDED_CHUNK_SIZE + 1;


    final int[] indices = new int[FLAT_EXTENDED_CHUNK_SIZE];
    final byte[] lsbs = new byte[FLAT_EXTENDED_CHUNK_SIZE];
    final boolean[] candidates = new boolean[FLAT_EXTENDED_CHUNK_SIZE];

    final void fillTopLeftRegion(byte[] read, int chunkOffset) {
        int idx1 = TL_VAL_00 + chunkOffset;
        int idx2 = TL_VAL_01 + chunkOffset;
        int idx3 = TL_VAL_10 + chunkOffset;
        int idx4 = TL_VAL_11 + chunkOffset;

        indices[TL_00] = idx1;
        indices[TL_01] = idx2;
        indices[TL_10] = idx3;
        indices[TL_11] = idx4;

        lsbs[TL_00] = (byte) (read[idx1] & 1);
        lsbs[TL_01] = (byte) (read[idx2] & 1);
        lsbs[TL_10] = (byte) (read[idx3] & 1);
        lsbs[TL_11] = (byte) (read[idx4] & 1);

    }

    final void fillTopRightRegion(byte[] read, int chunkOffset) {
        int idx1 = TR_VAL_00 + chunkOffset;
        int idx2 = TR_VAL_01 + chunkOffset;
        int idx3 = TR_VAL_10 + chunkOffset;
        int idx4 = TR_VAL_11 + chunkOffset;

        indices[TR_00] = idx1;
        indices[TR_01] = idx2;
        indices[TR_10] = idx3;
        indices[TR_11] = idx4;

        lsbs[TR_00] = (byte) (read[idx1] & 1);
        lsbs[TR_01] = (byte) (read[idx2] & 1);
        lsbs[TR_10] = (byte) (read[idx3] & 1);
        lsbs[TR_11] = (byte) (read[idx4] & 1);

    }

    final void fillBottomLeftRegion(byte[] read, int chunkOffset) {
        int idx1 = BL_VAL_00 + chunkOffset;
        int idx2 = BL_VAL_01 + chunkOffset;
        int idx3 = BL_VAL_10 + chunkOffset;
        int idx4 = BL_VAL_11 + chunkOffset;

        indices[BL_00] = idx1;
        indices[BL_01] = idx2;
        indices[BL_10] = idx3;
        indices[BL_11] = idx4;

        lsbs[BL_00] = (byte) (read[idx1] & 1);
        lsbs[BL_01] = (byte) (read[idx2] & 1);
        lsbs[BL_10] = (byte) (read[idx3] & 1);
        lsbs[BL_11] = (byte) (read[idx4] & 1);
    }

    final void fillBottomRightRegion(byte[] read, int chunkOffset) {
        int idx1 = BR_VAL_00 + chunkOffset;
        int idx2 = BR_VAL_01 + chunkOffset;
        int idx3 = BR_VAL_10 + chunkOffset;
        int idx4 = BR_VAL_11 + chunkOffset;

        indices[BR_00] = idx1;
        indices[BR_01] = idx2;
        indices[BR_10] = idx3;
        indices[BR_11] = idx4;

        lsbs[BR_00] = (byte) (read[idx1] & 1);
        lsbs[BR_01] = (byte) (read[idx2] & 1);
        lsbs[BR_10] = (byte) (read[idx3] & 1);
        lsbs[BR_11] = (byte) (read[idx4] & 1);
    }

    final void fillLeftRegion(byte[] read, int chunkOffset) {
        int drow = EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE;
        for (int y = 0; y < CHUNK_SIZE; y++) {
            int row = y << CHUNK_SIZE_LOG_2;

            int i = row + EXT_COL_LEFT_M2 + chunkOffset;
            int di = drow;
            indices[di] = i;
            lsbs[di] = (byte) (read[i] & 1);

            int j = row + EXT_COL_LEFT_M1 + chunkOffset;
            int dj = drow + 1;
            indices[dj] = j;
            lsbs[dj] = (byte) (read[j] & 1);

            drow += EXTENDED_CHUNK_SIZE;
        }
    }

    final void fillTopRegion(byte[] read, int chunkOffset) {
        for (int x = 0; x < CHUNK_SIZE; x++) {
            int dx = (x + 2);

            int i = TOP_ROW_M2 + x + chunkOffset;
            int di = EXT_ROW_TOP_0 + dx;
            indices[di] = i;
            lsbs[di] = (byte) (read[i] & 1);

            int j = TOP_ROW_M1 + x + chunkOffset;
            int dj = EXT_ROW_TOP_1 + dx;
            indices[dj] = j;
            lsbs[dj] = (byte) (read[j] & 1);

        }
    }

    final void fillRightRegion(byte[] read, int chunkOffset) {
        int drow = EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE;
        for (int y = 0; y < CHUNK_SIZE; y++) {
            int row = y << CHUNK_SIZE_LOG_2;

            int i = row + chunkOffset;
            int di = drow + EXT_COL_RIGHT_M2;
            indices[di] = i;
            lsbs[di] = (byte) (read[i] & 1);


            int j = row + 1 + chunkOffset;
            int dj = drow + EXT_COL_RIGHT_M1;
            indices[dj] = j;
            lsbs[dj] = (byte) (read[j] & 1);


            drow += EXTENDED_CHUNK_SIZE;
        }
    }

    final void fillBottomRegion(byte[] read, int chunkOffset) {
        for (int x = 0; x < CHUNK_SIZE; x++) {
            int dx = (x + 2);

            int i = BOTTOM_ROW_0 + x + chunkOffset;
            int di = EXT_ROW_BOTTOM_M2 + dx;
            indices[di] = i;
            lsbs[di] = (byte) (read[i] & 1);


            int j = BOTTOM_ROW_1 + x + chunkOffset;
            int dj = EXT_ROW_BOTTOM_M1 + dx;
            indices[dj] = j;
            lsbs[dj] = (byte) (read[j] & 1);

        }
    }

    final void fillCenterRegion(byte[] read, int chunkOffset) {
        for (int y = 0; y < CHUNK_SIZE; y++) {
            int row = y << CHUNK_SIZE_LOG_2;
            int drow = (y + 2) * EXTENDED_CHUNK_SIZE;

            for (int x = 0; x < CHUNK_SIZE; x++) {
                int dx = x + 2;

                int i = row + x + chunkOffset;
                int di = drow + dx;


                indices[di] = i;
                int lsb = read[i] & 1;
                lsbs[di] = (byte) lsb;

                if (lsb == 1) {
                    candidates[di + NW] = true; candidates[di + N] = true; candidates[di + NE] = true;
                    candidates[di + W ] = true; candidates[di    ] = true; candidates[di + E ] = true;
                    candidates[di + SW] = true; candidates[di + S] = true; candidates[di + SE] = true;
                }

            }
        }
    }

}
