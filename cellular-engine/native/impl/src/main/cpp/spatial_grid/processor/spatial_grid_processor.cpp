#include <jni.h>
#include <cstdint>
#include <cstring>
#include <vector>
#include "spatial_grid_processor.h"
#include "extended_texture_buffer.h"
/*
#include "../../open_gl/texture/texture.h"
#include "../../open_gl/pixel_buffer_object/pixel_buffer_object.h"
#include "../../open_gl/utils/adaptive_texture/adaptive_texture.h"
 */
#include "../../utils/greedy_region_iterator/greedy_region_iterator.h"
#include "../../utils/spatial_object_allocator/spatial_object_allocator.h"
#include "../spatial_grid.h"
#include <functional>
#include <cmath>
#include <android/log.h>
#include <optional>

namespace spatial_grid_processor {

    /*
    const static auto CREATE_INPUT_TEXTURE_BUFFER_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
        return std::make_unique<ExtendedTextureBuffer>(id, w, h);
    };

    const static auto CREATE_TEXTURE_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
        return std::make_unique<open_gl::Texture>(id, w, h,GL_R8UI, GL_RED_INTEGER);
    };

    const static auto CREATE_PBO_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
        return std::make_unique<open_gl::PixelBufferObject>(id, w, h, GL_RED_INTEGER);
    };

    void collect_statistics(const TextureBuffer* textureBuffer, uint32_t* cell_state_count_buffer) {
        uint32_t size = textureBuffer->get_width() * textureBuffer->get_height();
        uint8_t* values = textureBuffer->get_values();
        for (uint32_t i = 0; i < size; i++) {
            cell_state_count_buffer[values[i]]++;
        }
    }

    inline void write_input_texture_buffer(
            ExtendedTextureBuffer* buffer,
            const uint8_t* src, int32_t src_start_chunk_x, int32_t src_start_chunk_y, int32_t src_width_in_chunks, int32_t src_height_in_chunks,
            int32_t region_width_in_chunks, int32_t region_height_in_chunks
    ) {
        buffer->begin(
                src,
                src_start_chunk_x, src_start_chunk_y, src_width_in_chunks, src_height_in_chunks,
                region_width_in_chunks, region_height_in_chunks
        );
        buffer->fill_center_region();

        buffer->fill_top_region();
        buffer->fill_left_region();
        buffer->fill_right_region();
        buffer->fill_bottom_region();

        buffer->fill_top_left_region();
        buffer->fill_top_right_region();
        buffer->fill_bottom_left_region();
        buffer->fill_bottom_right_region();
    }

    inline void read_output_texture(
            const open_gl::PixelBufferObject* pbo,
            uint8_t* dst, uint32_t region_start_x, uint32_t region_start_y, uint32_t dst_width
    ) {
        auto src = pbo->read();
        uint32_t src_height = pbo->get_height();
        uint32_t src_width = pbo->get_width();

        uint32_t start_x = region_start_x << spatial_grid::CHUNK_SIZE_LOG2;
        uint32_t start_y = region_start_y << spatial_grid::CHUNK_SIZE_LOG2;
        uint32_t dst_start_offset = start_y * dst_width + start_x;

        for (uint32_t y = 0; y < src_height; y++) {
            uint32_t dst_offset = y * dst_width + dst_start_offset;
            uint32_t src_offset = y * src_width;
            memcpy(dst + dst_offset, src + src_offset, src_width);
        }

        pbo->unmap();
    }
    */

    /*
* NOTE:
* This readback is intentionally implemented as:
*   glReadPixels -> PBO -> fence -> CPU wait
*
* The goal is NOT to make the readback fully asynchronous,
* but to shift synchronization pressure from the GPU to the CPU.
*
* Rationale:
* - glReadPixels without PBO forces the driver to aggressively
*   complete the copy, stalling the GPU and impacting other
*   shared OpenGL contexts (especially rendering).
* - Using a PBO schedules the copy asynchronously on the GPU,
*   allowing the driver to defer and interleave it with other work.
* - The explicit fence + CPU wait prevents this thread from issuing
*   further GL commands, avoiding driver back-pressure while still
*   guaranteeing data correctness.
*
* Result:
* - The GPU scheduler retains freedom to prioritize rendering
*   in other contexts.
* - This thread blocks on the CPU instead of forcing a GPU stall.
* - Overall system responsiveness is improved under heavy load.
*
* This is a deliberate trade-off: controlled CPU blocking is used
* to minimize GPU-side disruption when immediate readback is required.
*/

    /*
    open_gl::AdaptiveTexture<open_gl::PixelBufferObject> outputResources(CREATE_PBO_FUNC, CREATE_TEXTURE_FUNC);
    open_gl::AdaptiveTexture<ExtendedTextureBuffer> inputResources(CREATE_INPUT_TEXTURE_BUFFER_FUNC, CREATE_TEXTURE_FUNC);

    void SpatialGridProcessor::process(
            const spatial_grid::SpatialGrid* read_buffer, spatial_grid::SpatialGrid* write_buffer,
            uint32_t *cell_state_count_buffer
    ) {
        uint32_t buffer_width_in_chunks = read_buffer->get_width_in_chunks();
        uint32_t buffer_height_in_chunks = read_buffer->get_height_in_chunks();

        region_iterator.begin(0, 0, buffer_width_in_chunks - 1, buffer_height_in_chunks - 1);

        while (true) {
            std::optional<utils::GreedyRegionIterator::Region> opt_region = region_iterator.next();
            if (!opt_region.has_value()) return;

            auto region = opt_region.value();

            const int32_t region_start_x = region.start_x, region_start_y = region.start_y;
            const int32_t region_width_in_chunks = region.width;
            const int32_t region_height_in_chunks = region.height;

            const int32_t output_resources_buffer_width = region_width_in_chunks << spatial_grid::CHUNK_SIZE_LOG2;
            const int32_t output_resources_buffer_height = region_height_in_chunks << spatial_grid::CHUNK_SIZE_LOG2;
            if (!outputResources.equals(output_resources_buffer_width, output_resources_buffer_height)) {
                outputResources.release();
                outputResources.acquire(output_resources_buffer_width, output_resources_buffer_height);

                outputResources.get_texture()->bind();
                fbo->attachTexture(outputResources.get_texture());

                outputResources.get_buffer()->bind();
                glViewport(0, 0, output_resources_buffer_width, output_resources_buffer_height);
            }

            const int32_t input_resources_buffer_width = output_resources_buffer_width + 2 * HALO_SIZE;
            const int32_t input_resources_buffer_height = output_resources_buffer_height + 2 * HALO_SIZE;
            if (!inputResources.equals(input_resources_buffer_width, input_resources_buffer_height)) {
                inputResources.release();
                inputResources.acquire(input_resources_buffer_width, input_resources_buffer_height);

                inputResources.get_texture()->bind();
            }

            write_input_texture_buffer(
                    inputResources.get_buffer(),
                    read_buffer->get_chunks(), region_start_x, region_start_y,
                    buffer_width_in_chunks, buffer_height_in_chunks,
                    region_width_in_chunks, region_height_in_chunks
            );
            inputResources.write();

            full_screen_quad->draw();

            auto* dst = write_buffer->get_chunks();
            uint32_t dst_width = write_buffer->get_width();
            read_output_texture(outputResources.get_buffer(), dst, region_start_x, region_start_y, dst_width);

            collect_statistics(outputResources.buffer, cell_state_count_buffer);
        }
    }
    */


    void SpatialGridProcessor::process(
            const spatial_grid::SpatialGrid* read_buffer, spatial_grid::SpatialGrid* write_buffer,
            uint32_t *cell_state_count_buffer
    ) {

    }

}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridProcessorImpl_process(
        JNIEnv *env, jobject thiz,
        jlong handle, jlong read_buffer_handle, jlong write_buffer_handle, jobject cell_state_count, jstring fragment_shader
) {

    auto* cell_state_count_buffer = (uint32_t*) env->GetDirectBufferAddress(cell_state_count);

    auto* processor = reinterpret_cast<spatial_grid_processor::SpatialGridProcessor*>(handle);
    auto* read_buffer = reinterpret_cast<spatial_grid::SpatialGrid*>(read_buffer_handle);
    auto* write_buffer = reinterpret_cast<spatial_grid::SpatialGrid*>(write_buffer_handle);

    memset(cell_state_count_buffer, 0, spatial_grid::CELL_STATES_NUMBER);

    const char* shader_chars = env->GetStringUTFChars(fragment_shader, nullptr);
    if (shader_chars != nullptr) {
        std::string shader_str(shader_chars);
        processor->set_fragment_shader(shader_str);
        env->ReleaseStringUTFChars(fragment_shader, shader_chars);
    } else {
        throw std::runtime_error("Unable to cast fragment shader.");
    }

    processor->process(
            read_buffer, write_buffer,
            cell_state_count_buffer
    );
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridProcessorImpl_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new spatial_grid_processor::SpatialGridProcessor());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridProcessorImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto* obj = reinterpret_cast<spatial_grid_processor::SpatialGridProcessor*>(handle);
    delete obj;
}