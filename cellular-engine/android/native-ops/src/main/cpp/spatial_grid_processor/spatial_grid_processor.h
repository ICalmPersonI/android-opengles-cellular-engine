#ifndef CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H
#define CELLULARAUTOMATON_SPATIAL_GRID_PROCESSOR_H

#include "extended_chunk.h"
#include "../rule/rule.h"
#include "../open_gl/open_gl_context.h"
#include "../open_gl/frame_buffer_object.h"
#include "../open_gl/shader_program.h"
#include "../open_gl/quad.h"
#include "../open_gl/texture_pool.h"
#include "../open_gl/texture.h"
#include "../open_gl/greedy_region_iterator.h"

constexpr const static char* VERTEX_SHADER = R"(#version 300 es
layout(location = 0) in vec2 aPos;
out vec2 vUV;

void main() {
    vUV = aPos * 0.5 + 0.5; // -1..1 -> 0..1
    gl_Position = vec4(aPos, 0.0, 1.0);
}
)";

constexpr const static char* FRAGMENT_SHADER = R"(#version 300 es
precision mediump float;

in vec2 vUV;
out uvec4 fragColor;

uniform lowp usampler2D u_values;

void main() {
    ivec2 size = textureSize(u_values, 0);
    //ivec2 coord = ivec2(vUV * vec2(size)) + ivec2(2, 2);
    ivec2 coord = ivec2(vUV * vec2(size));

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

namespace spatial_grid_processor {

    constexpr const static uint16_t INPUT_TEXTURE_SIZE = EXTENDED_CHUNK_SIZE;
    constexpr const static uint16_t OUTPUT_TEXTURE_SIZE = CHUNK_SIZE;

    class SpatialGridProcessor {
        uint32_t top_left_chunk_offset;
        uint32_t top_chunk_offset;
        uint32_t top_right_chunk_offset;

        uint32_t left_chunk_offset;
        uint32_t center_chunk_offset;
        uint32_t right_chunk_offset;

        uint32_t bottom_left_chunk_offset;
        uint32_t bottom_chunk_offset;
        uint32_t bottom_right_chunk_offset;

        ExtendedChunk extended_chunk;

        open_gl::OpenGlContext gl_context;
        open_gl::FrameBufferObject fbo;
        open_gl::TexturePool texture_pool;
        open_gl::ShaderProgram shader;
        open_gl::Quad quad;
        open_gl::GreedyRegionIterator region_iterator;

        open_gl::Texture* in_texture;
        open_gl::Texture* out_texture;

        void fill_extended_chunk(const uint8_t *read_buffer, uint8_t *back_is_dirty);
        void determine_offsets(uint32_t centerChunkIndex, uint32_t chunkX, uint32_t chunkY, uint32_t widthInChunks, uint32_t heightInChunks);
        void process_extended_chunk(uint8_t *back_buffer, uint32_t *cell_state_count_buffer);
        void process_region(const uint8_t* read_buffer,uint8_t* back_buffer,uint32_t height_in_chunks, uint32_t width_in_chunks);

    public:
        explicit SpatialGridProcessor() : fbo(),
                                          texture_pool(),
                                          shader(open_gl::ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER)),
                                          region_iterator()
        {
            in_texture = new open_gl::Texture(2048, 2048, GL_R8UI, GL_RED_INTEGER);
            out_texture = new open_gl::Texture(2048, 2048, GL_R8UI, GL_RED_INTEGER);
            fbo.bind();
            fbo.attachTexture(out_texture);
            quad.bind();
            shader.bind();
            glViewport(0, 0, 2048, 2048);
            in_texture->bind();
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
