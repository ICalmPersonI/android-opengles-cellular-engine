#ifndef CELLULARAUTOMATON_TEXTURE_H
#define CELLULARAUTOMATON_TEXTURE_H

#include <GLES3/gl3.h>
#include <GLES3/gl31.h>
#include <GLES3/gl32.h>
#include <android/log.h>
#include <stdexcept>
#include <string>


namespace open_gl {

    class Texture {
        constexpr static const char TAG = *"Texture";

        const uint64_t id;

        GLuint handle = 0;
        const GLenum format;

        const GLsizei width;
        const GLsizei height;

    public:

        Texture(
                uint64_t id, GLsizei width, GLsizei height, GLint internal_format, GLenum format
        ) : id(id), width(GLsizei(width)), height(GLsizei(height)), format(format) {
            glGenTextures(1, &handle);
            glBindTexture(GL_TEXTURE_2D, handle);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexImage2D(GL_TEXTURE_2D, 0, internal_format, this->width, this->height, 0, format, GL_UNSIGNED_BYTE, nullptr);
        }

        inline void bind() const {
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, handle);
        }

        inline void bind(uint32_t index) const {
            glActiveTexture(GL_TEXTURE0 + index);
            glBindTexture(GL_TEXTURE_2D, handle);
        }

        void write(const uint8_t* src) const {
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL_UNSIGNED_BYTE, src);
        }

        void write(GLint x_offset, GLint y_offset, GLsizei width, GLsizei height, const uint8_t* src) const {
            if (width != this->width || height != this->height) {
                throw std::runtime_error(
                        "Texture::write() failed: provided region size ("
                        + std::to_string(width) + "×" + std::to_string(height) +
                        ") does not match texture dimensions ("
                        + std::to_string(this->width) + "×" + std::to_string(this->height) + ")"
                );
            }

            if (x_offset < 0 || y_offset < 0 ||
                x_offset + width  > this->width ||
                y_offset + height > this->height) {
                throw std::runtime_error(
                        "Texture::write() failed: region out of bounds\n"
                        "  texture size:   " + std::to_string(this->width) + "×" + std::to_string(this->height) + "\n"
                                                                                                                  "  requested area: [" + std::to_string(x_offset)   + ", " + std::to_string(y_offset) +
                        " → " + std::to_string(x_offset + width) + ", " + std::to_string(y_offset + height) + "]"
                );
            }
            glTexSubImage2D(GL_TEXTURE_2D, 0, x_offset, y_offset, width, height, format, GL_UNSIGNED_BYTE, src);
        }

        void write(GLint x, GLint y, uint8_t value) const {
            if (x < 0 || y < 0 || x >= this->width || y >= this->height) {
                throw std::runtime_error(
                        "Texture::write(pixel) failed: coordinate out of bounds\n"
                        "  texture size: " + std::to_string(this->width) + "×" + std::to_string(this->height) + "\n"
                                                                                                                "  requested:    (" + std::to_string(x) + ", " + std::to_string(y) + ")"
                );
            }
            glTexSubImage2D(GL_TEXTURE_2D, 0, x, y, 1, 1, format, GL_UNSIGNED_BYTE, &value);
        }


        void copy(Texture* dst) const {
            if (width != dst->get_width() || height != dst->get_height()) {
                throw std::runtime_error("Textures must be equal.");
            }
            glCopyImageSubData(
                    handle, GL_TEXTURE_2D, 0, 0, 0, 0,
                    dst->get_handle(), GL_TEXTURE_2D, 0, 0, 0, 0,
                    width, height, 1
            );
        }

        void clear(uint8_t value) const {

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

        [[nodiscard]] GLenum get_format() const {
            return format;
        }

        ~Texture() {
            glDeleteTextures(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_TEXTURE_H
