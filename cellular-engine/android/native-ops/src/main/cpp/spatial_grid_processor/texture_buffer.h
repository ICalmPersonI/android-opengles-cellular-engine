#ifndef CELLULARAUTOMATON_TEXTURE_BUFFER_H
#define CELLULARAUTOMATON_TEXTURE_BUFFER_H

#include <cstdint>

namespace spatial_grid_processor {

    class TextureBuffer {

        const uint64_t id;

        const uint32_t width;
        const uint32_t height;

        uint8_t* values = nullptr;

    public:

        TextureBuffer(uint64_t id, uint32_t width, uint32_t height): id(id), width(width), height(height) {
            this->values = new uint8_t[width * height];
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

        ~TextureBuffer() {
            delete values;
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_BUFFER_H
