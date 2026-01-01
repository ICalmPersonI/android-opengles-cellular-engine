#include <jni.h>
#include "../spatial_grid/spatial_grid.h"
#include <cstdint>
#include <cstring>
#include <cmath>

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_ColorIndicesTextureBufferUpdaterJNI_update(
        JNIEnv *env, jobject thiz,
        jobject dst, jlong src_handle,
        jint src_start_chunk_y, jint src_start_chunk_x,
        jint region_size, jint region_chunk_size, jint stride
) {
    auto* dst_buffer = (uint8_t*) env->GetDirectBufferAddress(dst);
    auto* src = reinterpret_cast<spatial_grid::SpatialGrid*>(src_handle);
    auto* src_buffer = src->get_chunks();

    uint32_t src_width = src->get_width();

    uint32_t start_x = src_start_chunk_x * CHUNK_SIZE;
    uint32_t start_y = src_start_chunk_y * CHUNK_SIZE;
    uint32_t src_start_offset = start_y * src_width + start_x;

    uint32_t dst_width = region_size * region_chunk_size;
    uint32_t dst_height = region_size * region_chunk_size;

    if (stride == 1) {
        for (uint32_t y = 0; y < dst_height; y++) {
            uint32_t src_offset = y * src_width + src_start_offset;
            uint32_t dst_offset = y * dst_width;
            memcpy(dst_buffer + dst_offset, src_buffer + src_offset, dst_width);
        }
    } else {
        for (uint32_t y = 0, dy = 0; dy < dst_height; y += stride, dy++) {
            uint32_t src_offset = y * src_width + src_start_offset;
            uint32_t dst_offset = dy * dst_width;
            for (uint32_t x = 0, dx = 0; dx < dst_width; x += stride, dx++) {
                dst_buffer[dst_offset + dx] = src_buffer[src_offset + x];
            }
        }
    }
}