#include <cmath>

#ifndef CELLULARAUTOMATON_CONSTANTS_H
#define CELLULARAUTOMATON_CONSTANTS_H

constexpr uint16_t CHUNK_SIZE = 256;
constexpr uint32_t FLAT_CHUNK_SIZE = CHUNK_SIZE * CHUNK_SIZE;
constexpr uint8_t CHUNK_SIZE_LOG2 = 8;
constexpr uint8_t FLAT_CHUNK_SIZE_LOG2 = 16;

constexpr uint16_t CELL_STATES_NUMBER = 256;

constexpr uint8_t EMPTY_CELL_VALUE = 255;

#endif //CELLULARAUTOMATON_CONSTANTS_H
