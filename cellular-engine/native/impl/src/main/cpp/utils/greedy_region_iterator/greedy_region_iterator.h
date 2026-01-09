#ifndef CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H
#define CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H

#include <cmath>
#include <sstream>
#include <optional>
#include <unordered_set>
#include "../../spatial_grid/spatial_grid.h"

namespace utils {

    class GreedyRegionIterator {

        constexpr static uint32_t MAX_REGION_WIDTH_IN_PIXELS = 2048;
        constexpr static uint32_t MAX_REGION_HEIGHT_IN_PIXELS = 2048;
        constexpr static uint32_t MAX_REGION_WIDTH_IN_CHUNKS = MAX_REGION_WIDTH_IN_PIXELS / spatial_grid::CHUNK_SIZE;
        constexpr static uint32_t MAX_REGION_HEIGHT_IN_CHUNKS = MAX_REGION_HEIGHT_IN_PIXELS / spatial_grid::CHUNK_SIZE;

        inline static uint64_t pack(uint32_t x, uint32_t y) {
            return (uint64_t(x) << 32) | y;
        }

        std::unordered_set<uint64_t> visited;

        inline void mark_visited(int32_t start_x, int32_t start_y, int32_t end_x, int32_t end_y) {
            for (int32_t dy = start_y; dy <= end_y; dy++) {
                for (int32_t dx = start_x; dx <= end_x; dx++) {
                    uint64_t key = pack(dx, dy);
                    visited.insert(key);
                }
            }
        }

        int32_t start_x = 0, start_y = 0, end_x = 0, end_y = 0;
        int32_t max_region_width = 0, max_region_height = 0;

    public:

        struct Region {
            const int32_t start_x, start_y, width, height;
            Region(int32_t start_x, int32_t start_y, int32_t width, int32_t height) : start_x(start_x), start_y(start_y), width(width), height(height) { }

            [[nodiscard]] std::string to_string() const {
                std::ostringstream ss;
                ss << "start_x=" << start_x
                   << " start_y=" << start_y
                   << " total_width=" << width
                   << " total_height=" << height;
                return ss.str();
            }
        };

        void begin(int32_t start_x, int32_t start_y, int32_t end_x, int32_t end_y) {
            begin(start_x, start_y, end_x, end_y, MAX_REGION_WIDTH_IN_CHUNKS, MAX_REGION_HEIGHT_IN_CHUNKS);
        }

        void begin(
                int32_t start_x, int32_t start_y, int32_t end_x, int32_t end_y,
                int32_t max_region_width, int32_t max_region_height
        ) {
            int32_t width = end_x - start_x + 1;
            int32_t height = end_y - start_y + 1;
            if (width == 0 || height == 0) return;

            this->start_y = start_y;
            this->start_x = start_x;
            this->end_x = end_x;
            this->end_y = end_y;
            this->max_region_width = std::min(width, max_region_width);
            this->max_region_height = std::min(height, max_region_height);

            visited.clear();
        }

        std::optional<Region> next() {
            for (int32_t y = start_y; y <= end_y; y++) {
                for (int32_t x = start_x; x <= end_x; x++) {
                    uint64_t key = pack(x, y);
                    bool exists = visited.find(key) != visited.end();
                    if (exists) continue;

                    int32_t width = std::min(max_region_width, end_x - x + 1);
                    int32_t height = std::min(max_region_height, end_y - y + 1);

                    mark_visited(x, y, x + width - 1, y + height - 1);

                    return Region(x, y, width, height);
                }
            }

            return std::nullopt;
        }

    };

}

#endif //CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H
