#ifndef CELLULARAUTOMATON_TEXTURE_READ_BUFFER_H
#define CELLULARAUTOMATON_TEXTURE_READ_BUFFER_H

#include <GLES3/gl3.h>
#include <stdexcept>

namespace open_gl {

    class TextureReadBuffer {
        GLuint handle = 0;

        const GLsizei width;
        const GLsizei height;
        const GLsizei size;
        const GLenum format;

    public:

        TextureReadBuffer(
                GLsizei width, GLsizei height, GLenum format
        ) : width(width), height(height), size(width * height), format(format) {
            glGenBuffers(1, &handle);
            glBindBuffer(GL_PIXEL_PACK_BUFFER, handle);
            glBufferData(GL_PIXEL_PACK_BUFFER, size, nullptr, GL_STREAM_READ);
        }

        void bind() const {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, handle);
        }

        void unbind() const {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        }

        [[nodiscard]] void* map() const {
            return glMapBufferRange(GL_PIXEL_PACK_BUFFER, 0, size, GL_MAP_READ_BIT);
        }

        void unmap() const {
            glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
        }

        void read() const {
            glReadPixels(0, 0, width, height, format, GL_UNSIGNED_BYTE, nullptr);
        }

        void write() const {
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL_UNSIGNED_BYTE, nullptr);
        }

        [[nodiscard]] GLsizei get_size() const {
            return this->size;
        }

        ~TextureReadBuffer() {
            glDeleteBuffers(1, &handle);
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_READ_BUFFER_H
