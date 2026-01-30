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
        constexpr static std::string_view TAG = "Texture";

        GLuint handle = 0;
        const GLenum format;

        const GLsizei width;
        const GLsizei height;

    public:

        Texture(
                GLsizei width, GLsizei height, GLint internal_format, GLenum format
        ) : width(GLsizei(width)), height(GLsizei(height)), format(format) {
            glGenTextures(1, &handle);
            glBindTexture(GL_TEXTURE_2D, handle);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
            //glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexImage2D(GL_TEXTURE_2D, 0, internal_format, this->width, this->height, 0, format, GL_UNSIGNED_BYTE, nullptr);
        }

        void bind() const {
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, handle);
        }

        void bind(uint32_t index) const {
            glActiveTexture(GL_TEXTURE0 + index);
            glBindTexture(GL_TEXTURE_2D, handle);
        }

        void write(const uint8_t* src) const {
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL_UNSIGNED_BYTE, src);
        }

        void apply_pbo(GLint x_offset, GLint y_offset, GLsizei w, GLsizei h) const {
            if (w > this->width || h > this->height) {
                throw std::runtime_error(
                        "Texture::apply_pbo() failed: provided region size ("
                        + std::to_string(w) + "×" + std::to_string(h) +
                        ") is not in texture dimensions ("
                        + std::to_string(this->width) + "×" + std::to_string(this->height) + ")"
                );
            }

            if (x_offset < 0 || y_offset < 0 ||
                x_offset + w > this->width ||
                y_offset + h > this->height) {
                throw std::runtime_error(
                        "Texture::apply_pbo() failed: region out of bounds\n"
                        "  texture size:   " + std::to_string(this->width) + "×" + std::to_string(this->height) + "\n"
                        "  requested area: [" + std::to_string(x_offset)   + ", " + std::to_string(y_offset) +
                        " → " + std::to_string(x_offset + w) + ", " + std::to_string(y_offset + h) + "]"
                );
            }

            uint32_t offset = y_offset * width + x_offset;
            glTexSubImage2D(GL_TEXTURE_2D, 0, x_offset, y_offset, w, h, format, GL_UNSIGNED_BYTE, (const void*) offset);
        }

        void write(GLint x_offset, GLint y_offset, GLsizei w, GLsizei h, const uint8_t* src) const {
            if (w > this->width || h > this->height) {
                throw std::runtime_error(
                        "Texture::write() failed: provided region size ("
                        + std::to_string(w) + "×" + std::to_string(h) +
                        ") is not in texture dimensions ("
                        + std::to_string(this->width) + "×" + std::to_string(this->height) + ")"
                );
            }

            if (x_offset < 0 || y_offset < 0 ||
                x_offset + w > this->width ||
                y_offset + h > this->height) {
                throw std::runtime_error(
                        "Texture::write() failed: region out of bounds\n"
                        "  texture size:   " + std::to_string(this->width) + "×" + std::to_string(this->height) + "\n"
                        "  requested area: [" + std::to_string(x_offset)   + ", " + std::to_string(y_offset) +
                        " → " + std::to_string(x_offset + w) + ", " + std::to_string(y_offset + h) + "]"
                );
            }
            glTexSubImage2D(GL_TEXTURE_2D, 0, x_offset, y_offset, w, h, format, GL_UNSIGNED_BYTE, src);
        }

        void write(GLint x, GLint y, const uint8_t value) const {
            if (x < 0 || y < 0 || x > this->width || y > this->height) {
                throw std::runtime_error(
                        "Texture::write(pixel) failed: coordinate out of bounds\n"
                        " texture size: " + std::to_string(this->width) + "×" + std::to_string(this->height) + "\n"
                        "  requested:    (" + std::to_string(x) + ", " + std::to_string(y) + ")"
                );
            }
            glTexSubImage2D(GL_TEXTURE_2D, 0, x, y, 1, 1, format, GL_UNSIGNED_BYTE, &value);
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
