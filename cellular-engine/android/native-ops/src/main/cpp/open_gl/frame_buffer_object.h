#ifndef CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
#define CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H

#include <stdexcept>
#include <GLES3/gl3.h>
#include "texture.h"

namespace open_gl {

    class FrameBufferObject {
        constexpr static const char TAG = *"FrameBufferObject";

        GLuint handle = 0;
        Texture* attached_texture = nullptr;

    public:
        FrameBufferObject() {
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
            auto* src = attached_texture->get_buffer();
            glReadPixels(0, 0, width, height, GL_RED_INTEGER, GL_UNSIGNED_BYTE, src);

            for (uint32_t chunk_y = 0; chunk_y < height_in_chunks; chunk_y++) {
                for (uint32_t chunk_x = 0; chunk_x < width_in_chunks; chunk_x++) {

                    uint32_t dst_chunk_x = dst_start_chunk_x + chunk_x;
                    uint32_t dst_chunk_y = dst_start_chunk_y + chunk_y;

                    uint32_t src_offset = (chunk_y << CHUNK_SIZE_LOG2) * width + (chunk_x << CHUNK_SIZE_LOG2);
                    uint32_t dst_offset = (dst_chunk_y * dst_width_in_chunks + dst_chunk_x) << FLAT_CHUNK_SIZE_LOG2;

                    for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
                        memcpy(dst + dst_offset, src + src_offset, CHUNK_SIZE);
                        src_offset += width;
                        dst_offset += CHUNK_SIZE;
                    }
                }
            }

        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
