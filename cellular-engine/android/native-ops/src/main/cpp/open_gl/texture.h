#ifndef CELLULARAUTOMATON_TEXTURE_H
#define CELLULARAUTOMATON_TEXTURE_H

#include <GLES3/gl3.h>
#include "glm/ext/matrix_clip_space.hpp"
#include "glm/ext/matrix_float4x4.hpp"

namespace open_gl {

    class Texture {
        constexpr static const char TAG = *"Texture";

        const uint64_t id;

        GLuint handle = 0;
        const GLenum format;

        const GLsizei width;
        const GLsizei height;

    public:

        Texture(uint64_t id, uint32_t width, uint32_t height, GLint internal_format, GLenum format) : id(id), width(GLsizei(width)), height(GLsizei(height)), format(format) {
            glGenTextures(1, &handle);
            glBindTexture(GL_TEXTURE_2D, handle);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            //glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexImage2D(GL_TEXTURE_2D, 0, internal_format, this->width, this->height, 0, format, GL_UNSIGNED_BYTE, nullptr);
        }

        void bind() const {
            glBindTexture(GL_TEXTURE_2D, handle);
        }

        void write(const uint8_t* src) const {
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL_UNSIGNED_BYTE, src);
        }

        void read(uint8_t* src) const {
            glReadPixels(0, 0, width, height, format, GL_UNSIGNED_BYTE, src);
        }

        [[nodiscard]] uint64_t get_id() const {
            return id;
        }

        [[nodiscard]] GLuint get_handle() const {
            return handle;
        }

        [[nodiscard]] GLsizei get_width() const {
            return width;
        }

        [[nodiscard]] GLsizei get_height() const {
            return height;
        }

        ~Texture() {
            glDeleteTextures(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_TEXTURE_H
