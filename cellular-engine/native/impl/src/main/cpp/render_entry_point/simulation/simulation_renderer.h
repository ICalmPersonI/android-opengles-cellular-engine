#ifndef CELLULARAUTOMATON_SIMULATION_RENDERER_H
#define CELLULARAUTOMATON_SIMULATION_RENDERER_H

#include <functional>
#include "../../spatial_grid/spatial_grid.h"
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

        constexpr auto static CREATE_COLOR_INDICES_TEXTURE_BUFFER_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
            return std::make_unique<ColorIndicesTextureBuffer>(id, w, h);
        };

        constexpr auto static CREATE_COLOR_INDICES_TEXTURE_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
            return std::make_unique<open_gl::Texture>(id, w, h,GL_R8, GL_RED);
        };

        open_gl::AdaptiveTexture<ColorIndicesTextureBuffer> color_indices_texture;
        utils::GreedyRegionIterator region_iterator;

        LookupColorTexture lookup_color_texture;

    public:

        SimulationRenderer() : color_indices_texture(CREATE_COLOR_INDICES_TEXTURE_BUFFER_FUNC, CREATE_COLOR_INDICES_TEXTURE_FUNC) {
        }

        void draw(
                open_gl::OrthographicCamera *ortho_camera, open_gl::UnitQuad* unit_quad,
                open_gl::ShaderProgram* shader_program, spatial_grid::SpatialGrid* spatial_grid,
                int32_t left, int32_t bottom,
                int32_t min_chunk_x, int32_t max_chunk_x, int32_t min_chunk_y, int32_t max_chunk_y,
                const std::vector<uint8_t>& cell_colors
        );
    };

}

#endif //CELLULARAUTOMATON_SIMULATION_RENDERER_H
