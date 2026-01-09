#ifndef CELLULARAUTOMATON_SPATIAL_GRID_H
#define CELLULARAUTOMATON_SPATIAL_GRID_H

#include <cstdint>

namespace spatial_grid {

    constexpr static uint16_t CHUNK_SIZE = 256;
    constexpr static uint32_t FLAT_CHUNK_SIZE = CHUNK_SIZE * CHUNK_SIZE;
    constexpr static uint8_t CHUNK_SIZE_LOG2 = 8;
    constexpr static uint8_t FLAT_CHUNK_SIZE_LOG2 = 16;

    constexpr static uint8_t DEFAULT_DEAD_CELL_STATE = 0;
    constexpr static uint8_t EMPTY_CELL_VALUE = 255;
    constexpr static uint16_t CELL_STATES_NUMBER = 256;

    class SpatialGrid {

        constexpr static char TAG = *"SpatialGrid";

        const uint32_t width_in_chunks;
        const uint32_t height_in_chunks;
        const uint32_t flat_size_in_chunks;

        const uint32_t width;
        const uint32_t height;
        const uint32_t flat_size;

        uint8_t *chunks;
        bool *is_dirty;

    public:
        SpatialGrid(uint32_t width_in_chunks, uint32_t height_in_chunks) :
                width_in_chunks(width_in_chunks), height_in_chunks(height_in_chunks), flat_size_in_chunks(width_in_chunks * height_in_chunks),
                width(width_in_chunks << CHUNK_SIZE_LOG2), height(height_in_chunks << CHUNK_SIZE_LOG2), flat_size(width * height)
        {
            this->chunks = new uint8_t[width * height];
            this->is_dirty = new bool[width_in_chunks * height_in_chunks];
            clear();
        }

        void put(uint32_t x, uint32_t y, uint8_t value);
        void put(uint32_t chunk_x, uint32_t chunk_y, const uint8_t *chunk);
        void replace_with(SpatialGrid *src);
        void merge(SpatialGrid *src);
        void clear();

        [[nodiscard]] uint32_t get_width_in_chunks() const {
            return width_in_chunks;
        }

        [[nodiscard]] uint32_t get_height_in_chunks() const {
            return height_in_chunks;
        }

        [[nodiscard]] uint32_t get_width() const {
            return width;
        }

        [[nodiscard]] uint32_t get_height() const {
            return height;
        }

        [[nodiscard]] uint8_t* get_chunks() const {
            return chunks;
        }


        ~SpatialGrid() {
            delete chunks;
            delete is_dirty;
        }
    };
}

#endif //CELLULARAUTOMATON_SPATIAL_GRID_H
