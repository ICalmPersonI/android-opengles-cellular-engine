#ifndef CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
#define CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H

#include <GLES3/gl3.h>
#include "../texture/texture.h"

namespace open_gl {

    class FrameBufferObject {
        inline static constexpr std::string_view TAG = "FrameBufferObject";

        GLuint handle = 0;
        open_gl::Texture* attached_texture = nullptr;


        void assert_texture_attached() const {
            if (attached_texture == nullptr) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nFrameBufferObject: texture has not been attached!", __FILE__, __LINE__);
                abort();
            }
        }

    public:
        FrameBufferObject() {
            glGenFramebuffers(1, &handle);
        }

        void bind() const {
            glBindFramebuffer(GL_FRAMEBUFFER, handle);
        }

        void attachTexture(open_gl::Texture* texture_ptr, GLint index) {
            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0 + index, GL_TEXTURE_2D, texture_ptr->get_handle(), 0);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nFrameBufferObject::attachTexture() failed: status is not GL_FRAMEBUFFER_COMPLETE!", __FILE__, __LINE__);
                abort();
            }
            this->attached_texture = texture_ptr;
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

        void copy(GLint src_x_offset, GLint src_y_offset, GLint dst_x_offset, GLint dst_y_offset, GLint width, GLint height) const {
            assert_texture_attached();
            attached_texture->assert_bounds(src_x_offset, src_y_offset, width, height);
            glCopyTexSubImage2D(GL_TEXTURE_2D, 0, dst_x_offset, dst_y_offset, src_x_offset, src_y_offset, width, height);
        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
