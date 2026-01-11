#ifndef CELLULARAUTOMATON_SPATIAL_OBJECT_ALLOCATOR_H
#define CELLULARAUTOMATON_SPATIAL_OBJECT_ALLOCATOR_H

#include <memory>
#include <cstdint>
#include <functional>
#include <unordered_map>
#include <android/log.h>

namespace utils {

    template <typename T>
    class SpatialObjectAllocator {
        static uint64_t make_key(uint32_t width, uint32_t height) {
            return (uint64_t(width) << 32) | height;
        }

        struct Entry {
            std::unique_ptr<T> t;
            bool in_use = false;
            explicit Entry(std::unique_ptr<T> t, bool in_use): t(std::move(t)), in_use(in_use) { }
        };

        std::unordered_map<uint64_t, std::vector<Entry>> buckets;

    public:

        T* acquire(
                uint32_t width, uint32_t height,
                const std::function<std::unique_ptr<T>(uint64_t id, uint32_t w, uint32_t h)>& creator
        ) {
            auto key = make_key(width, height);
            auto& bucket = buckets[key];

            for (auto& entry : bucket) {
                if (!entry.in_use) {
                    entry.in_use = true;
                    return entry.t.get();
                }
            }

            bucket.emplace_back(creator(key, width, height), true);
            return bucket.back().t.get();
        }

        bool release(T* t) {
            auto key = t->get_id();
            auto it = buckets.find(key);
            if (it == buckets.end()) return false;

            auto& bucket = it->second;
            for (auto& entry : bucket) {
                if (entry.t.get()->get_id() == t->get_id()) {
                    entry.in_use = false;
                    return true;
                }
            }

            return false;
        }

    };
}
#endif //CELLULARAUTOMATON_SPATIAL_OBJECT_ALLOCATOR_H
