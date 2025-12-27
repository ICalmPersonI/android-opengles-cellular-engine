#ifndef CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H
#define CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H

#include "extended_texture_buffer_chunk.h"
#include "../rule/rule.h"
#include "../open_gl/open_gl_context.h"
#include "../open_gl/frame_buffer_object.h"
#include "../open_gl/shader_program.h"
#include "../open_gl/quad.h"
#include "../open_gl/texture_allocator.h"
#include "../open_gl/texture.h"
#include "../open_gl/greedy_region_iterator.h"
#include "extended_texture_buffer_allocator.h"

constexpr const static char* VERTEX_SHADER = R"(#version 300 es
layout(location = 0) in vec2 aPos;
out vec2 vUV;

void main() {
    gl_Position = vec4(aPos, 0.0, 1.0);
}
)";

/*
constexpr const static char* FRAGMENT_SHADER = R"(#version 300 es
precision mediump float;

out uvec4 fragColor;

uniform mediump usampler2D u_values;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy) + ivec2(2, 2);

    uint self = texelFetch(u_values, ivec2(coord + ivec2(0, 0)), 0).r;

    uint nw = texelFetch(u_values, ivec2(coord + ivec2(-1, -1)), 0).r;
    uint n = texelFetch(u_values, ivec2(coord + ivec2(0, -1)), 0).r;
    uint ne = texelFetch(u_values, ivec2(coord + ivec2(1, -1)), 0).r;

    uint  w = texelFetch(u_values, ivec2(coord + ivec2(-1, 0)), 0).r;
    uint  e = texelFetch(u_values, ivec2(coord + ivec2(1, 0)), 0).r;

    uint sw = texelFetch(u_values, ivec2(coord + ivec2(-1, 1)), 0).r;
    uint  s = texelFetch(u_values, ivec2(coord + ivec2(0, 1)), 0).r;
    uint se = texelFetch(u_values, ivec2(coord + ivec2(1, 1)), 0).r;

    uint sum = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u) + (self & 1u);

    uint r = 0u;
    switch (sum) {
        case 0u:
        case 1u:
        case 2u:
        case 3u:
        case 5u:
            r = 0u;
            break;
        case 4u:
        case 6u:
        case 7u:
        case 8u:
        case 9u:
            r = 1u;
            break;
    }

    uint res = ((self << 1u) | r) & 0xFFu;
    fragColor = uvec4(res, 0u, 0u, 0u);
}
)";
 */

constexpr const static char* FRAGMENT_SHADER = R"(#version 300 es
precision highp float;

out uvec4 fragColor;

uniform highp usampler2D u_values;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy) + ivec2(2, 2);

    uint self = texelFetch(u_values, ivec2(coord + ivec2(0, 0)), 0).r;

    uint nw = texelFetch(u_values, ivec2(coord + ivec2(-1, -1)), 0).r;
    uint n = texelFetch(u_values, ivec2(coord + ivec2(0, -1)), 0).r;
    uint ne = texelFetch(u_values, ivec2(coord + ivec2(1, -1)), 0).r;

    uint  w = texelFetch(u_values, ivec2(coord + ivec2(-1, 0)), 0).r;
    uint  e = texelFetch(u_values, ivec2(coord + ivec2(1, 0)), 0).r;

    uint sw = texelFetch(u_values, ivec2(coord + ivec2(-1, 1)), 0).r;
    uint  s = texelFetch(u_values, ivec2(coord + ivec2(0, 1)), 0).r;
    uint se = texelFetch(u_values, ivec2(coord + ivec2(1, 1)), 0).r;

    uint sum = (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);

    uint res = 0u;
    uint old_state = self & 1u;
    if (old_state == 1u && (sum == 2u || sum == 3u)) {
        res = 1u;
    }

    if (old_state == 0u && sum == 3u) {
        res = 1u;
    }

    fragColor = uvec4(res, 0u, 0u, 0u);
}
)";

namespace spatial_grid_processor {

    class SpatialGridProcessor {

        ExtendedTextureBufferAllocator extended_texture_buffer_allocator;

        open_gl::OpenGlContext gl_context;
        open_gl::FrameBufferObject fbo;
        open_gl::TextureAllocator texture_allocator;
        open_gl::ShaderProgram shader;
        open_gl::Quad quad;
        open_gl::GreedyRegionIterator region_iterator;

        void fill_extended_texture_buffer(
                ExtendedTextureBuffer* buffer,
                const uint8_t* src, uint32_t src_start_chunk_x, uint32_t src_start_chunk_y, uint32_t src_width_in_chunks, uint32_t src_height_in_chunks,
                uint32_t width_in_chunks, uint32_t height_in_chunks
        );

    public:
        SpatialGridProcessor() : extended_texture_buffer_allocator(),
                                          fbo(),
                                          texture_allocator(),
                                          shader(open_gl::ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER)),
                                          region_iterator()
        {
            fbo.bind();
            quad.bind();
            shader.bind();
            shader.set_uniform_i("u_values", 0);
        }

        void process(
                const uint8_t *read_buffer, const uint8_t *read_is_stable_buffer,
                uint8_t *back_buffer, uint8_t *back_is_dirty_buffer,
                uint32_t height_in_chunks, uint32_t width_in_chunks,
                uint32_t *cell_state_count_buffer, Rule *rule
        );

    };
}

#endif //CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H
