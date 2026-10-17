#ifndef CELLULARAUTOMATON_TEXTURE_READ_BUFFER_H
#define CELLULARAUTOMATON_TEXTURE_READ_BUFFER_H

#include <GLES3/gl3.h>
#include <android/log.h>
#include <string_view>
#include <jni.h>

namespace open_gl {

    class TextureReadBuffer {
        inline constexpr static std::string_view TAG = "TextureReadBuffer";

        GLuint handle = 0;

        const GLsizei buffer_size;
        const GLenum format;

        uint8_t* ptr = nullptr;

    public:

        TextureReadBuffer(
                GLsizei size, GLenum format
        ) : buffer_size(size), format(format) {
            glGenBuffers(1, &handle);
            glBindBuffer(GL_PIXEL_PACK_BUFFER, handle);
            glBufferData(GL_PIXEL_PACK_BUFFER, buffer_size, nullptr, GL_STATIC_READ);
        }

        void bind() const {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, handle);
        }

        void unbind() const {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        }

        void map(GLsizei size) {
            if (size > buffer_size) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "%s:%d\nRequested mapping size exceeds buffer capacity. Requested: %d, Capacity: %d", __FILE__, __LINE__, size, buffer_size);
                abort();
            }

            this->ptr = static_cast<uint8_t*>(glMapBufferRange(GL_PIXEL_PACK_BUFFER, 0, size, GL_MAP_READ_BIT));

            if (!ptr) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nFailed to map pixel pack buffer for reading. glMapBufferRange returned nullptr.", __FILE__, __LINE__);
                abort();
            }
        }

        uint8_t* get_ptr() {
            if (ptr == nullptr) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nAttempted to access buffer data before mapping the buffer.",__FILE__, __LINE__);
                abort();
            }
            return ptr;
        }

        void unmap() {
            GLboolean result = glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
            ptr = nullptr;

            if (result != GL_TRUE) {
                __android_log_print(ANDROID_LOG_ERROR,TAG.data(),"%s:%d\nFailed to unmap pixel pack buffer. Buffer contents are invalid.",__FILE__, __LINE__);
                abort();
            }
        }

        void append(GLint x_offset, GLint y_offset, GLsizei height, GLsizei width, intptr_t offset) const {
            glReadPixels(x_offset, y_offset, width, height, format, GL_UNSIGNED_BYTE, reinterpret_cast<void*>(offset));
        }

        [[nodiscard]] GLsizei get_buffer_size() const {
            return this->buffer_size;
        }

        ~TextureReadBuffer() {
            glDeleteBuffers(1, &handle);
        }
    };
}

#endif //CELLULARAUTOMATON_TEXTURE_READ_BUFFER_H
