#include "../shared_constants.h"

#ifndef CELLULARAUTOMATON_EXTENDED_TEXTURE_BUFFER_H
#define CELLULARAUTOMATON_EXTENDED_TEXTURE_BUFFER_H

namespace spatial_grid_processor {

    constexpr uint8_t HALO_SIZE = 2;

    class ExtendedTextureBuffer {

        const uint64_t id;

        const uint32_t initial_width;
        const uint32_t initial_height;

        const uint32_t width;
        const uint32_t height;

        uint8_t* values;

        const uint8_t* src = nullptr;
        int src_start_chunk_x = 0, src_start_chunk_y = 0;
        uint16_t src_width_in_chunks = 0, src_height_in_chunks = 0;
        uint16_t region_width_in_chunks = 0, region_height_in_chunks = 0;

    public:

        ExtendedTextureBuffer(
                uint64_t id, uint32_t width, uint32_t height
        ) : id(id), initial_width(width), initial_height(height),
            width(width + 2 * HALO_SIZE), height(height + 2 * HALO_SIZE) {
            this->values = new uint8_t[this->width * this->height];
        }

        void begin(
                const uint8_t* src,
                int src_start_chunk_x, int src_start_chunk_y,
                uint16_t src_width_in_chunks, uint16_t src_height_in_chunks,
                uint16_t region_width_in_chunks, uint16_t region_height_in_chunks
        ) {
            this->src = src;
            this->src_start_chunk_x = src_start_chunk_x;
            this->src_start_chunk_y = src_start_chunk_y;
            this->src_width_in_chunks = src_width_in_chunks;
            this->src_height_in_chunks = src_height_in_chunks;
            this->region_width_in_chunks = region_width_in_chunks;
            this->region_height_in_chunks = region_height_in_chunks;
        }

        void fill_top_left_region();
        void fill_top_right_region();
        void fill_bottom_left_region();
        void fill_bottom_right_region();
        void fill_left_region();
        void fill_top_region();
        void fill_right_region();
        void fill_bottom_region();
        void fill_center_region();

        [[nodiscard]] uint64_t get_id() const {
            return id;
        }

        [[nodiscard]] uint32_t get_initial_width() const {
            return initial_width;
        }

        [[nodiscard]] uint32_t get_initial_height() const {
            return initial_height;
        }

        [[nodiscard]] uint32_t get_width() const {
            return width;
        }

        [[nodiscard]] uint32_t get_height() const {
            return height;
        }

        [[nodiscard]] uint8_t* get_values() const {
            return values;
        }

        ~ExtendedTextureBuffer() {
            delete values;
        }
    };
}

#endif //CELLULARAUTOMATON_EXTENDED_TEXTURE_BUFFER_H
