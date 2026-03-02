#ifndef CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
#define CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H

#include <GLES3/gl3.h>
#include "../texture/texture.h"

namespace open_gl {

    class FrameBufferObject {
        inline static constexpr std::string_view TAG = "FrameBufferObject";

        GLuint handle = 0;

    public:
        FrameBufferObject() {
            glGenFramebuffers(1, &handle);
            bind();
        }

        void bind() const {
            glBindFramebuffer(GL_FRAMEBUFFER, handle);
        }

        void attachTexture(Texture* texture_ptr) const {
            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, texture_ptr->get_handle(), 0);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nFrame Buffer Status is not GL_FRAMEBUFFER_COMPLETE!", __FILE__, __LINE__);
                abort();
            }
        }

        void copy(GLint src_x, GLint src_y, GLint dst_x, GLint dst_y, GLint width, GLint height) const {
            glCopyTexSubImage2D(GL_TEXTURE_2D, 0, dst_x, dst_y, src_x, src_y, width, height);
        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
