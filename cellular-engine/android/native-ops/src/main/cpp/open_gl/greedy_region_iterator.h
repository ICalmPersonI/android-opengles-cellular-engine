#ifndef CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H
#define CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H

#include <vector>
#include <functional>
#include <cmath>
#include "texture.h"
namespace open_gl {

    class GreedyRegionIterator {

        constexpr static uint64_t pack(uint32_t x, uint32_t y) {
            uint64_t ux = x + (1 << 31);
            uint64_t uy = y + (1 << 31);
            return (ux << 32) | (uy & 0xFFFFFFFFL);
        }

        std::vector<uint64_t> visited;

        void mark_visited(uint32_t min_x, uint32_t min_y, uint32_t max_x, uint32_t max_y) {
            for (uint32_t dy = min_y; dy <= max_y; dy++) {
                for (uint32_t dx = min_x; dx <= max_x; dx++) {
                    uint64_t key = pack(dx, dy);
                    visited.push_back(key);
                }
            }
        }

        uint32_t x, y = 0;
        uint32_t max_x, max_y = 0;
        uint32_t max_region_width, max_region_height = 0;

    public:

        struct Region {
            const uint32_t start_x, start_y, width, height;
            const bool isEnd;
            explicit Region(uint32_t start_x, uint32_t start_y, uint32_t width, uint32_t height) : start_x(start_x), start_y(start_y), width(width), height(height), isEnd(false) { }
            explicit Region() : start_x(0), start_y(0), width(0), height(0), isEnd(true) { }
        };

        void begin(
                uint32_t min_x, uint32_t min_y, uint32_t max_x, uint32_t max_y,
                uint32_t max_region_width, uint32_t max_region_height
        ) {
            this->x = min_x;
            this->y = min_y;
            this->max_x = max_x;
            this->max_y = max_y;
            this->max_region_width = std::min(max_x, max_region_width);
            this->max_region_height = std::min(max_y, max_region_height);
            visited.clear();
        }

        Region next() {
            for (; y <= max_y; y++) {
                for (; x <= max_x; x++) {
                    uint64_t key = pack(x, y);
                    bool exists = std::find(visited.begin(), visited.end(), key) != visited.end();
                    if (exists) continue;

                    uint32_t height = std::min(max_y - y + 1, max_region_height);
                    uint32_t width = std::min(max_x - x + 1, max_region_width);

                    mark_visited(x, y, x + width, y + height);

                    return Region(x, y, width, height);
                }
            }

            return Region();
        }

    };

}

#endif //CELLULARAUTOMATON_GREEDY_REGION_ITERATOR_H
