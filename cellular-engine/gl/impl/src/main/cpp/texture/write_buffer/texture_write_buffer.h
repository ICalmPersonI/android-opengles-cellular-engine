#ifndef CELLULARAUTOMATON_TEXTURE_WRITE_BUFFER_H
#define CELLULARAUTOMATON_TEXTURE_WRITE_BUFFER_H

#include <GLES3/gl3.h>
#include <android/log.h>
#include <string_view>

namespace open_gl {

    class TextureWriteBuffer {
        inline constexpr static std::string_view TAG = "TextureReadBuffer";

        GLuint handle = 0;

        const GLsizei width;
        const GLsizei height;
        const GLsizei size;
        const GLenum format;

    public:

        TextureWriteBuffer(
                GLsizei width, GLsizei height, GLenum format
        ) : width(width), height(height), size(width * height), format(format) {
            glGenBuffers(1, &handle);
            glBindBuffer(GL_PIXEL_UNPACK_BUFFER, handle);
            glBufferData(GL_PIXEL_UNPACK_BUFFER, size, nullptr, GL_STREAM_READ);
        }

        void bind() const {
            glBindBuffer(GL_PIXEL_UNPACK_BUFFER, handle);
        }

        void unbind() const {
            glBindBuffer(GL_PIXEL_UNPACK_BUFFER, 0);
        }

        void map(uint8_t* src) const {
            void* ptr = glMapBufferRange(GL_PIXEL_UNPACK_BUFFER, 0, size, GL_MAP_WRITE_BIT | GL_MAP_INVALIDATE_BUFFER_BIT);
            if (!ptr) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nUnable to map VRAM buffer.", __FILE__, __LINE__);
                abort();
            }
            memcpy(ptr, src, size);
        }

        void unmap() const {
            glUnmapBuffer(GL_PIXEL_UNPACK_BUFFER);
        }

        void write() const {
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL_UNSIGNED_BYTE, nullptr);
        }

        ~TextureWriteBuffer() {
            glDeleteBuffers(1, &handle);
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_WRITE_BUFFER_H
