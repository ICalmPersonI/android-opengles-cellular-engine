#include <jni.h>
#include <cstdint>
#include <cstring>
#include <vector>
#include "spatial_grid_processor.h"
#include "extended_chunk.h"
#include "../open_gl/texture.h"
#include "../rule/rule.h"
#include "../open_gl/greedy_region_iterator.h"
#include <functional>
#include <cmath>
#include <android/log.h>
#include <optional>

namespace spatial_grid_processor {

    void SpatialGridProcessor::fill_extended_chunk(const uint8_t* read_buffer, uint8_t* back_is_dirty) {
        extended_chunk.fillTopLeftRegion(read_buffer, top_left_chunk_offset);
        extended_chunk.fillTopRegion(read_buffer, top_chunk_offset);
        extended_chunk.fillTopRightRegion(read_buffer, top_right_chunk_offset);

        extended_chunk.fillLeftRegion(read_buffer, left_chunk_offset);
        extended_chunk.fillCenterRegion(read_buffer, center_chunk_offset, back_is_dirty);
        extended_chunk.fillRightRegion(read_buffer, right_chunk_offset);

        extended_chunk.fillBottomLeftRegion(read_buffer, bottom_left_chunk_offset);
        extended_chunk.fillBottomRegion(read_buffer, bottom_chunk_offset);
        extended_chunk.fillBottomRightRegion(read_buffer, bottom_right_chunk_offset);
    }

    void SpatialGridProcessor::determine_offsets(uint32_t centerChunkIndex, uint32_t chunkX, uint32_t chunkY, uint32_t widthInChunks, uint32_t heightInChunks) {
        uint32_t lx = (chunkX - 1 + widthInChunks) % widthInChunks,   x = chunkX, rx = (chunkX + 1 + widthInChunks) % widthInChunks;
        uint32_t ty = (chunkY - 1 + heightInChunks) % heightInChunks, y = chunkY, by = (chunkY + 1 + heightInChunks) % heightInChunks;

        top_left_chunk_offset = (ty * widthInChunks + lx) << FLAT_CHUNK_SIZE_LOG2;
        top_chunk_offset = (ty * widthInChunks + x) << FLAT_CHUNK_SIZE_LOG2;
        top_right_chunk_offset = (ty * widthInChunks + rx) << FLAT_CHUNK_SIZE_LOG2;

        left_chunk_offset = (y * widthInChunks + lx) << FLAT_CHUNK_SIZE_LOG2;
        center_chunk_offset = centerChunkIndex << FLAT_CHUNK_SIZE_LOG2;
        right_chunk_offset = (y * widthInChunks + rx) << FLAT_CHUNK_SIZE_LOG2;

        bottom_left_chunk_offset = (by * widthInChunks + lx) << FLAT_CHUNK_SIZE_LOG2;
        bottom_chunk_offset = (by * widthInChunks + x) << FLAT_CHUNK_SIZE_LOG2;
        bottom_right_chunk_offset = (by * widthInChunks + rx) << FLAT_CHUNK_SIZE_LOG2;
    }

    void SpatialGridProcessor::process_extended_chunk(uint8_t* back_buffer, uint32_t* cell_state_count_buffer) {
        /*
        for (uint32_t i = 0; i < FLAT_EXTENDED_CHUNK_SIZE; i++) {
            if (!candidates[i]) continue;

            uint32_t cell_index = indices[i];

            uint8_t nw = values[i + NW], n    = values[i + N], ne = values[i + NE];
            uint8_t w  = values[i + W],  self = values[i],     e  = values[i + E];
            uint8_t sw = values[i + SW], s    = values[i + S], se = values[i + SE];

            uint8_t next_state = rule->eval(
                    nw, n, ne,
                    w, self, e,
                    sw, s, se
            );

            uint32_t chunk_index = cell_index >> FLAT_CHUNK_SIZE_LOG2;
            back_is_dirty[chunk_index] = true;

            back_buffer[cell_index] = next_state;

            cell_state_count_buffer[next_state]++;

            candidates[i] = false;
        }
         */

    }

    void SpatialGridProcessor::process_region(
            const uint8_t* read_buffer, uint8_t* back_buffer,
            uint32_t height_in_chunks, uint32_t width_in_chunks
    ) {

        /*
        uint32_t max_texture_size = gl_context.get_max_texture_size();

        region_iterator.begin(
                0, 0, width_in_chunks, height_in_chunks,
                max_texture_size, max_texture_size
        );

        while (true) {
            open_gl::GreedyRegionIterator::Region region = region_iterator.next();
            if (region.isEnd) return;

            const uint32_t start_x = region.start_x, start_y = region.start_y;
            const uint32_t total_width = region.total_width, total_height = region.total_height;
            const uint32_t width_in_pixels = total_width << CHUNK_SIZE_LOG2, height_in_pixels = total_height << CHUNK_SIZE_LOG2;


            open_gl::Texture* in_texture = texture_pool.computeIfAbsent(
                    width_in_pixels, height_in_pixels, std::vector<GLuint>(), [width_in_pixels, height_in_pixels](){
                        return new open_gl::Texture(width_in_pixels, height_in_pixels, GL_R8UI, GL_RED_INTEGER);
                    }
            );
            open_gl::Texture* out_texture = texture_pool.computeIfAbsent(
                    width_in_pixels, height_in_pixels, std::vector<GLuint>(), [width_in_pixels, height_in_pixels](){
                        return new open_gl::Texture(width_in_pixels, height_in_pixels, GL_R8UI, GL_RED_INTEGER);
                    }
            );


            auto* in_buffer = in_texture->get_buffer();
            in_texture->write(read_buffer);

            cpy(
                    read_buffer, start_y, start_x, width_in_chunks,
                    in_buffer, 0, 0, total_width,
                    total_width, total_height
            );


            in_texture->write();
            open_gl::Quad::compute();

            fbo.read();
            auto* out_buffer = fbo.get_attached_texture_buffer();
            fbo.read(back_buffer);

            cpy(
                    out_buffer, 0, 0, width_in_chunks,
                    back_buffer, start_y, start_x, total_width,
                    total_width, total_height
            );

        }
        */
    }

    void SpatialGridProcessor::process(
            const uint8_t* read_buffer, const uint8_t* read_is_stable_buffer,
            uint8_t* back_buffer, uint8_t* back_is_dirty_buffer,
            uint32_t height_in_chunks, uint32_t width_in_chunks,
            uint32_t* cell_state_count_buffer, Rule* rule
    ) {
        uint32_t max_region_width = 4;
        uint32_t max_region_height = 2;

        region_iterator.begin(
                0, 0, width_in_chunks - 1, height_in_chunks - 1,
                max_region_width, max_region_height
        );
        while (true) {
            std::optional<open_gl::GreedyRegionIterator::Region> opt_region = region_iterator.next();
            if (!opt_region.has_value()) return;

            open_gl::GreedyRegionIterator::Region region = opt_region.value();
            //__android_log_print(ANDROID_LOG_INFO, "Test", "%s", region.to_string().c_str());


            const uint32_t start_x = region.start_x, start_y = region.start_y;
            const uint32_t region_width_in_chunks = region.width;
            const uint32_t region_height_in_chunks = region.height;
            const uint32_t region_width_in_pixels = region_width_in_chunks << CHUNK_SIZE_LOG2;
            const uint32_t region_height_in_pixels = region_height_in_chunks << CHUNK_SIZE_LOG2;


            open_gl::Texture *in_texture = texture_pool.computeIfAbsent(
                    region_width_in_pixels, region_height_in_pixels, std::vector<GLuint>(),
                    [region_width_in_pixels, region_height_in_pixels]() {
                        return new open_gl::Texture(
                                region_width_in_pixels, region_height_in_pixels,
                                GL_R8UI,GL_RED_INTEGER
                        );
                    }
            );
            open_gl::Texture *out_texture = texture_pool.computeIfAbsent(
                    region_width_in_pixels, region_height_in_pixels, std::vector<GLuint> { in_texture->get_handle() },
                    [region_width_in_pixels, region_height_in_pixels]() {
                        return new open_gl::Texture(
                                region_width_in_pixels, region_height_in_pixels,
                                GL_R8UI,GL_RED_INTEGER
                        );
                    }
            );

            in_texture->bind();
            in_texture->write(
                    read_buffer, start_x, start_y, width_in_chunks,
                    region_width_in_chunks, region_height_in_chunks
            );

            fbo.attachTexture(out_texture);

            gl_context.setViewport(0, 0, region_width_in_pixels, region_height_in_pixels);
            quad.compute();

            fbo.read(
                    back_buffer, start_x, start_y, width_in_chunks,
                    region_width_in_chunks, region_height_in_chunks
            );
        }
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_native_1ops_SpatialGridProcessorInstance_process(
        JNIEnv *env, jobject thiz,
        jlong spatial_grid_processor_handle,
        jobject read, jobject read_is_stable, jobject back, jobject back_is_dirty, jobject cell_state_count,
        jint width_in_chunks, jint height_in_chunks,
        jlong rule_handle
) {

    auto* read_buffer = (uint8_t *) env->GetDirectBufferAddress(read);
    auto* read_is_stable_buffer = (uint8_t *) env->GetDirectBufferAddress(read_is_stable);

    auto* back_buffer = (uint8_t *) env->GetDirectBufferAddress(back);
    auto* back_is_dirty_buffer = (uint8_t *) env->GetDirectBufferAddress(back_is_dirty);

    auto* cell_state_count_buffer = (uint32_t *) env->GetDirectBufferAddress(cell_state_count);

    auto* rule = reinterpret_cast<Rule*>(rule_handle);
    auto* processor = reinterpret_cast<spatial_grid_processor::SpatialGridProcessor*>(spatial_grid_processor_handle);

    memset(cell_state_count_buffer, 0, CELL_STATES_NUMBER);

    processor->process(
            read_buffer, read_is_stable_buffer,
            back_buffer, back_is_dirty_buffer,
            height_in_chunks, width_in_chunks,
            cell_state_count_buffer, rule
    );
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_native_1ops_SpatialGridProcessorInstance_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new spatial_grid_processor::SpatialGridProcessor());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_native_1ops_SpatialGridProcessorInstance_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto * obj = reinterpret_cast<spatial_grid_processor::SpatialGridProcessor*>(handle);
    delete obj;
}