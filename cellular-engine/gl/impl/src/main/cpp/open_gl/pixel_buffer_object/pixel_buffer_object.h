#ifndef CELLULARAUTOMATON_PIXEL_BUFFER_OBJECT_H
#define CELLULARAUTOMATON_PIXEL_BUFFER_OBJECT_H

#include <GLES3/gl3.h>
#include <stdexcept>
#include "../open_gl_context/open_gl_context.h"

namespace open_gl {

    class PixelBufferObject {
        GLuint handle = 0;

        const uint64_t id;

        const GLsizei width;
        const GLsizei height;
        const GLsizei length;
        const GLenum format;

    public:

        PixelBufferObject(
                uint64_t id, GLsizei width, GLsizei height, GLenum format
        ) : id(id), width(width), height(height), length(width * height * sizeof(uint8_t)), format(format) {
            glGenBuffers(1, &handle);
            glBindBuffer(GL_PIXEL_PACK_BUFFER, handle);
            glBufferData(GL_PIXEL_PACK_BUFFER, length, nullptr, GL_STREAM_READ);
        }

        void bind() const {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, handle);
        }

        [[nodiscard]] const uint8_t* read() const {
            glReadPixels(0, 0, width, height, format, GL_UNSIGNED_BYTE, 0);

            GLsync fence = glFenceSync(GL_SYNC_GPU_COMMANDS_COMPLETE, 0);
            GLenum waitReturn = glClientWaitSync(fence, GL_SYNC_FLUSH_COMMANDS_BIT, GL_TIMEOUT_IGNORED);
            if (waitReturn != GL_ALREADY_SIGNALED && waitReturn != GL_CONDITION_SATISFIED) {
                throw std::runtime_error("PBO data not ready in time.");
            }

            void * ptr = glMapBufferRange(GL_PIXEL_PACK_BUFFER,0, length,GL_MAP_READ_BIT);

            glDeleteSync(fence);
            if (!ptr) {
                GLenum err = glGetError();
                throw std::runtime_error("Unable to map PBO: " + std::string(OpenGlContext::glErrorToString(err)));
            }

            return static_cast<uint8_t*>(ptr);
        }

        void unmap() const {
            glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
        }

        [[nodiscard]] uint64_t get_id() const {
            return id;
        }

        [[nodiscard]] GLuint get_handle() const {
            return handle;
        }

        [[nodiscard]] uint32_t get_width() const {
            return width;
        }

        [[nodiscard]] uint32_t get_height() const {
            return height;
        }

        ~PixelBufferObject() {
            glDeleteBuffers(1, &handle);
        }
    };
}

#endif //CELLULARAUTOMATON_PIXEL_BUFFER_OBJECT_H
