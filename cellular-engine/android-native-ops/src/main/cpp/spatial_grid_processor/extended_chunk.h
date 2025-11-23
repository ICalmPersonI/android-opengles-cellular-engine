#include <cstdint>
#include <cmath>
#include "../shared_constants.h"

#ifndef CELLULARAUTOMATON_EXTENDED_CHUNK_H
#define CELLULARAUTOMATON_EXTENDED_CHUNK_H

constexpr uint32_t EXTENDED_CHUNK_SIZE = (CHUNK_SIZE + 4);
constexpr uint32_t FLAT_EXTENDED_CHUNK_SIZE = EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE;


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

constexpr uint32_t NW = -EXTENDED_CHUNK_SIZE - 1;
constexpr uint32_t N  = -EXTENDED_CHUNK_SIZE;
constexpr uint32_t NE = -EXTENDED_CHUNK_SIZE + 1;
constexpr uint32_t W  = -1;

constexpr uint32_t E  = 1;
constexpr uint32_t SW = EXTENDED_CHUNK_SIZE - 1;
constexpr uint32_t S  = EXTENDED_CHUNK_SIZE;
constexpr uint32_t SE = EXTENDED_CHUNK_SIZE + 1;

extern uint32_t indices[FLAT_EXTENDED_CHUNK_SIZE];
extern uint8_t lsbs[FLAT_EXTENDED_CHUNK_SIZE];
extern bool candidates[FLAT_EXTENDED_CHUNK_SIZE];

void fillTopLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillTopRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillBottomLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillBottomRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillTopRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillBottomRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
void fillCenterRegion(const uint8_t* read_buffer, uint32_t chunk_offset);

#endif //CELLULARAUTOMATON_EXTENDED_CHUNK_H
