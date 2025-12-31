#ifndef CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H
#define CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H

#include "extended_texture_buffer_chunk.h"
#include "../../open_gl/open_gl_context.h"
#include "../../open_gl/frame_buffer_object.h"
#include "../../open_gl/shader_program.h"
#include "../../open_gl/quad.h"
#include "../../open_gl/texture.h"
#include "../../open_gl/greedy_region_iterator.h"
#include <string>
#include "../../utils/spatial_object_allocator.h"
#include "texture_buffer.h"
#include "../spatial_grid.h"


namespace spatial_grid_processor {

    const static char* VERTEX_SHADER = R"(#version 300 es
        layout(location = 0) in vec2 aPos;
        out vec2 vUV;

        void main() {
            gl_Position = vec4(aPos, 0.0, 1.0);
        }
    )";

    const static uint32_t MAX_REGION_WIDTH_IN_PIXELS = 2048;
    const static uint32_t MAX_REGION_HEIGHT_IN_PIXELS = 2048;
    const static uint32_t MAX_REGION_WIDTH_IN_CHUNKS = MAX_REGION_WIDTH_IN_PIXELS / CHUNK_SIZE;
    const static uint32_t MAX_REGION_HEIGHT_IN_CHUNKS = MAX_REGION_HEIGHT_IN_PIXELS / CHUNK_SIZE;

    class SpatialGridProcessor {

        open_gl::OpenGlContext gl_context;
        open_gl::FrameBufferObject fbo;
        open_gl::Quad quad;
        open_gl::GreedyRegionIterator region_iterator;

        open_gl::ShaderProgram* shader = nullptr;

    public:
        SpatialGridProcessor() {
            fbo.bind();
            quad.bind();
        }

        void process(
                const spatial_grid::SpatialGrid* read_buffer, spatial_grid::SpatialGrid* write_buffer,
                uint32_t *cell_state_count_buffer
        );

        void set_fragment_shader(const std::string& fragment_shader) {
            if (this->shader == nullptr) {
                this->shader = new open_gl::ShaderProgram(VERTEX_SHADER, fragment_shader);
                this->shader->bind();
                this->shader->set_uniform_i("u_values", 0);
                return;
            }

            if (this->shader->get_fragment_shader() == fragment_shader) return;

            delete this->shader;

            this->shader = new open_gl::ShaderProgram(VERTEX_SHADER, fragment_shader);
            this->shader->bind();
            this->shader->set_uniform_i("u_values", 0);
        }

    };
}

#endif //CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H



