#ifndef CELLULARAUTOMATON_FULLSCREEN_QUAD_H
#define CELLULARAUTOMATON_FULLSCREEN_QUAD_H

#include <GLES3/gl3.h>

namespace open_gl {

    class FullScreenQuad {
        constexpr static float VERTICES[] = {
                -1, -1, // v0: BL
                 1, -1, // v1: BR
                 1,  1, // v2: TR
                -1,  1  // v3: TL
        };
        constexpr static short INDICES[] = { 0, 1, 3, 2 };

        GLuint vao, vbo, ebo;

    public:
        FullScreenQuad() {
            glGenVertexArrays(1, &vao);
            glGenBuffers(1, &vbo);
            glGenBuffers(1, &ebo);

            glBindVertexArray(vao);

            glBindBuffer(GL_ARRAY_BUFFER, vbo);
            glBufferData(GL_ARRAY_BUFFER, sizeof(VERTICES), VERTICES, GL_STATIC_DRAW);

            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, sizeof(INDICES), INDICES, GL_STATIC_DRAW);

            glEnableVertexAttribArray(0);
            glVertexAttribPointer(0, 2, GL_FLOAT, GL_FALSE, 2 * sizeof(float), nullptr);
        }

        void bind() const {
            glBindVertexArray(vao);
        }

        void draw() const {
            glDrawElements(GL_TRIANGLE_STRIP, 4, GL_UNSIGNED_SHORT, nullptr);
        }

        ~FullScreenQuad() {
            glDeleteVertexArrays(1, &vao);
            glDeleteBuffers(1, &vbo);
            glDeleteBuffers(1, &ebo);
        }
    };

}

#endif //CELLULARAUTOMATON_FULLSCREEN_QUAD_H
