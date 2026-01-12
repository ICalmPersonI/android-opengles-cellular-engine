#ifndef CELLULARAUTOMATON_SIMULATION_RENDERER_H
#define CELLULARAUTOMATON_SIMULATION_RENDERER_H

#include <functional>
#include "../../utils/greedy_region_iterator/greedy_region_iterator.h"
#include "../../open_gl/texture/texture.h"
#include "../../utils/spatial_object_allocator/spatial_object_allocator.h"
#include "../../open_gl/utils/adaptive_texture/adaptive_texture.h"
#include "../../open_gl/geometry/unit_quad/unit_quad.h"
#include "../../open_gl/shader_program/shader_program.h"
#include "../../open_gl/orthographic_camera/orthographic_camera.h"
#include "lookup_color_texture.cpp"
#include "color_indices_texture_buffer.cpp"

namespace render_entry_point {

    class SimulationRenderer {

        LookupColorTexture lookup_color_texture;

    public:
        void draw(
                open_gl::OrthographicCamera *ortho_camera, open_gl::UnitQuad* unit_quad, open_gl::ShaderProgram* shader_program,
                open_gl::Texture* color_indices_texture,
                int32_t left, int32_t top, int32_t right, int32_t bottom,
                int32_t width, int32_t height,
                const std::vector<uint8_t>& cell_colors
        );
    };

}

#endif //CELLULARAUTOMATON_SIMULATION_RENDERER_H
