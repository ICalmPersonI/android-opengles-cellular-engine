
#include "../../spatial_grid/spatial_grid.h"
#include <cstdint>
#include <cstring>

class ColorIndicesTextureBuffer {

    const uint64_t id;

    const uint32_t width;
    const uint32_t height;

    uint8_t* values = nullptr;

public:
    ColorIndicesTextureBuffer(uint64_t id, uint32_t width, uint32_t height) : id(id), width(width), height(height) {
        this->values = new uint8_t[width * height];
    }

    inline void write(
            uint8_t* src_buffer, uint32_t src_start_chunk_y, uint32_t src_start_chunk_x, uint32_t src_width,
            uint8_t stride
    ) {
        auto dst_buffer= values;

        uint32_t start_x = src_start_chunk_x * spatial_grid::CHUNK_SIZE;
        uint32_t start_y = src_start_chunk_y * spatial_grid::CHUNK_SIZE;
        uint32_t src_start_offset = start_y * src_width + start_x;

        uint32_t dst_width = width;
        uint32_t dst_height = height;

        if (stride == 1) {
            for (uint32_t y = 0; y < dst_height; y++) {
                uint32_t src_offset = y * src_width + src_start_offset;
                uint32_t dst_offset = y * dst_width;
                memcpy(dst_buffer + dst_offset, src_buffer + src_offset, dst_width);
            }
        } else {
            for (uint32_t y = 0, dy = 0; dy < dst_height; y += stride, dy++) {
                uint32_t src_offset = y * src_width + src_start_offset;
                uint32_t dst_offset = dy * dst_width;
                for (uint32_t x = 0, dx = 0; dx < dst_width; x += stride, dx++) {
                    dst_buffer[dst_offset + dx] = src_buffer[src_offset + x];
                }
            }
        }
    }

    [[nodiscard]] uint64_t get_id() const {
        return id;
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

    ~ColorIndicesTextureBuffer() {
        delete values;
    }
};
