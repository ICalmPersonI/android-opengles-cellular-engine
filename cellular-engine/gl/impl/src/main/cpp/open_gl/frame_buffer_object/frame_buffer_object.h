#ifndef CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
#define CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H

#include <GLES3/gl3.h>
#include <stdexcept>
#include "../texture/texture.h"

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

        void fill(uint8_t value) const {
            glClearBufferfi(GL_R8UI, 0, 1, value);
        }

        ~FrameBufferObject() {
            glDeleteFramebuffers(1, &handle);
            this->attached_texture = nullptr;
        }
    };

}

#endif //CELLULARAUTOMATON_FRAME_BUFFER_OBJECT_H
