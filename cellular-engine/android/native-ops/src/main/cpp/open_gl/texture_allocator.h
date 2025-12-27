#ifndef CELLULARAUTOMATON_TEXTURE_ALLOCATOR_H
#define CELLULARAUTOMATON_TEXTURE_ALLOCATOR_H

#include <GLES3/gl3.h>
#include <unordered_map>
#include <functional>
#include <vector>
#include "texture.h"

namespace open_gl {

    class TextureAllocator {
        using SizeKey = std::pair<uint32_t, uint32_t>;

        struct SizeHash {
            uint64_t operator()(const SizeKey &s) const noexcept {
                return (uint64_t(s.first) << 32) | s.second;
            }
        };

        struct Entry {
            std::unique_ptr<Texture> texture;
            bool in_use = false;
            explicit Entry(std::unique_ptr<Texture> texture, bool in_use): texture(std::move(texture)), in_use(in_use) { }
        };

        std::unordered_map<SizeKey, std::vector<Entry>, SizeHash> buckets;

    public:

        Texture* acquire(
                uint32_t width, uint32_t height,
                const std::function<std::unique_ptr<open_gl::Texture>(uint32_t w, uint32_t h)>& creator
        ) {
            auto key = SizeKey(width, height);
            auto& bucket = buckets[key];

            for (auto& entry : bucket) {
                if (!entry.in_use) {
                    entry.in_use = true;
                    return entry.texture.get();
                }
            }

            bucket.emplace_back(creator(width, height), true);
            return bucket.back().texture.get();
        }

        bool release(Texture* tex) {
            auto key = SizeKey(tex->get_width(), tex->get_height());
            auto it = buckets.find(key);
            if (it == buckets.end()) return false;

            auto& bucket = it->second;
            for (auto& entry : bucket) {
                if (entry.texture.get() == tex) {
                    entry.in_use = false;
                    return true;
                }
            }

            return false;
        }

        ~TextureAllocator() = default;
    };

}

#endif //CELLULARAUTOMATON_TEXTURE_ALLOCATOR_H
