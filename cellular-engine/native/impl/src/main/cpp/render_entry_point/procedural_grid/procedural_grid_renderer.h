#ifndef CELLULARAUTOMATON_PROCEDURAL_GRID_RENDERER_H
#define CELLULARAUTOMATON_PROCEDURAL_GRID_RENDERER_H


#include "../../open_gl/orthographic_camera/orthographic_camera.h"
#include "../../open_gl/shader_program/shader_program.h"
#include "../../open_gl/geometry/fullscreen_quad/fullscreen_quad.h"

namespace render_entry_point {

    class ProceduralGridRenderer {

    public:
        void draw(
                open_gl::OrthographicCamera* ortho_camera,
                open_gl::FullScreenQuad* full_screen_quad,
                open_gl::ShaderProgram* shader_program,
                int32_t line_color_int_bits
        );
    };

}

#endif //CELLULARAUTOMATON_PROCEDURAL_GRID_RENDERER_H
