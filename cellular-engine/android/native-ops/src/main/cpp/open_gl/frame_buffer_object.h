#ifndef CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
#define CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H

#include <stdexcept>
#include <GLES3/gl3.h>
#include "texture.h"

namespace open_gl {

    class FrameBufferObject {
        constexpr static const char TAG = *"FrameBufferObject";

        GLuint handle;
        open_gl::Texture texture;

    public:
        explicit FrameBufferObject(GLsizei size, GLint internal_format, GLenum format) : texture(Texture(size, size, internal_format, format)) {
            glGenFramebuffers(1, &handle);
            glBindFramebuffer(GL_FRAMEBUFFER, handle);
            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D,
                                   texture.get_handle(), 0);

            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                throw std::runtime_error("Fbo has not been created!");
            }
        }

        void read(uint8_t* dst) const {
            GLsizei width = texture.get_width();
            GLsizei height = texture.get_height();
            glReadPixels(0, 0, width, height, GL_RED_INTEGER, GL_UNSIGNED_BYTE, dst);
        }

        void bind() const {
            glBindFramebuffer(GL_FRAMEBUFFER, handle);
        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
