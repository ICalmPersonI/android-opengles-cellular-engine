#ifndef CELLULARAUTOMATON_RECT_FRAME_H
#define CELLULARAUTOMATON_RECT_FRAME_H

#include <GLES3/gl3.h>

namespace open_gl {

    class RectFrame {
        constexpr static float VERTICES[] = {
                0,0,   0,   // outer BL
                1,0,   0,   // outer BR
                1, 1,   0,   // outer TR
                0,1, 0,   // outer TL

                0, 0,   1,   // inner BL
                1, 0,   1,   // inner BR
                1, 1,   1,   // inner TR
                0, 1,   1,   // inner TL
        };
        constexpr static short INDICES[] = {
                0,1,4,
                1,5,4,

                1,2,5,
                2,6,5,

                2,3,6,
                3,7,6,

                3,0,7,
                0,4,7
        };

        GLuint vao, vbo, ebo;

    public:
        explicit RectFrame() {
            glGenVertexArrays(1, &vao);
            glGenBuffers(1, &vbo);
            glGenBuffers(1, &ebo);

            glBindVertexArray(vao);

            glBindBuffer(GL_ARRAY_BUFFER, vbo);
            glBufferData(GL_ARRAY_BUFFER, sizeof(VERTICES), VERTICES, GL_STATIC_DRAW);

            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, sizeof(INDICES), INDICES, GL_STATIC_DRAW);

            struct Vertex {
                float position[2]; // a_position
                float edgeFlag;    // a_edgeFlag
            };

            glEnableVertexAttribArray(0);
            glVertexAttribPointer(
                    0,
                    2,
                    GL_FLOAT,
                    GL_FALSE,
                    sizeof(Vertex),
                    (void*)0
            );

            glEnableVertexAttribArray(1);
            glVertexAttribPointer(
                    1,
                    1,
                    GL_FLOAT,
                    GL_FALSE,
                    sizeof(Vertex),
                    (void*)(2 * sizeof(float))
            );

            glBindVertexArray(0);
        }

        void bind() const {
            glBindVertexArray(vao);
        }

        void draw() {
            glDrawElements(GL_TRIANGLES, 24, GL_UNSIGNED_SHORT, nullptr);
        }

        ~RectFrame() {
            glDeleteVertexArrays(1, &vao);
            glDeleteBuffers(1, &vbo);
            glDeleteBuffers(1, &ebo);
        }
    };

}

#endif //CELLULARAUTOMATON_RECT_FRAME_H
