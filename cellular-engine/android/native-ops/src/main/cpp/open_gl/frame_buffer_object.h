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

        void read(uint8_t* src) const {
            GLsizei width = attached_texture->get_width();
            GLsizei height = attached_texture->get_height();
            glReadPixels(0, 0, width, height, GL_RED_INTEGER, GL_UNSIGNED_BYTE, src);
        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
            if (attached_texture != nullptr) {
                delete attached_texture;
            }
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
