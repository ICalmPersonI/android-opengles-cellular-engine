#include <cstdint>
#include <cmath>
#include "../shared_constants.h"

#ifndef CELLULARAUTOMATON_EXTENDED_CHUNK_H
#define CELLULARAUTOMATON_EXTENDED_CHUNK_H

namespace spatial_grid_processor {
    constexpr uint32_t EXTENDED_CHUNK_HALO_SIZE = 2;
    constexpr uint32_t EXTENDED_CHUNK_SIZE = (CHUNK_SIZE + EXTENDED_CHUNK_HALO_SIZE * 2);
    constexpr uint32_t FLAT_EXTENDED_CHUNK_SIZE = EXTENDED_CHUNK_SIZE * EXTENDED_CHUNK_SIZE;

    constexpr uint32_t NW = -EXTENDED_CHUNK_SIZE - 1;
    constexpr uint32_t N  = -EXTENDED_CHUNK_SIZE;
    constexpr uint32_t NE = -EXTENDED_CHUNK_SIZE + 1;
    constexpr uint32_t W  = -1;

    constexpr uint32_t E  = 1;
    constexpr uint32_t SW = EXTENDED_CHUNK_SIZE - 1;
    constexpr uint32_t S  = EXTENDED_CHUNK_SIZE;
    constexpr uint32_t SE = EXTENDED_CHUNK_SIZE + 1;

    struct ExtendedChunk {
        uint8_t values[FLAT_EXTENDED_CHUNK_SIZE];

        void fillTopLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillTopRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillBottomLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillBottomRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillLeftRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillTopRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillRightRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillBottomRegion(const uint8_t* read_buffer, uint32_t chunk_offset);
        void fillCenterRegion(const uint8_t* read_buffer, uint32_t chunk_offset, uint8_t* back_is_dirty);
    };
}

#endif //CELLULARAUTOMATON_EXTENDED_CHUNK_H
