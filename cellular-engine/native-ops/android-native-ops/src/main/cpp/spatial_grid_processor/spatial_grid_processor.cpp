#include <jni.h>
#include <cstdint>
#include <cstring>
#include "extended_chunk.h"

uint32_t top_left_chunk_offset = 0;
uint32_t top_chunk_offset = 0;
uint32_t top_right_chunk_offset = 0;

uint32_t left_chunk_offset = 0;
uint32_t center_chunk_offset = 0;
uint32_t right_chunk_offset = 0;

uint32_t bottom_left_chunk_offset = 0;
uint32_t bottom_chunk_offset = 0;
uint32_t bottom_right_chunk_offset = 0;


void fillExtendedChunk(uint8_t* read_buffer) {
    fillTopLeftRegion(read_buffer, top_left_chunk_offset);
    fillTopRegion(read_buffer, top_chunk_offset);
    fillTopRightRegion(read_buffer, top_right_chunk_offset);

    fillLeftRegion(read_buffer, left_chunk_offset);
    fillCenterRegion(read_buffer, center_chunk_offset);
    fillRightRegion(read_buffer, right_chunk_offset);

    fillBottomLeftRegion(read_buffer, bottom_left_chunk_offset);
    fillBottomRegion(read_buffer, bottom_chunk_offset);
    fillBottomRightRegion(read_buffer, bottom_right_chunk_offset);
}

void determineOffsets(uint32_t centerChunkIndex, uint32_t chunkX, uint32_t chunkY,uint32_t widthInChunks, uint32_t heightInChunks) {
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

void processExtendedChunk(const uint8_t* read_buffer, uint8_t* back_buffer, uint8_t* back_is_dirty, uint32_t* cell_state_count_buffer, const uint8_t* table) {
    for (uint32_t i = 0; i < FLAT_EXTENDED_CHUNK_SIZE; i++) {
        if (!candidates[i]) continue;

        uint32_t cell_index = indices[i];

        uint8_t nw = lsbs[i + NW], n = lsbs[i + N], ne = lsbs[i + NE];
        uint8_t w = lsbs[i + W], c = read_buffer[cell_index], e = lsbs[i + E];
        uint8_t sw = lsbs[i + SW], s = lsbs[i + S], se = lsbs[i + SE];

        uint16_t index = ((c & 0xFF) << 8) | ((nw << 7) | (n << 6) | (ne << 5) | (w << 4) | (e << 3) | (sw << 2) |(s << 1) | se);
        uint8_t next_state = table[index];

        uint32_t chunk_index = cell_index >> FLAT_CHUNK_SIZE_LOG2;
        back_is_dirty[chunk_index] = true;

        back_buffer[cell_index] = next_state;

        cell_state_count_buffer[next_state]++;

        candidates[i] = false;
    }

}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_SpatialGridProcessorJNI_process(
        JNIEnv *env, jobject thiz,
        jobject read, jobject read_is_stable, jobject back, jobject back_is_dirty, jobject cell_state_count,
        jobject transition_table,
        jint width_in_chunks, jint height_in_chunks
) {

    uint8_t* read_buffer = (uint8_t *) env->GetDirectBufferAddress(read);
    uint8_t* read_is_stable_buffer = (uint8_t *) env->GetDirectBufferAddress(read_is_stable);

    uint8_t* back_buffer = (uint8_t *) env->GetDirectBufferAddress(back);
    uint8_t* back_is_dirty_buffer = (uint8_t *) env->GetDirectBufferAddress(back_is_dirty);

    uint32_t* cell_state_count_buffer = (uint32_t *) env->GetDirectBufferAddress(cell_state_count);

    uint8_t *table = (uint8_t *) env->GetDirectBufferAddress(transition_table);

    memset(cell_state_count_buffer, 0, CELL_STATES_NUMBER);

    for (uint32_t chunk_y = 0; chunk_y < height_in_chunks; chunk_y++) {
        uint32_t row = chunk_y * width_in_chunks;
        for (uint32_t chunk_x = 0; chunk_x < width_in_chunks; chunk_x++) {
            uint32_t chunk_index = row + chunk_x;
            if (read_is_stable_buffer[chunk_index]) continue;

            determineOffsets(chunk_index, chunk_x, chunk_y, width_in_chunks, height_in_chunks);
            fillExtendedChunk(read_buffer);

            processExtendedChunk(read_buffer, back_buffer, back_is_dirty_buffer, cell_state_count_buffer, table);
        }
    }

}
