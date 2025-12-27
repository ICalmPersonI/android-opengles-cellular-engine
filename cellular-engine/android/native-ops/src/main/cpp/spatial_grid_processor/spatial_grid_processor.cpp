#include <jni.h>
#include <cstdint>
#include <cstring>
#include <vector>
#include "spatial_grid_processor.h"
#include "extended_texture_buffer_chunk.h"
#include "../open_gl/texture.h"
#include "../rule/rule.h"
#include "../open_gl/greedy_region_iterator.h"
#include <functional>
#include <cmath>
#include <android/log.h>
#include <optional>

namespace spatial_grid_processor {

    void SpatialGridProcessor::fill_extended_texture_buffer(
            ExtendedTextureBuffer* buffer,
            const uint8_t* src, uint32_t src_start_chunk_x, uint32_t src_start_chunk_y, uint32_t src_width_in_chunks, uint32_t src_height_in_chunks,
            uint32_t region_width_in_chunks, uint32_t region_height_in_chunks
    ) {
        buffer->begin(
               src,
               src_start_chunk_x, src_start_chunk_y, src_width_in_chunks, src_height_in_chunks,
               region_width_in_chunks, region_height_in_chunks
        );
        buffer->clear();
        buffer->fill_center_region();

        buffer->fill_top_region();
        buffer->fill_left_region();
        buffer->fill_right_region();
        buffer->fill_bottom_region();

        buffer->fill_top_left_region();
        buffer->fill_top_right_region();
        buffer->fill_bottom_left_region();
        buffer->fill_bottom_right_region();


        //buffer->to_string();
    }

    void SpatialGridProcessor::process(
            const uint8_t* read_buffer, const uint8_t* read_is_stable_buffer,
            uint8_t* back_buffer, uint8_t* back_is_dirty_buffer,
            uint32_t height_in_chunks, uint32_t width_in_chunks,
            uint32_t* cell_state_count_buffer, Rule* rule
    ) {
        uint32_t max_region_width_in_chunks = 8;
        uint32_t max_region_height_in_chunks = 8;

        region_iterator.begin(
                0, 0, width_in_chunks - 1, height_in_chunks - 1,
                max_region_width_in_chunks, max_region_height_in_chunks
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


            ExtendedTextureBuffer* extended_buffer = extended_texture_buffer_allocator.acquire(
                    region_width_in_pixels, region_height_in_pixels
            );

            open_gl::Texture* in_texture = texture_allocator.acquire(
                    extended_buffer->get_width(), extended_buffer->get_height(),
                    [](uint32_t w, uint32_t h) {
                        return std::make_unique<open_gl::Texture>(w, h,GL_R8UI,GL_RED_INTEGER);
                    }
            );
            open_gl::Texture* out_texture = texture_allocator.acquire(
                    region_width_in_pixels, region_height_in_pixels,
                    [](uint32_t w, uint32_t h) {
                        return std::make_unique<open_gl::Texture>(w, h,GL_R8UI,GL_RED_INTEGER);
                    }
            );

            fill_extended_texture_buffer(
                    extended_buffer,
                    read_buffer, start_x, start_y,
                    width_in_chunks, height_in_chunks,
                    region_width_in_chunks, region_height_in_chunks
            );

            in_texture->bind();
            in_texture->write(extended_buffer->get_values());

            fbo.attachTexture(out_texture);

            gl_context.setViewport(0, 0, region_width_in_pixels, region_height_in_pixels);
            quad.compute();

            fbo.read(
                    back_buffer, start_x, start_y, width_in_chunks,
                    region_width_in_chunks, region_height_in_chunks
            );

            extended_texture_buffer_allocator.release(extended_buffer);
            texture_allocator.release(in_texture);
            texture_allocator.release(out_texture);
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