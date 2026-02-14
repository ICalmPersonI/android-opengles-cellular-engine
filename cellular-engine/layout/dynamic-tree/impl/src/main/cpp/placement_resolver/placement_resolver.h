#ifndef CELLULARAUTOMATON_PLACEMENT_RESOLVER_H
#define CELLULARAUTOMATON_PLACEMENT_RESOLVER_H

#include <vector>
#include <deque>
#include <unordered_set>
#include <cassert>
#include "android/log.h"
#include "../dynamic_tree/dynamic_tree.h"
#include "../utils/utils.cpp"

namespace layout {

    class PlacementResolver {

        inline static constexpr std::string_view TAG = "PlacementResolver";

        std::deque<layout::DynamicTree::Rectangle> deque;
        std::unordered_set<size_t> visited;

        inline static bool check_coordinate_overflow(long long x_min, long long y_min, long long x_max, long long y_max, long long height, long long width) {
            if (x_min < INT_MIN + width + 1 || y_min < INT_MIN + height + 1 || x_max > INT_MAX - width - 1 || y_max > INT_MAX - height - 1) {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Coordinates overflow int range.");
                return true;
            }
            return false;
        }

    public:

        std::vector<int> resolve(layout::DynamicTree& tree, int x_min, int y_min, int x_max, int y_max) {
            int width = x_max - x_min + 1;
            int height = y_max - y_min + 1;

            assert(width > 0 && height > 0 && "Width and height should be greater than 0");

            deque.clear();
            visited.clear();

            deque.emplace_back(x_min, y_min, x_max, y_max);

            while (!deque.empty()) {
                auto size = deque.size();
                for (int i = 0; i < size; i++) {
                    auto top = deque.front();
                    deque.pop_front();

                    if (check_coordinate_overflow(
                       static_cast<long long>(top.x_min),
                       static_cast<long long>(top.y_min),
                       static_cast<long long>(top.x_max),
                       static_cast<long long>(top.y_max),
                       static_cast<long long>(width),
                       static_cast<long long>(height)
                    )) {
                        __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Coordinates overflow int range.");
                        return { };
                    }

                    auto hash = top.hash();
                    if (visited.find(hash) != visited.end()) continue;
                    visited.emplace(hash);

                    auto area= tree.get_area_content(top.x_min, top.y_min, top.x_max, top.y_max);
                    if (area.empty()) {
                        return { top.x_min, top.y_min, top.x_max, top.y_max };
                    } else {
                        for (auto& rect : area) {
                            deque.emplace_back(rect.x_min - width, top.y_min, rect.x_min - 1, top.y_max);
                            deque.emplace_back(top.x_min, rect.y_max + 1, top.x_max, rect.y_max + height);
                            deque.emplace_back(rect.x_max + 1, top.y_min, rect.x_max + width, top.y_max);
                            deque.emplace_back(top.x_min, rect.y_min - height, top.x_max, rect.y_min - 1);
                        }
                    }

                }
            }

            return { };
        }

    };
}

#endif //CELLULARAUTOMATON_PLACEMENT_RESOLVER_H
