#include <cstring>
#include <android/log.h>
#include "extended_texture_buffer_chunk.h"
#include <sstream>

namespace spatial_grid_processor {

    constexpr uint32_t safe_mod(int a, int n) {
        return ((a % n) + n) % n;
    }

    void ExtendedTextureBuffer::clear() {
        memset(values, 0, height * width);
    }

    void ExtendedTextureBuffer::fill_top_left_region() {
        uint32_t src_offset = (safe_mod(src_start_chunk_y - 1, src_height_in_chunks) * src_width_in_chunks + safe_mod(src_start_chunk_x - 1, src_width_in_chunks)) << FLAT_CHUNK_SIZE_LOG2;
        uint32_t dst_index = 1 * width + 1;
        uint32_t src_index = (CHUNK_SIZE - 1) * CHUNK_SIZE + CHUNK_SIZE - 1 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_top_right_region() {
        uint32_t src_offset = (safe_mod(src_start_chunk_y - 1, src_height_in_chunks) * src_width_in_chunks + safe_mod(src_start_chunk_x + region_width_in_chunks, src_width_in_chunks)) << FLAT_CHUNK_SIZE_LOG2;
        uint32_t dst_index = 1 * width + width - 2;
        uint32_t src_index = (CHUNK_SIZE - 1) * CHUNK_SIZE + 0 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_bottom_left_region() {
        uint32_t src_offset = (safe_mod(src_start_chunk_y + region_height_in_chunks, src_height_in_chunks) * src_width_in_chunks + safe_mod(src_start_chunk_x - 1, src_width_in_chunks)) << FLAT_CHUNK_SIZE_LOG2;
        uint32_t dst_index = (height - 2) * width + 1;
        uint32_t src_index = 0 * CHUNK_SIZE + CHUNK_SIZE - 1 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_bottom_right_region() {
        uint32_t src_offset = (safe_mod(src_start_chunk_y + region_height_in_chunks, src_height_in_chunks) * src_width_in_chunks + safe_mod(src_start_chunk_x + region_width_in_chunks, src_width_in_chunks)) << FLAT_CHUNK_SIZE_LOG2;
        uint32_t dst_index = (height - 2) * width + width - 2;
        uint32_t src_index = 0 * CHUNK_SIZE + 0 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_left_region() {
        auto dst = values;
        uint32_t dst_row_index = 2;
        uint16_t src_chunk_x = safe_mod(src_start_chunk_x - 1, src_width_in_chunks);
        for (uint16_t chunk_y = 0; chunk_y < region_height_in_chunks; chunk_y++) {

            uint16_t src_chunk_y = src_start_chunk_y + chunk_y;
            uint32_t src_chunk_offset = (src_chunk_y * src_width_in_chunks + src_chunk_x) << FLAT_CHUNK_SIZE_LOG2;

            for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
                uint32_t src_index = (y << CHUNK_SIZE_LOG2) + CHUNK_SIZE - 1 + src_chunk_offset;
                uint32_t dst_index = dst_row_index * width + 1;
                dst[dst_index] = src[src_index];
                dst_row_index++;
            }
        }
    }

    void ExtendedTextureBuffer::fill_top_region() {
        auto dst = values;
        uint32_t dst_offset = 1 * width + 2;
        uint16_t src_chunk_y = safe_mod(src_start_chunk_y - 1, src_height_in_chunks);
        for (uint16_t chunk_x = 0; chunk_x < region_width_in_chunks; chunk_x++) {

            uint16_t src_chunk_x = src_start_chunk_x + chunk_x;
            uint32_t src_chunk_offset = (src_chunk_y * src_width_in_chunks + src_chunk_x) << FLAT_CHUNK_SIZE_LOG2;
            uint32_t src_offset = (CHUNK_SIZE - 1) * CHUNK_SIZE + src_chunk_offset;

            memcpy(dst + dst_offset, src + src_offset, CHUNK_SIZE);
            dst_offset += CHUNK_SIZE;
        }

    }

    void ExtendedTextureBuffer::fill_right_region() {
        auto dst = values;
        uint32_t dst_row_index = 2;
        uint16_t src_chunk_x = safe_mod(src_start_chunk_x + region_width_in_chunks, src_width_in_chunks);
        for (uint16_t chunk_y = 0; chunk_y < region_height_in_chunks; chunk_y++) {

            uint16_t src_chunk_y = src_start_chunk_y + chunk_y;
            uint32_t src_chunk_offset = (src_chunk_y * src_width_in_chunks + src_chunk_x) << FLAT_CHUNK_SIZE_LOG2;

            for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
                uint32_t src_index = (y << CHUNK_SIZE_LOG2) + 0 + src_chunk_offset;
                uint32_t dst_index = dst_row_index * width + width - 2;
                dst[dst_index] = src[src_index];
                dst_row_index++;
            }
        }
    }

    void ExtendedTextureBuffer::fill_bottom_region() {
        auto dst = values;
        uint32_t dst_offset = (height - 2) * width + 2;
        uint16_t src_chunk_y = safe_mod(src_start_chunk_y + region_height_in_chunks, src_height_in_chunks);
        for (uint16_t chunk_x = 0; chunk_x < region_width_in_chunks; chunk_x++) {

            uint16_t src_chunk_x = src_start_chunk_x + chunk_x;
            uint32_t src_chunk_offset = (src_chunk_y * src_width_in_chunks + src_chunk_x) << FLAT_CHUNK_SIZE_LOG2;
            uint32_t src_offset = 0 * CHUNK_SIZE + src_chunk_offset;

            memcpy(dst + dst_offset, src + src_offset, CHUNK_SIZE);
            dst_offset += CHUNK_SIZE;
        }
    }

    void ExtendedTextureBuffer::fill_center_region() {
        auto dst = values;
        for (uint16_t chunk_y = 0; chunk_y < region_height_in_chunks; chunk_y++) {
            for (uint16_t chunk_x = 0; chunk_x < region_width_in_chunks; chunk_x++) {
                uint16_t src_chunk_y = chunk_y + src_start_chunk_y;
                uint16_t src_chunk_x = chunk_x + src_start_chunk_x;
                uint32_t src_offset = (src_chunk_y * src_width_in_chunks + src_chunk_x) << FLAT_CHUNK_SIZE_LOG2;

                uint32_t dst_offset = ((chunk_y << CHUNK_SIZE_LOG2) + HALO_SIZE) * width + ((chunk_x << CHUNK_SIZE_LOG2) + HALO_SIZE);
                for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
                    memcpy(dst + dst_offset, src + src_offset, CHUNK_SIZE);
                    src_offset += CHUNK_SIZE;
                    dst_offset += width;
                }
            }
        }

    }
}


