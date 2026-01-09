#include <cstring>
#include <android/log.h>
#include "extended_texture_buffer.h"
#include <sstream>
#include "../spatial_grid.h"

namespace spatial_grid_processor {

    constexpr uint32_t safe_mod(int32_t a, int32_t n) {
        return ((a % n) + n) % n;
    }

    void ExtendedTextureBuffer::fill_top_left_region() {
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t src_chunk_y = safe_mod(src_start_chunk_y - 1, src_height_in_chunks);
        uint32_t src_chunk_x = safe_mod(src_start_chunk_x - 1, src_width_in_chunks);
        uint32_t src_offset = (src_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_chunk_x * spatial_grid::CHUNK_SIZE);
        uint32_t dst_index = 1 * width + 1;
        uint32_t src_index = (spatial_grid::CHUNK_SIZE - 1) * src_width + spatial_grid::CHUNK_SIZE - 1 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_top_right_region() {
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t src_chunk_y = safe_mod(src_start_chunk_y - 1, src_height_in_chunks);
        uint32_t src_chunk_x = safe_mod(src_start_chunk_x + region_width_in_chunks, src_width_in_chunks);
        uint32_t src_offset = (src_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_chunk_x * spatial_grid::CHUNK_SIZE);
        uint32_t dst_index = 1 * width + width - 2;
        uint32_t src_index = (spatial_grid::CHUNK_SIZE - 1) * src_width + 0 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_bottom_left_region() {
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t src_chunk_y = safe_mod(src_start_chunk_y + region_height_in_chunks, src_height_in_chunks);
        uint32_t src_chunk_x = safe_mod(src_start_chunk_x - 1, src_width_in_chunks);
        uint32_t src_offset = (src_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_chunk_x * spatial_grid::CHUNK_SIZE);
        uint32_t dst_index = (height - 2) * width + 1;
        uint32_t src_index = 0 * src_width + spatial_grid::CHUNK_SIZE - 1 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_bottom_right_region() {
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t src_chunk_y = safe_mod(src_start_chunk_y + region_height_in_chunks, src_height_in_chunks);
        uint32_t src_chunk_x = safe_mod(src_start_chunk_x + region_width_in_chunks, src_width_in_chunks);
        uint32_t src_offset = (src_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_chunk_x * spatial_grid::CHUNK_SIZE);
        uint32_t dst_index = (height - 2) * width + width - 2;
        uint32_t src_index = 0 * src_width + 0 + src_offset;
        values[dst_index] = src[src_index];
    }

    void ExtendedTextureBuffer::fill_left_region() {
        auto dst = values;
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint16_t src_chunk_x = safe_mod(src_start_chunk_x - 1, src_width_in_chunks);
        uint32_t src_start = (src_start_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_chunk_x * spatial_grid::CHUNK_SIZE);
        for (uint32_t y = HALO_SIZE; y < height - HALO_SIZE; y++) {
            uint32_t src_offset = (y - HALO_SIZE) * src_width + spatial_grid::CHUNK_SIZE - 1 + src_start;
            uint32_t dst_offset = y * width + 1;
            dst[dst_offset] = src[src_offset];
        }
    }

    void ExtendedTextureBuffer::fill_top_region() {
        auto dst = values;
        uint32_t dst_offset = 1 * width + 2;
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint16_t src_chunk_y = safe_mod(src_start_chunk_y - 1, src_height_in_chunks);
        uint32_t region_width = region_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t src_start = (src_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_start_chunk_x * spatial_grid::CHUNK_SIZE);
        uint32_t src_offset = (spatial_grid::CHUNK_SIZE - 1) * src_width + src_start;
        memcpy(dst + dst_offset, src + src_offset, region_width);
    }

    void ExtendedTextureBuffer::fill_right_region() {
        auto dst = values;
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint16_t src_chunk_x = safe_mod(src_start_chunk_x + region_width_in_chunks, src_width_in_chunks);
        uint32_t src_start = (src_start_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_chunk_x * spatial_grid::CHUNK_SIZE);
        for (uint32_t y = HALO_SIZE; y < height - HALO_SIZE; y++) {
            uint32_t src_offset = (y - HALO_SIZE) * src_width + src_start;
            uint32_t dst_offset = y * width + width - 2;
            dst[dst_offset] = src[src_offset];
        }
    }

    void ExtendedTextureBuffer::fill_bottom_region() {
        auto dst = values;
        uint32_t dst_offset = (height - 2) * width + 2;
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint16_t src_chunk_y = safe_mod(src_start_chunk_y + region_height_in_chunks, src_height_in_chunks);
        uint32_t region_width = region_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t src_start = (src_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_start_chunk_x * spatial_grid::CHUNK_SIZE);
        uint32_t src_offset = 0 * src_width + src_start;
        memcpy(dst + dst_offset, src + src_offset, region_width);
    }

    void ExtendedTextureBuffer::fill_center_region() {
        auto dst = values;
        uint32_t src_width = src_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t region_width = region_width_in_chunks * spatial_grid::CHUNK_SIZE;
        uint32_t src_start = (src_start_chunk_y * spatial_grid::CHUNK_SIZE) * src_width + (src_start_chunk_x * spatial_grid::CHUNK_SIZE);
        for (uint32_t y = HALO_SIZE; y < height - HALO_SIZE; y++) {
            uint32_t src_offset = (y - HALO_SIZE) * src_width + src_start;
            uint32_t dst_offset = y * width + HALO_SIZE;
            memcpy(dst + dst_offset, src + src_offset, region_width);
        }
    }
}


