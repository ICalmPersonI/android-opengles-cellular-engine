#ifndef CELLULARAUTOMATON_TEXTURE_POOL_H
#define CELLULARAUTOMATON_TEXTURE_POOL_H

#include <GLES3/gl3.h>
#include <unordered_map>
#include <functional>
#include "texture.h"

namespace open_gl {

    class TexturePool {
        std::unordered_map<GLuint, Texture*> map;

    public:
        GLuint create(std::function<open_gl::Texture*()> creator) {
            auto texture = creator();
            auto handle = texture->get_handle();
            map.emplace(handle, texture);
            return handle;
        }

        Texture* get(GLuint handle) {
            auto it = map.find(handle);
            if (it != map.end()) {
                return it->second;
            }
            return nullptr;
        }

        void release(GLuint handle) {
            auto it = map.find(handle);
            if (it != map.end()) {
                auto value = it->second;
                map.erase(it);
                delete value;
            }
        }

        ~TexturePool() {
            for (auto it = map.begin(); it != map.end();) {
                delete it->second;
                it = map.erase(it);
            }
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_POOL_H
