#ifndef CELLULARAUTOMATON_TEXTURE_WRITE_BUFFER_H
#define CELLULARAUTOMATON_TEXTURE_WRITE_BUFFER_H

#include <GLES3/gl3.h>
#include <android/log.h>
#include <string_view>

namespace open_gl {

    class TextureWriteBuffer {
        inline constexpr static std::string_view TAG = "TextureReadBuffer";

        GLuint handle = 0;

        const GLsizei buffer_size;
        const GLenum format;

        uint8_t* ptr = nullptr;

    public:

        TextureWriteBuffer(
                GLsizei size, GLenum format
        ) : buffer_size(size), format(format) {
            glGenBuffers(1, &handle);
            glBindBuffer(GL_PIXEL_UNPACK_BUFFER, handle);
            glBufferData(GL_PIXEL_UNPACK_BUFFER, buffer_size, nullptr, GL_STATIC_DRAW);
        }

        void bind() const {
            glBindBuffer(GL_PIXEL_UNPACK_BUFFER, handle);
        }

        void unbind() const {
            glBindBuffer(GL_PIXEL_UNPACK_BUFFER, 0);
        }

        void map(GLsizei size) {
            if (size > buffer_size) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "%s:%d\nRequested mapping size exceeds buffer capacity. Requested: %d, Capacity: %d", __FILE__, __LINE__, size, buffer_size);
                abort();
            }

            this->ptr = static_cast<uint8_t*>(glMapBufferRange(GL_PIXEL_UNPACK_BUFFER, 0, size, GL_MAP_WRITE_BIT | GL_MAP_INVALIDATE_RANGE_BIT));

            if (!ptr) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nFailed to map pixel unpack buffer for writing. glMapBufferRange returned nullptr.", __FILE__, __LINE__);
                abort();
            }
        }

        void append(size_t offset, size_t len, uint8_t* src) {
            if (ptr == nullptr) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nAttempted to write data to an unmapped pixel unpack buffer.", __FILE__, __LINE__);
                abort();
            }

            if (offset < 0 || len < 0 || offset > static_cast<size_t>(buffer_size) || len > static_cast<size_t>(buffer_size) - offset) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nWrite range exceeds buffer capacity. Offset: %zu, Length: %zu, Capacity: %zu", __FILE__, __LINE__, offset, len, static_cast<size_t>(buffer_size));
                abort();
            }

            if (src == nullptr && len > 0) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nSource pointer is null for a non-empty buffer write. Length: %zu", __FILE__, __LINE__, len);
                abort();
            }

            memcpy(ptr + offset, src, len);
        }

        void unmap() {
            GLboolean result = glUnmapBuffer(GL_PIXEL_UNPACK_BUFFER);
            ptr = nullptr;

            if (result != GL_TRUE) {
                __android_log_print(ANDROID_LOG_ERROR,TAG.data(),"%s:%d\nFailed to unmap pixel unpack buffer. Buffer contents are invalid.", __FILE__, __LINE__);
                abort();
            }
        }

        void write(GLint x, GLint y, GLsizei height, GLsizei width, intptr_t offset) const {
            glTexSubImage2D(GL_TEXTURE_2D, 0, x, y, width, height, format, GL_UNSIGNED_BYTE, reinterpret_cast<void*>(offset));
        }

        ~TextureWriteBuffer() {
            glDeleteBuffers(1, &handle);
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_WRITE_BUFFER_H
