#ifndef CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H
#define CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H

#include <string>
#include "extended_texture_buffer.h"
/*
#include "../../open_gl/open_gl_context/open_gl_context.h"
#include "../../open_gl/frame_buffer/frame_buffer_object.h"
#include "../../open_gl/shader_program/shader_program.h"
#include "../../open_gl/geometry/fullscreen_quad/fullscreen_quad.h"
#include "../../open_gl/texture/texture.h"
 */
#include "../../utils/greedy_region_iterator/greedy_region_iterator.h"
#include "../../utils/spatial_object_allocator/spatial_object_allocator.h"
#include "../spatial_grid.h"
#include <android/log.h>


namespace spatial_grid_processor {

    const static char* VERTEX_SHADER = R"(#version 300 es
        layout(location = 0) in vec2 aPos;
        out vec2 vUV;

        void main() {
            gl_Position = vec4(aPos, 0.0, 1.0);
        }
    )";

    const static std::string U_VALUES = std::string("u_values");

    class SpatialGridProcessor {

        /*
        open_gl::OpenGlContext* gl_context = nullptr;
        open_gl::FrameBufferObject* fbo = nullptr;
        open_gl::FullScreenQuad* full_screen_quad = nullptr;
        open_gl::ShaderProgram* shader = nullptr;
         */

        utils::GreedyRegionIterator region_iterator;

        void set_up_shader_program(const std::string& fragment_shader) {
            /*
            this->shader = new open_gl::ShaderProgram(VERTEX_SHADER, fragment_shader);
            this->shader->bind();
            this->shader->set_uniform_i(U_VALUES, 0);
             */
        }

    public:
        SpatialGridProcessor() {
            /*
            this->gl_context = new open_gl::OpenGlContext();
            this->gl_context->initialize_as_off_render();

            this->fbo = new open_gl::FrameBufferObject();
            this->full_screen_quad = new open_gl::FullScreenQuad();
            this->fbo->bind();
            this->full_screen_quad->bind();
             */
        }

        void process(
                const spatial_grid::SpatialGrid* read_buffer, spatial_grid::SpatialGrid* write_buffer,
                uint32_t *cell_state_count_buffer
        );

        void set_fragment_shader(const std::string& fragment_shader) {
            /*
            if (this->shader == nullptr) {
                set_up_shader_program(fragment_shader);
                return;
            }
            if (this->shader->get_fragment_shader() == fragment_shader) return;

            delete this->shader;

            set_up_shader_program(fragment_shader);
             */
        }

        ~SpatialGridProcessor() {
            /*
            delete fbo;
            delete full_screen_quad;
            delete shader;
            delete gl_context;
             */
        }

    };
}

#endif //CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H


