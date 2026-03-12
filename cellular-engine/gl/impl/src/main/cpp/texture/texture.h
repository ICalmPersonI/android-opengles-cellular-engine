#ifndef CELLULARAUTOMATON_TEXTURE_H
#define CELLULARAUTOMATON_TEXTURE_H

#include <GLES3/gl3.h>
#include <android/log.h>
#include <string_view>


namespace open_gl {

    class Texture {
        inline constexpr static std::string_view TAG = "Texture";

        GLuint handle = 0;
        const GLenum format;

        const GLsizei width;
        const GLsizei height;

    public:

        Texture(
                GLsizei width, GLsizei height, GLint internal_format, GLenum format
        ) : width(GLsizei(width)), height(GLsizei(height)), format(format) {

            GLint max_texture_size = 0;
            glGetIntegerv(GL_MAX_TEXTURE_SIZE, &max_texture_size);
            if (width > max_texture_size || height > max_texture_size) {
                __android_log_print(
                        ANDROID_LOG_ERROR,
                        TAG.data(),
                        "%s:%d\nCannot initialize texture: width or height is greater than MAX_TEXTURE_SIZE (%d).",
                        __FILE__, __LINE__,
                        max_texture_size
                );
                abort();
            }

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

        void assert_bounds(GLint x_offset, GLint y_offset, GLsizei w, GLsizei h) const {
            if (w > this->width || h > this->height) {
                __android_log_print(
                        ANDROID_LOG_ERROR,
                        TAG.data(),
                        "%s:%d\nError: Provided region size (%d×%d) exceeds texture dimensions (%d×%d).",
                        __FILE__, __LINE__,
                        w, h, this->width, this->height
                );
                abort();
            }

            if (x_offset < 0 || y_offset < 0 || x_offset + w > this->width || y_offset + h > this->height) {
                __android_log_print(
                        ANDROID_LOG_ERROR,
                        TAG.data(),
                        "%s:%d\nError: Region out of bounds.\nTexture size: [%d×%d]\nRequested area: [%d,%d] → [%d,%d]",
                        __FILE__, __LINE__,
                        this->width, this->height,
                        x_offset, y_offset, x_offset + w, y_offset + h
                );
                abort();
            }
        }

        void write(const uint8_t* src) const {
            glTexSubImage2D(GL_TEXTURE_2D,0, 0, 0,this->width, this->height, this->format,GL_UNSIGNED_BYTE, src);
        }

        void write(GLint x_offset, GLint y_offset, GLsizei w, GLsizei h, const uint8_t* src) const {
            assert_bounds(x_offset, y_offset, w, h);
            glTexSubImage2D(GL_TEXTURE_2D, 0,x_offset, y_offset, w, h,this->format,GL_UNSIGNED_BYTE, src);
        }

        [[nodiscard]] GLuint get_handle() const {
            return handle;
        }

        ~Texture() {
            glDeleteTextures(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_TEXTURE_H
