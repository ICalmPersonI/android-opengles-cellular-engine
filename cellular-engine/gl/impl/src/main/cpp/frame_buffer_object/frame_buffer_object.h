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
        }

        void bind() const {
            glBindFramebuffer(GL_FRAMEBUFFER, handle);
        }

        void attach_texture(open_gl::Texture* texture_ptr, GLint index) {
            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0 + index, GL_TEXTURE_2D, texture_ptr->get_handle(), 0);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nFrameBufferObject::attachTexture() failed: status is not GL_FRAMEBUFFER_COMPLETE!", __FILE__, __LINE__);
                abort();
            }
        }

        void detach_texture(GLint index) {
            glFramebufferTexture2D(GL_FRAMEBUFFER,GL_COLOR_ATTACHMENT0 + index, GL_TEXTURE_2D, 0, 0);
        }

        void set_active_texture_attachments(GLint number) const {
            GLint maxAttachments = 0;
            glGetIntegerv(GL_MAX_COLOR_ATTACHMENTS, &maxAttachments);
            if (number > maxAttachments) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nFrameBufferObject::setActiveTextureAttachments() failed: desired number of active attachments is greater than available (%d)!", __FILE__, __LINE__, maxAttachments);
                abort();
            }

            GLenum drawBuffers[number];
            for (uint32_t i = 0; i < number; i++) {
                drawBuffers[i] = GL_COLOR_ATTACHMENT0 + i;
            }
            glDrawBuffers(number, drawBuffers);
        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
