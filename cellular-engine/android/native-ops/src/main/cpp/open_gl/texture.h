#ifndef CELLULARAUTOMATON_TEXTURE_H
#define CELLULARAUTOMATON_TEXTURE_H

#include <GLES3/gl3.h>

namespace open_gl {

    class Texture {
        constexpr static const char TAG = *"Texture";

        GLuint handle;
        GLenum format;

        GLsizei size;
    public:

        explicit Texture(GLsizei size, GLint internal_format, GLenum format) : size(size), format(format) {
            glGenTextures(1, &handle);
            glBindTexture(GL_TEXTURE_2D, handle);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexImage2D(GL_TEXTURE_2D, 0, internal_format, size, size, 0, format, GL_UNSIGNED_BYTE, nullptr);
        }

        void bind() const {
            glBindTexture(GL_TEXTURE_2D, handle);
        }

        void fill(const uint8_t* src) const {
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, size, size, format, GL_UNSIGNED_BYTE, src);
        }

        [[nodiscard]] GLuint get_handle() const {
            return handle;
        }

        [[nodiscard]] GLsizei get_size() const {
            return size;
        }

        ~Texture() {
            glDeleteTextures(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_TEXTURE_H
