#ifndef CELLULARAUTOMATON_SIMULATION_FRAME_RENDERER_H
#define CELLULARAUTOMATON_SIMULATION_FRAME_RENDERER_H

#include "../../../open_gl/orthographic_camera/orthographic_camera.h"
#include "../../../open_gl/geometry/rect_frame/rect_frame.h"
#include "../../../open_gl/shader_program/shader_program.h"

namespace render_entry_point {

    class SimulationFrameRenderer {

    public:
        void draw(
                open_gl::OrthographicCamera* ortho_camera, open_gl::RectFrame* rect_frame, open_gl::ShaderProgram* shader_program,
                int32_t left, int32_t right, int32_t top, int32_t bottom,
                int32_t line_color_int_bits
        );
    };

}

#endif //CELLULARAUTOMATON_SIMULATION_FRAME_RENDERER_H
