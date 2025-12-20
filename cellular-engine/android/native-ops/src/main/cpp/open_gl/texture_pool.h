#ifndef CELLULARAUTOMATON_TEXTURE_POOL_H
#define CELLULARAUTOMATON_TEXTURE_POOL_H

#include <GLES3/gl3.h>
#include <unordered_map>
#include <functional>
#include "texture.h"

namespace open_gl {

    class TexturePool {
        struct Size {
            uint32_t width;
            uint32_t height;

            explicit Size(uint32_t width, uint32_t height): width(width), height(height) { }
            explicit Size(const Texture& texture): width(texture.get_width()), height(texture.get_height()) { }

            bool operator==(const Size& other) const {
                return width == other.width && height == other.height;
            }
        };

        struct SizeHash {
            std::size_t operator()(const Size& s) const noexcept {
                return std::hash<uint32_t>{}(s.width) ^ (std::hash<uint32_t>{}(s.height) << 1);
            }
        };

        std::unordered_map<GLuint, Texture*> by_handle;
        std::unordered_map<Size, Texture*, SizeHash> by_size;

    public:
        GLuint create(std::function<open_gl::Texture*()> creator) {
            auto texture = creator();
            auto handle = texture->get_handle();
            by_handle.emplace(handle, texture);
            by_size.emplace(Size(*texture), texture);
            return handle;
        }

        Texture* get(GLuint handle) {
            auto it = by_handle.find(handle);
            if (it != by_handle.end()) {
                return it->second;
            }
            return nullptr;
        }

        Texture* computeIfAbsent(GLuint handle, std::function<open_gl::Texture*()> creator) {
            auto res = get(handle);
            if (res != nullptr) return res;
            return by_handle[create(creator)];
        }

        Texture* get(uint32_t width, uint32_t height) {
            Size key = Size(width, height);
            auto it = by_size.find(key);
            if (it != by_size.end()) {
                return it->second;
            }
            return nullptr;
        }

        Texture* computeIfAbsent(uint32_t width, uint32_t height, std::function<open_gl::Texture*()> creator) {
            auto res = get(width, height);
            if (res != nullptr) return res;
            return by_handle[create(creator)];
        }

        void release(GLuint handle) {
            auto it = by_handle.find(handle);
            if (it != by_handle.end()) {
                auto texture = it->second;

                by_handle.erase(it);
                by_size.erase(Size(*texture));

                delete texture;
            }
        }

        ~TexturePool() {
            by_size.clear();
            for (auto it = by_handle.begin(); it != by_handle.end();) {
                delete it->second;
                it = by_handle.erase(it);
            }
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_POOL_H
