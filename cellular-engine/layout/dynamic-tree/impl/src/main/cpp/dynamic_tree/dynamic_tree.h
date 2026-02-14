#ifndef CELLULARAUTOMATON_DYNAMIC_TREE_H
#define CELLULARAUTOMATON_DYNAMIC_TREE_H

#include "box2d/collision.h"
#include <vector>

namespace layout {

    class DynamicTree {

        inline static constexpr std::string_view TAG = "DynamicTree";

        b2DynamicTree tree;

    public:
        struct Rectangle {
            int x_min, y_min, x_max, y_max;

            Rectangle(int x_min, int y_min, int x_max, int y_max): x_min(x_min), y_min(y_min), x_max(x_max), y_max(y_max) { }

            [[nodiscard]] size_t hash() const {
                size_t result = 1;
                result = 31 * result + std::hash<int>{}(x_min);
                result = 31 * result + std::hash<int>{}(y_min);
                result = 31 * result + std::hash<int>{}(x_max);
                result = 31 * result + std::hash<int>{}(y_max);
                return result;
            }

        };

    private:

        std::vector<jlong> user_data_list;
        std::vector<Rectangle> area_content_list;
        int excluded_proxy_id;

        inline static b2AABB& setBounds(int x_min, int y_min, int x_max, int y_max) {
            b2AABB aabb;
            aabb.lowerBound = (b2Vec2) { static_cast<float>(x_min), static_cast<float>(y_min) };
            aabb.upperBound = (b2Vec2) { static_cast<float>(x_max), static_cast<float>(y_max) };
            return aabb;
        }

        static bool HasCollisionInRegionCallback(int32_t proxy_id, uint64_t user_data, void* context) {
            auto* self = reinterpret_cast<DynamicTree*>(context);
            if (self->excluded_proxy_id == proxy_id) return true;

            self->user_data_list.push_back(static_cast<jlong>(user_data));
            return true;
        }

        static bool UserDataRequestCallback(int32_t proxy_id, uint64_t user_data, void* context) {
            auto* self = reinterpret_cast<DynamicTree*>(context);
            self->user_data_list.push_back(static_cast<jlong>(user_data));
            return true;
        }

        static bool AreaContentCallback(int32_t proxy_id, uint64_t user_data, void* context) {
            auto* self = reinterpret_cast<DynamicTree*>(context);
            auto aabb = b2DynamicTree_GetAABB(&self->tree, proxy_id);
            int x_min = static_cast<int>(aabb.lowerBound.x);
            int y_min = static_cast<int>(aabb.lowerBound.y);
            int x_max = static_cast<int>(aabb.upperBound.x);
            int y_max = static_cast<int>(aabb.upperBound.y);
            self->area_content_list.emplace_back(x_min, y_min, x_max, y_max);
            return true;
        }

    public:

        DynamicTree(): tree(b2DynamicTree_Create()), excluded_proxy_id(-1) { }

        std::vector<jlong> get(int x_min, int y_min, int x_max, int y_max) {
            user_data_list.clear();
            b2AABB aabb = setBounds(x_min, y_min, x_max, y_max);
            b2DynamicTree_Query(&tree, aabb, ~0ULL, UserDataRequestCallback, this);
            return user_data_list;
        }

        bool hasCollisionInRegion(int proxy_id, int x_min, int y_min, int x_max, int y_max) {
            user_data_list.clear();
            this->excluded_proxy_id = proxy_id;
            b2AABB aabb = setBounds(x_min, y_min, x_max, y_max);
            b2DynamicTree_Query(&tree, aabb, ~0ULL, HasCollisionInRegionCallback, this);
            return !user_data_list.empty();
        }

        std::vector<Rectangle> get_area_content(int x_min, int y_min, int x_max, int y_max) {
            area_content_list.clear();
            b2AABB aabb = setBounds(x_min, y_min, x_max, y_max);
            b2DynamicTree_Query(&tree, aabb, ~0ULL, AreaContentCallback, this);
            return area_content_list;
        }

        int insert(uint64_t user_data, int x_min, int y_min, int x_max, int y_max) {
            b2AABB aabb = setBounds(x_min, y_min, x_max, y_max);
            auto proxy_id = b2DynamicTree_CreateProxy(&tree, aabb,1ULL, user_data);
            return proxy_id;
        }

        void move(int32_t proxy_id, int x_min, int y_min, int x_max, int y_max) {
            b2AABB aabb = setBounds(x_min, y_min, x_max, y_max);
            b2DynamicTree_MoveProxy(&tree,proxy_id, aabb);
        }

        void remove(int32_t proxy_id) {
            b2DynamicTree_DestroyProxy(&tree, proxy_id);
        }

        ~DynamicTree() {
            b2DynamicTree_Destroy(&tree);
        }

    };

}

#endif //CELLULARAUTOMATON_DYNAMIC_TREE_H
