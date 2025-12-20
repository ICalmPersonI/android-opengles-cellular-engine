#include <jni.h>
#include <cstdint>
#include <cstring>
#include "spatial_grid_processor.h"
#include "extended_chunk.h"
#include "../rule/rule.h"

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
        uint8_t* values = extended_chunk.values;
        auto values_texture = texture_pool.get(values_texture_handle);
        values_texture->bind();
        values_texture->fill(values);
        quad.compute();
        fbo.read(back_buffer + center_chunk_offset);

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

    void SpatialGridProcessor::process(
            const uint8_t* read_buffer, const uint8_t* read_is_stable_buffer,
            uint8_t* back_buffer, uint8_t* back_is_dirty_buffer,
            uint32_t height_in_chunks, uint32_t width_in_chunks,
            uint32_t* cell_state_count_buffer, Rule* rule
    ) {
        for (uint32_t chunk_y = 0; chunk_y < height_in_chunks; chunk_y++) {
            uint32_t row = chunk_y * width_in_chunks;
            for (uint32_t chunk_x = 0; chunk_x < width_in_chunks; chunk_x++) {
                uint32_t chunk_index = row + chunk_x;
                //if (read_is_stable_buffer[chunk_index]) continue;

                determine_offsets(chunk_index, chunk_x, chunk_y, width_in_chunks, height_in_chunks);
                fill_extended_chunk(read_buffer, back_is_dirty_buffer);

                process_extended_chunk(back_buffer, cell_state_count_buffer);
            }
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