#include "extended_chunk.h"

namespace spatial_grid_processor {
    constexpr uint32_t TL_00 = 0 * EXTENDED_CHUNK_SIZE + 0;
    constexpr uint32_t TL_01 = 0 * EXTENDED_CHUNK_SIZE + 1;
    constexpr uint32_t TL_10 = 1 * EXTENDED_CHUNK_SIZE + 0;
    constexpr uint32_t TL_11 = 1 * EXTENDED_CHUNK_SIZE + 1;

    constexpr uint32_t TR_00 = 0 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    constexpr uint32_t TR_01 = 0 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;
    constexpr uint32_t TR_10 = 1 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    constexpr uint32_t TR_11 = 1 * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;;

    constexpr uint32_t BL_00 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + 0;
    constexpr uint32_t BL_01 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + 1;
    constexpr uint32_t BL_10 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + 0;
    constexpr uint32_t BL_11 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + 1;

    constexpr uint32_t BR_00 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    constexpr uint32_t BR_01 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;
    constexpr uint32_t BR_10 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 2;
    constexpr uint32_t BR_11 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE - 1;


    constexpr uint32_t TL_VAL_00 = (CHUNK_SIZE - 2) * CHUNK_SIZE + CHUNK_SIZE - 2;
    constexpr uint32_t TL_VAL_01 = (CHUNK_SIZE - 2) * CHUNK_SIZE + CHUNK_SIZE - 1;
    constexpr uint32_t TL_VAL_10 = (CHUNK_SIZE - 1) * CHUNK_SIZE + CHUNK_SIZE - 2;
    constexpr uint32_t TL_VAL_11 = (CHUNK_SIZE - 1) * CHUNK_SIZE + CHUNK_SIZE - 1;

    constexpr uint32_t TR_VAL_00 = (CHUNK_SIZE - 2) * CHUNK_SIZE + 0;
    constexpr uint32_t TR_VAL_01 = (CHUNK_SIZE - 2) * CHUNK_SIZE + 1;
    constexpr uint32_t TR_VAL_10 = (CHUNK_SIZE - 1) * CHUNK_SIZE + 0;
    constexpr uint32_t TR_VAL_11 = (CHUNK_SIZE - 1) * CHUNK_SIZE + 1;

    constexpr uint32_t BL_VAL_00 = 0 * CHUNK_SIZE + CHUNK_SIZE - 2;
    constexpr uint32_t BL_VAL_01 = 0 * CHUNK_SIZE + CHUNK_SIZE - 1;
    constexpr uint32_t BL_VAL_10 = 1 * CHUNK_SIZE + CHUNK_SIZE - 2;
    constexpr uint32_t BL_VAL_11 = 1 * CHUNK_SIZE + CHUNK_SIZE - 1;

    constexpr uint32_t BR_VAL_00 = 0 * CHUNK_SIZE + 0;
    constexpr uint32_t BR_VAL_01 = 0 * CHUNK_SIZE + 1;
    constexpr uint32_t BR_VAL_10 = 1 * CHUNK_SIZE + 0;
    constexpr uint32_t BR_VAL_11 = 1 * CHUNK_SIZE + 1;


    constexpr uint32_t TOP_ROW_M2 = (CHUNK_SIZE - 2) << CHUNK_SIZE_LOG2;
    constexpr uint32_t TOP_ROW_M1 = (CHUNK_SIZE - 1) << CHUNK_SIZE_LOG2;
    constexpr uint32_t BOTTOM_ROW_0 = 0 << CHUNK_SIZE_LOG2;
    constexpr uint32_t BOTTOM_ROW_1 = 1 << CHUNK_SIZE_LOG2;

    constexpr uint32_t EXT_ROW_TOP_0 = 0 * EXTENDED_CHUNK_SIZE;
    constexpr uint32_t EXT_ROW_TOP_1 = 1 * EXTENDED_CHUNK_SIZE;
    constexpr uint32_t EXT_ROW_BOTTOM_M2 = (EXTENDED_CHUNK_SIZE - 2) * EXTENDED_CHUNK_SIZE;
    constexpr uint32_t EXT_ROW_BOTTOM_M1 = (EXTENDED_CHUNK_SIZE - 1) * EXTENDED_CHUNK_SIZE;

    constexpr uint32_t EXT_COL_LEFT_M2 = CHUNK_SIZE - 2;
    constexpr uint32_t EXT_COL_LEFT_M1 = CHUNK_SIZE - 1;
    constexpr uint32_t EXT_COL_RIGHT_M2 = EXTENDED_CHUNK_SIZE - 2;
    constexpr uint32_t EXT_COL_RIGHT_M1 = EXTENDED_CHUNK_SIZE - 1;

    void ExtendedChunk::fillTopLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        uint32_t  idx1 = TL_VAL_00 + chunk_offset;
        uint32_t  idx2 = TL_VAL_01 + chunk_offset;
        uint32_t  idx3 = TL_VAL_10 + chunk_offset;
        uint32_t  idx4 = TL_VAL_11 + chunk_offset;

        values[TL_00] = read_buffer[idx1];
        values[TL_01] = read_buffer[idx2];
        values[TL_10] = read_buffer[idx3];
        values[TL_11] = read_buffer[idx4];
    }

    void ExtendedChunk::fillTopRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        uint32_t idx1 = TR_VAL_00 + chunk_offset;
        uint32_t idx2 = TR_VAL_01 + chunk_offset;
        uint32_t idx3 = TR_VAL_10 + chunk_offset;
        uint32_t idx4 = TR_VAL_11 + chunk_offset;

        values[TR_00] = read_buffer[idx1];
        values[TR_01] = read_buffer[idx2];
        values[TR_10] = read_buffer[idx3];
        values[TR_11] = read_buffer[idx4];
    }

    void ExtendedChunk::fillBottomLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        uint32_t idx1 = BL_VAL_00 + chunk_offset;
        uint32_t idx2 = BL_VAL_01 + chunk_offset;
        uint32_t idx3 = BL_VAL_10 + chunk_offset;
        uint32_t idx4 = BL_VAL_11 + chunk_offset;

        values[BL_00] = read_buffer[idx1];
        values[BL_01] = read_buffer[idx2];
        values[BL_10] = read_buffer[idx3];
        values[BL_11] = read_buffer[idx4];
    }

    void ExtendedChunk::fillBottomRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        uint32_t idx1 = BR_VAL_00 + chunk_offset;
        uint32_t idx2 = BR_VAL_01 + chunk_offset;
        uint32_t idx3 = BR_VAL_10 + chunk_offset;
        uint32_t idx4 = BR_VAL_11 + chunk_offset;

        values[BR_00] = read_buffer[idx1];
        values[BR_01] = read_buffer[idx2];
        values[BR_10] = read_buffer[idx3];
        values[BR_11] = read_buffer[idx4];
    }

    void ExtendedChunk::fillLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        uint32_t drow = EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE;
        for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
            uint32_t row = y << CHUNK_SIZE_LOG2;

            uint32_t i = row + EXT_COL_LEFT_M2 + chunk_offset;
            uint32_t di = drow;
            values[di] = read_buffer[i];

            uint32_t j = row + EXT_COL_LEFT_M1 + chunk_offset;
            uint32_t dj = drow + 1;
            values[dj] = read_buffer[j];

            drow += EXTENDED_CHUNK_SIZE;
        }
    }

    void ExtendedChunk::fillTopRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        for (uint16_t x = 0; x < CHUNK_SIZE; x++) {
            uint32_t dx = (x + 2);

            uint32_t i = TOP_ROW_M2 + x + chunk_offset;
            uint32_t di = EXT_ROW_TOP_0 + dx;
            values[di] = read_buffer[i];

            uint32_t j = TOP_ROW_M1 + x + chunk_offset;
            uint32_t dj = EXT_ROW_TOP_1 + dx;
            values[dj] = read_buffer[j];

        }
    }

    void ExtendedChunk::fillRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        uint32_t drow = EXTENDED_CHUNK_SIZE + EXTENDED_CHUNK_SIZE;
        for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
            uint32_t row = y << CHUNK_SIZE_LOG2;

            uint32_t i = row + chunk_offset;
            uint32_t di = drow + EXT_COL_RIGHT_M2;
            values[di] = read_buffer[i];


            uint32_t j = row + 1 + chunk_offset;
            uint32_t dj = drow + EXT_COL_RIGHT_M1;
            values[dj] = read_buffer[j];


            drow += EXTENDED_CHUNK_SIZE;
        }
    }

    void ExtendedChunk::fillBottomRegion(const uint8_t* read_buffer, uint32_t chunk_offset) {
        for (uint16_t x = 0; x < CHUNK_SIZE; x++) {
            uint32_t dx = (x + 2);

            uint32_t i = BOTTOM_ROW_0 + x + chunk_offset;
            uint32_t di = EXT_ROW_BOTTOM_M2 + dx;
            values[di] = read_buffer[i];


            uint32_t j = BOTTOM_ROW_1 + x + chunk_offset;
            uint32_t dj = EXT_ROW_BOTTOM_M1 + dx;
            values[dj] = read_buffer[j];

        }
    }

    void ExtendedChunk::fillCenterRegion(const uint8_t* read_buffer, uint32_t chunk_offset, uint8_t* back_is_dirty) {
        for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
            uint32_t row = (y << CHUNK_SIZE_LOG2) + chunk_offset;
            uint32_t drow = (y + 2) * EXTENDED_CHUNK_SIZE;

            for (uint16_t x = 0; x < CHUNK_SIZE; x++) {
                uint32_t dx = x + 2;

                uint32_t i = row + x;
                uint32_t di = drow + dx;

                uint8_t value = read_buffer[i];
                values[di] = value;

                if (value != 0) {
                    /*
                     * It is assumed that the candidate can potentially change.
                     * This is the only way to track whether neighboring chunks have changed.
                     */
                    uint32_t chunk_index = i >> FLAT_CHUNK_SIZE_LOG2;
                    back_is_dirty[chunk_index] = true;
                }

            }
        }
    }
}


