#ifndef CELLULARAUTOMATON_FENCE_H
#define CELLULARAUTOMATON_FENCE_H

#include <GLES3/gl3.h>
#include <stdexcept>

namespace open_gl {
    class Fence {

        GLsync handle;

    public:
        Fence() {
            handle = glFenceSync(GL_SYNC_GPU_COMMANDS_COMPLETE, 0);
        }

        bool is_complete(GLuint64 timeout) {
            GLenum r = glClientWaitSync(handle, GL_SYNC_FLUSH_COMMANDS_BIT, timeout);
            if (r == GL_WAIT_FAILED) {
                throw std::runtime_error("glClientWaitSync failed");
            }
            return r == GL_ALREADY_SIGNALED || r == GL_CONDITION_SATISFIED;
        }

        ~Fence() {
            glDeleteSync(handle);
        }
    };
}

#endif //CELLULARAUTOMATON_FENCE_H
