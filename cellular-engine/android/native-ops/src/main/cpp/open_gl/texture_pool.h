#ifndef CELLULARAUTOMATON_TEXTURE_POOL_H
#define CELLULARAUTOMATON_TEXTURE_POOL_H

#include <GLES3/gl3.h>
#include <unordered_map>
#include <functional>
#include <vector>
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
        std::unordered_map<Size, std::vector<Texture*>, SizeHash> by_size;

    public:
        GLuint create(const std::function<open_gl::Texture*()>& creator) {
            auto texture = creator();
            auto handle = texture->get_handle();
            auto result = by_handle.emplace(handle, texture);
            if (result.second) {
                Size key = Size(texture->get_width(), texture->get_height());
                by_size[key].push_back(texture);
            }
            return handle;
        }

        Texture* get(GLuint handle) {
            auto it = by_handle.find(handle);
            if (it != by_handle.end()) {
                return it->second;
            }
            return nullptr;
        }

        Texture* computeIfAbsent(GLuint handle, const std::function<open_gl::Texture*()>& creator) {
            auto res = get(handle);
            if (res != nullptr) return res;
            return by_handle[create(creator)];
        }

        Texture* get(uint32_t width, uint32_t height, const std::vector<GLuint>& except) {
            Size key = Size(width, height);
            auto map_it = by_size.find(key);
            if (map_it != by_size.end()) {
                auto vec_it = std::find_if(
                        map_it->second.begin(), map_it->second.end(),
                        [except](Texture* txt) {
                            return std::find(except.begin(), except.end(), txt->get_handle()) == except.end();
                        }
                );
                return vec_it != map_it->second.end() ? *vec_it : nullptr;
            }
            return nullptr;
        }

        Texture* computeIfAbsent(uint32_t width, uint32_t height, const std::vector<GLuint>& except, const std::function<open_gl::Texture*()>& creator) {
            auto res = get(width, height, except);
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
            for (auto it = by_size.begin(); it != by_size.end();) {
                it->second.clear();
                it = by_size.erase(it);
            }

            for (auto it = by_handle.begin(); it != by_handle.end();) {
                delete it->second;
                it = by_handle.erase(it);
            }
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_POOL_H
