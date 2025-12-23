#ifndef CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H
#define CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H

#include <cmath>
#include <sstream>
#include <optional>
#include <unordered_set>

namespace open_gl {

    class GreedyRegionIterator {

        constexpr static uint64_t pack(uint32_t x, uint32_t y) {
            return (uint64_t(x) << 32) | y;
        }

        std::unordered_set<uint64_t> visited;

        void mark_visited(uint32_t start_x, uint32_t start_y, uint32_t end_x, uint32_t end_y) {
            for (uint32_t dy = start_y; dy <= end_y; dy++) {
                for (uint32_t dx = start_x; dx <= end_x; dx++) {
                    uint64_t key = pack(dx, dy);
                    visited.insert(key);
                }
            }
        }

        uint32_t start_x = 0, start_y = 0, end_x = 0, end_y = 0;
        uint32_t max_region_width = 0, max_region_height = 0;

    public:

        struct Region {
            const uint32_t start_x, start_y, width, height;
            explicit Region(uint32_t start_x, uint32_t start_y, uint32_t width, uint32_t height) : start_x(start_x), start_y(start_y), width(width), height(height) { }

            std::string to_string() const {
                std::ostringstream ss;
                ss << "start_x=" << start_x
                   << " start_y=" << start_y
                   << " total_width=" << width
                   << " total_height=" << height;
                return ss.str();
            }
        };

        void begin(
                uint32_t start_x, uint32_t start_y, uint32_t end_x, uint32_t end_y,
                uint32_t max_region_width, uint32_t max_region_height
        ) {
            uint32_t width = end_x - start_x + 1;
            uint32_t height = end_y - start_y + 1;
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
            for (uint32_t y = start_y; y <= end_y; y++) {
                for (uint32_t x = start_x; x <= end_x; x++) {
                    uint64_t key = pack(x, y);
                    bool exists = visited.find(key) != visited.end();
                    if (exists) continue;

                    uint32_t width = std::min(max_region_width, end_x - x + 1);
                    uint32_t height = std::min(max_region_height, end_y - y + 1);

                    mark_visited(x, y, x + width - 1, y + height - 1);

                    return Region(x, y, width, height);
                }
            }

            return std::nullopt;
        }

    };

}

#endif //CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H
