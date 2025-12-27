#ifndef CELLULARAUTOMATON_EXTENDED_TEXTURE_BUFFER_ALLOCATOR_H
#define CELLULARAUTOMATON_EXTENDED_TEXTURE_BUFFER_ALLOCATOR_H

#include <memory>
#include <unordered_map>
#include <utility>
#include "extended_texture_buffer_chunk.h"
namespace spatial_grid_processor {

    class ExtendedTextureBufferAllocator {

        static uint64_t make_key(uint32_t width, uint32_t height) {
            return (uint64_t(width) << 32) | height;
        }

        struct Entry {
            std::unique_ptr<ExtendedTextureBuffer> buffer;
            bool in_use = false;
            explicit Entry(std::unique_ptr<ExtendedTextureBuffer> buffer, bool in_use): buffer(std::move(buffer)), in_use(in_use) { }
        };

        std::unordered_map<uint64_t, std::vector<Entry>> buckets;

    public:

        ExtendedTextureBuffer* acquire(uint32_t width, uint32_t height) {
            auto key = make_key(width, height);
            auto& bucket = buckets[key];

            for (auto& entry : bucket) {
                if (!entry.in_use) {
                    entry.in_use = true;
                    return entry.buffer.get();
                }
            }

            bucket.emplace_back(std::make_unique<ExtendedTextureBuffer>(key, width, height), true);
            return bucket.back().buffer.get();
        }

        bool release(ExtendedTextureBuffer* buffer) {
            auto key = buffer->get_id();
            auto it = buckets.find(key);
            if (it == buckets.end()) return false;

            auto& bucket = it->second;
            for (auto& entry : bucket) {
                if (entry.buffer.get() == buffer) {
                    entry.in_use = false;
                    return true;
                }
            }

            return false;
        }

        ~ExtendedTextureBufferAllocator() = default;
    };
}

#endif //CELLULARAUTOMATON_EXTENDED_TEXTURE_BUFFER_ALLOCATOR_H
