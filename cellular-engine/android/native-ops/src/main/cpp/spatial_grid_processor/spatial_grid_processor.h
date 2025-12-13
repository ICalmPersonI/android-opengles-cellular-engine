#ifndef CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H
#define CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H

#include "extended_chunk.h"
#include "../rule/rule.h"

class SpatialGridProcessor {
    uint32_t top_left_chunk_offset;
    uint32_t top_chunk_offset;
    uint32_t top_right_chunk_offset;

    uint32_t left_chunk_offset;
    uint32_t center_chunk_offset;
    uint32_t right_chunk_offset;

    uint32_t bottom_left_chunk_offset;
    uint32_t bottom_chunk_offset;
    uint32_t bottom_right_chunk_offset;

    ExtendedChunk extendedChunk;

    void fillExtendedChunk(const uint8_t* read_buffer);
    void determineOffsets(uint32_t centerChunkIndex, uint32_t chunkX, uint32_t chunkY,uint32_t widthInChunks, uint32_t heightInChunks);
    void processExtendedChunk(uint8_t* back_buffer, uint8_t* back_is_dirty, uint32_t* cell_state_count_buffer, Rule* rule);

public:
    void process(
            const uint8_t* read_buffer, const uint8_t* read_is_stable_buffer,
            uint8_t* back_buffer, uint8_t* back_is_dirty_buffer,
            uint32_t height_in_chunks, uint32_t width_in_chunks,
            uint32_t* cell_state_count_buffer, Rule* rule
    );
};

#endif //CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H
