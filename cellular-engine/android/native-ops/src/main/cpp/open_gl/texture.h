#ifndef CELLULARAUTOMATON_TEXTURE_H
#define CELLULARAUTOMATON_TEXTURE_H

#include <GLES3/gl3.h>

namespace open_gl {

    class Texture {
        constexpr static const char TAG = *"Texture";

        GLuint handle;
        GLenum format;

        GLsizei width;
        GLsizei height;

        /*
        static void cpy(const uint8_t* src_buffer, uint32_t src_offset, uint8_t* dst_buffer, uint32_t dst_offset, uint32_t width) {
            uint32_t src = src_offset;
            uint32_t dst = dst_offset;

            for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
                memcpy(dst_buffer + dst, src_buffer + src, CHUNK_SIZE);
                src += CHUNK_SIZE;
                dst += width;
            }
        }
         */

    public:

        explicit Texture(uint32_t width, uint32_t height, GLint internal_format, GLenum format) : width(GLsizei(width)), height(GLsizei(height)), format(format) {
            glGenTextures(1, &handle);
            glBindTexture(GL_TEXTURE_2D, handle);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexImage2D(GL_TEXTURE_2D, 0, internal_format, this->width, this->height, 0, format, GL_UNSIGNED_BYTE, nullptr);
        }

        void bind() const {
            glBindTexture(GL_TEXTURE_2D, handle);
        }

        void write(const uint8_t* src) const {
            /*
            for (uint32_t src_chunk_y = src_start_chunk_x; src_chunk_y < height_in_chunks; src_chunk_y++) {
                for (uint32_t src_chunk_x = src_start_chunk_x; src_chunk_x < width_in_chunks; src_chunk_x++) {
                    uint32_t src_offset = (src_chunk_y * src_width_in_chunks + src_chunk_x) << FLAT_CHUNK_SIZE_LOG2;

                    uint32_t dst_chunk_x = src_chunk_x - src_start_chunk_x;
                    uint32_t dst_chunk_y = src_chunk_y - src_start_chunk_y;

                    uint32_t dst_offset = (dst_chunk_y * CHUNK_SIZE) * width + (dst_chunk_x * CHUNK_SIZE);
                    cpy(src, src_offset, buffer, dst_offset, width);
                }
            }
             */
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL_UNSIGNED_BYTE, src);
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
