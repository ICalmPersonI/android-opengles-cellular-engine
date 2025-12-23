#ifndef CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
#define CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H

#include <stdexcept>
#include <GLES3/gl3.h>
#include "texture.h"

namespace open_gl {

    class FrameBufferObject {
        constexpr static const char TAG = *"FrameBufferObject";

        GLuint handle;
        Texture* attached_texture;

        static void cpy(const uint8_t* src_buffer, uint32_t src_offset, uint8_t* dst_buffer, uint32_t dst_offset, uint32_t width) {
            uint32_t src = src_offset;
            uint32_t dst = dst_offset;

            for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
                memcpy(dst_buffer + dst, src_buffer + src, CHUNK_SIZE);
                src += width;
                dst += CHUNK_SIZE;
            }
        }

    public:
        explicit FrameBufferObject() {
            glGenFramebuffers(1, &handle);
            bind();
        }

        void bind() const {
            glBindFramebuffer(GL_FRAMEBUFFER, handle);
        }

        void attachTexture(Texture* texture_ptr) {
            this->attached_texture = texture_ptr;
            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, attached_texture->get_handle(), 0);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                throw std::runtime_error("Texture has not been attached!");
            }
        }

        void read(
                uint8_t* dst, uint32_t dst_start_chunk_x, uint32_t dst_start_chunk_y, uint32_t dst_width_in_chunks,
                uint32_t width_in_chunks, uint32_t height_in_chunks
        ) const {
            GLsizei width = attached_texture->get_width();
            GLsizei height = attached_texture->get_height();
            auto* attached_texture_buffer = attached_texture->get_buffer();
            glReadPixels(0, 0, width, height, GL_RED_INTEGER, GL_UNSIGNED_BYTE, attached_texture_buffer);

            for (uint32_t chunk_y = 0; chunk_y < height_in_chunks; chunk_y++) {
                for (uint32_t chunk_x = 0; chunk_x < width_in_chunks; chunk_x++) {

                    uint32_t dst_chunk_x = dst_start_chunk_x + chunk_x;
                    uint32_t dst_chunk_y = dst_start_chunk_y + chunk_y;

                    uint32_t src_offset = (chunk_y * CHUNK_SIZE) * width + (chunk_x * CHUNK_SIZE);
                    uint32_t dst_offset = (dst_chunk_y * dst_width_in_chunks + dst_chunk_x) << FLAT_CHUNK_SIZE_LOG2;

                    cpy(attached_texture_buffer, src_offset, dst, dst_offset, width);
                }
            }

        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
