#include <jni.h>
#include <cstdint>
#include <cstring>
#include <vector>
#include "spatial_grid_processor.h"
#include "extended_texture_buffer_chunk.h"
#include "../../open_gl/texture.h"
#include "../../open_gl/greedy_region_iterator.h"
#include "../../utils/spatial_object_allocator.h"
#include "../spatial_grid.h"
#include <functional>
#include <cmath>
#include <android/log.h>
#include <optional>

namespace spatial_grid_processor {

    const static auto CREATE_INPUT_TEXTURE_BUFFER_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
        return std::make_unique<ExtendedTextureBuffer>(id, w, h);
    };

    const static auto CREATE_OUTPUT_TEXTURE_BUFFER_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
        return std::make_unique<TextureBuffer>(id, w, h);
    };

    const static auto CREATE_TEXTURE_FUNC = [](uint64_t id, uint32_t w, uint32_t h) {
        return std::make_unique<open_gl::Texture>(id, w, h,GL_R8UI, GL_RED_INTEGER);
    };

    struct InputResources {
        utils::SpatialObjectAllocator<ExtendedTextureBuffer> buffer_allocator;
        utils::SpatialObjectAllocator<open_gl::Texture> texture_allocator;

        ExtendedTextureBuffer* buffer = nullptr;
        open_gl::Texture* texture = nullptr;

        inline void write() const {
            texture->write(buffer->get_values());
        }

        inline void acquire(uint32_t width_in_pixels, uint32_t height_in_pixels)  {
            buffer = buffer_allocator.acquire(
                    width_in_pixels, height_in_pixels, CREATE_INPUT_TEXTURE_BUFFER_FUNC
            );
            texture = texture_allocator.acquire(
                    buffer->get_width(), buffer->get_height(), CREATE_TEXTURE_FUNC
            );
        }

        inline void release() {
            if (texture != nullptr && !texture_allocator.release(texture)) {
                throw std::runtime_error("Unable to release input_texture with id=" + std::to_string(texture->get_id()));
            }

            if (buffer != nullptr && !buffer_allocator.release(buffer)) {
                throw std::runtime_error("Unable to release input_texture_buffer with id=" + std::to_string(buffer->get_id()));
            }
        }

        [[nodiscard]] inline bool equals(uint32_t width_in_pixels, uint32_t height_in_pixels) const {
            if (texture == nullptr || buffer == nullptr) return false;
            return buffer->get_initial_width() == width_in_pixels && buffer->get_initial_height() == height_in_pixels;
        }
    };

    struct OutputResources {
        utils::SpatialObjectAllocator<TextureBuffer> buffer_allocator;
        utils::SpatialObjectAllocator<open_gl::Texture> texture_allocator;

        TextureBuffer* buffer = nullptr;
        open_gl::Texture* texture = nullptr;

        inline void read() const {
            texture->read(buffer->get_values());
        }

        inline void acquire(uint32_t width_in_pixels, uint32_t height_in_pixels) {
            buffer = buffer_allocator.acquire(
                    width_in_pixels, height_in_pixels, CREATE_OUTPUT_TEXTURE_BUFFER_FUNC
            );
            texture = texture_allocator.acquire(
                    buffer->get_width(), buffer->get_height(), CREATE_TEXTURE_FUNC
            );
        }

        inline void release() {
            if (texture != nullptr && !texture_allocator.release(texture)) {
                throw std::runtime_error("Unable to release output_texture with id=" + std::to_string(texture->get_id()));
            }
            if (buffer != nullptr && !buffer_allocator.release(buffer)) {
                throw std::runtime_error("Unable to release output_texture_buffer with id=" + std::to_string(buffer->get_id()));
            }
        }

        [[nodiscard]] inline bool equals(uint32_t width_in_pixels, uint32_t height_in_pixels) const {
            if (texture == nullptr || buffer == nullptr) return false;
            return buffer->get_width() == width_in_pixels && buffer->get_height() == height_in_pixels;
        }
    };

    void read_output_texture_buffer(
            const TextureBuffer* textureBuffer,
            uint8_t* dst, uint32_t dst_start_chunk_x, uint32_t dst_start_chunk_y, uint32_t dst_width_in_chunks,
            uint32_t width_in_chunks, uint32_t height_in_chunks
    ) {
        auto src = textureBuffer->get_values();
        uint32_t src_width = textureBuffer->get_width();
        for (uint32_t chunk_y = 0; chunk_y < height_in_chunks; chunk_y++) {
            for (uint32_t chunk_x = 0; chunk_x < width_in_chunks; chunk_x++) {

                uint32_t dst_chunk_x = dst_start_chunk_x + chunk_x;
                uint32_t dst_chunk_y = dst_start_chunk_y + chunk_y;

                uint32_t src_offset = (chunk_y << CHUNK_SIZE_LOG2) * src_width + (chunk_x << CHUNK_SIZE_LOG2);
                uint32_t dst_offset = (dst_chunk_y * dst_width_in_chunks + dst_chunk_x) << FLAT_CHUNK_SIZE_LOG2;

                for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
                    memcpy(dst + dst_offset, src + src_offset, CHUNK_SIZE);
                    src_offset += src_width;
                    dst_offset += CHUNK_SIZE;
                }
            }
        }

    }

    void collect_statistics(const TextureBuffer* textureBuffer, uint32_t* cell_state_count_buffer) {
        uint32_t size = textureBuffer->get_width() * textureBuffer->get_height();
        uint8_t* values = textureBuffer->get_values();
        for (uint32_t i = 0; i < size; i++) {
            cell_state_count_buffer[values[i]]++;
        }
    }

    void write_input_texture_buffer(
            ExtendedTextureBuffer* buffer,
            const uint8_t* src, uint32_t src_start_chunk_x, uint32_t src_start_chunk_y, uint32_t src_width_in_chunks, uint32_t src_height_in_chunks,
            uint32_t region_width_in_chunks, uint32_t region_height_in_chunks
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

    InputResources inputResources;
    OutputResources outputResources;

    void SpatialGridProcessor::process(
            const spatial_grid::SpatialGrid* read_buffer, spatial_grid::SpatialGrid* write_buffer,
            uint32_t *cell_state_count_buffer
    ) {
        uint32_t buffer_width_in_chunks = read_buffer->get_width_in_chunks();
        uint32_t buffer_height_in_chunks = read_buffer->get_height_in_chunks();
        region_iterator.begin(
                0, 0, buffer_width_in_chunks - 1, buffer_height_in_chunks - 1,
                MAX_REGION_WIDTH_IN_CHUNKS, MAX_REGION_HEIGHT_IN_CHUNKS
        );

        while (true) {
            std::optional<open_gl::GreedyRegionIterator::Region> opt_region = region_iterator.next();
            if (!opt_region.has_value()) return;

            open_gl::GreedyRegionIterator::Region region = opt_region.value();

            const uint32_t start_x = region.start_x, start_y = region.start_y;
            const uint32_t region_width_in_chunks = region.width;
            const uint32_t region_height_in_chunks = region.height;
            const uint32_t region_width_in_pixels = region_width_in_chunks << CHUNK_SIZE_LOG2;
            const uint32_t region_height_in_pixels = region_height_in_chunks << CHUNK_SIZE_LOG2;

            if (!outputResources.equals(region_width_in_pixels, region_height_in_pixels)) {
                outputResources.release();
                outputResources.acquire(region_width_in_pixels, region_height_in_pixels);

                outputResources.texture->bind();
                fbo.attachTexture(outputResources.texture);

                gl_context.setViewport(0, 0, region_width_in_pixels, region_height_in_pixels);
            }

            if (!inputResources.equals(region_width_in_pixels, region_height_in_pixels)) {
                inputResources.release();
                inputResources.acquire(region_width_in_pixels, region_height_in_pixels);

                inputResources.texture->bind();
            }
            write_input_texture_buffer(
                    inputResources.buffer,
                    read_buffer->get_chunks(), start_x, start_y,
                    buffer_width_in_chunks, buffer_height_in_chunks,
                    region_width_in_chunks, region_height_in_chunks
            );
            inputResources.write();

            quad.compute();

            outputResources.read();
            read_output_texture_buffer(
                outputResources.buffer,
                write_buffer->get_chunks(), start_x, start_y,buffer_width_in_chunks,
                region_width_in_chunks, region_height_in_chunks
            );

            collect_statistics(outputResources.buffer, cell_state_count_buffer);
        }
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_SpatialGridProcessorInstance_process(
        JNIEnv *env, jobject thiz,
        jlong handle, jlong read_buffer_handle, jlong write_buffer_handle, jobject cell_state_count, jstring fragment_shader
) {

    auto* cell_state_count_buffer = (uint32_t*) env->GetDirectBufferAddress(cell_state_count);

    auto* processor = reinterpret_cast<spatial_grid_processor::SpatialGridProcessor*>(handle);
    auto* read_buffer = reinterpret_cast<spatial_grid::SpatialGrid*>(read_buffer_handle);
    auto* write_buffer = reinterpret_cast<spatial_grid::SpatialGrid*>(write_buffer_handle);

    memset(cell_state_count_buffer, 0, CELL_STATES_NUMBER);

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
Java_com_calmperson_impl_SpatialGridProcessorInstance_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new spatial_grid_processor::SpatialGridProcessor());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_SpatialGridProcessorInstance_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto * obj = reinterpret_cast<spatial_grid_processor::SpatialGridProcessor*>(handle);
    delete obj;
}