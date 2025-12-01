#include <jni.h>
#include "../shared_constants.h"
#include <cstdint>
#include <cstring>
#include <cmath>

void cpy(uint8_t* src_buffer, uint32_t src_offset, uint8_t* dst_buffer, uint32_t dst_offset, uint32_t scaled_region_pixel_size) {
    uint32_t src = src_offset;
    uint32_t dst = dst_offset;

    for (uint16_t y = 0; y < CHUNK_SIZE; y++) {
        memcpy(dst_buffer + dst, src_buffer + src, CHUNK_SIZE);
        src += CHUNK_SIZE;
        dst += scaled_region_pixel_size;
    }
}

void stride_cpy(uint8_t* src_buffer, uint32_t src_offset, uint8_t* dst_buffer, uint32_t dst_offset, uint16_t stride, uint32_t scaled_region_pixel_size_log2) {
    uint8_t* dst = dst_buffer + dst_offset;
    uint8_t* src = src_buffer + src_offset;

    for (uint16_t y = 0, dy = 0; y < CHUNK_SIZE; y += stride, dy++) {
        uint8_t* dst_ptr = dst + (dy << scaled_region_pixel_size_log2);
        uint8_t* src_ptr = src + (y << CHUNK_SIZE_LOG2);

        for (uint16_t x = 0; x < CHUNK_SIZE; x += stride) {
            *dst_ptr++ = *(src_ptr + x);
        }
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_ColorIndicesTextureBufferUpdaterJNI_update(
        JNIEnv *env, jobject thiz, jobject destination, jobject source,
        jint start_chunk_y, jint start_chunk_x, jint simulation_width_in_chunks, jint region_size,
        jint scaled_chunk_size_log2, jint stride
) {
    uint8_t* dst_buffer = (uint8_t*) env->GetDirectBufferAddress(destination);
    uint8_t* src_buffer = (uint8_t*) env->GetDirectBufferAddress(source);

    uint32_t scaled_region_pixel_size = region_size << scaled_chunk_size_log2;
    uint32_t scaled_region_pixel_size_log2 = (uint32_t) log2(scaled_region_pixel_size);

    for (uint32_t offset_y = 0; offset_y < region_size; offset_y++) {
        for (uint32_t offset_x = 0; offset_x < region_size; offset_x++) {
            uint32_t chunk_y = start_chunk_y + offset_y;
            uint32_t chunk_x = start_chunk_x + offset_x;

            uint32_t src_offset = (chunk_y * simulation_width_in_chunks + chunk_x) << FLAT_CHUNK_SIZE_LOG2;
            uint32_t dst_offset = ((offset_y << scaled_chunk_size_log2) << scaled_region_pixel_size_log2) + (offset_x << scaled_chunk_size_log2);

            if (stride == 1) {
                cpy(src_buffer, src_offset, dst_buffer, dst_offset, scaled_region_pixel_size);
            } else {
                stride_cpy(src_buffer, src_offset, dst_buffer, dst_offset, stride, scaled_region_pixel_size_log2);
            }
        }
    }
}
