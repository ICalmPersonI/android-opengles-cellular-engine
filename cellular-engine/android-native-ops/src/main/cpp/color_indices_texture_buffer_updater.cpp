#include <jni.h>
#include <cstdint>
#include <cstring>
#include <cmath>

const int CHUNK_SIZE = 256;
const int FLAT_CHUNK_SIZE = CHUNK_SIZE * CHUNK_SIZE;
const int CHUNK_SIZE_LOG2 = (int) log2(CHUNK_SIZE);
const int FLAT_CHUNK_SIZE_LOG2 = (int) log2(FLAT_CHUNK_SIZE);


void cpy(jbyte* src_arr, int src_offset, uint8_t* dst_buffer, int dst_offset, int scaled_region_pixel_size) {
    int src = src_offset;
    int dst = dst_offset;

    for (int y = 0; y < CHUNK_SIZE; y++) {
        memcpy(dst_buffer + dst, src_arr + src, CHUNK_SIZE);
        src += CHUNK_SIZE;
        dst += scaled_region_pixel_size;
    }
}

void stride_cpy(jbyte* src_arr, int src_offset, uint8_t* dst_buffer, int dst_offset, int stride, int scaled_region_pixel_size_log2) {
    for (int y = 0, dy = 0; y < CHUNK_SIZE; y += stride, dy++) {
        int row = (y << CHUNK_SIZE_LOG2) + src_offset;
        uint8_t* dstPtr = dst_buffer + (dy << scaled_region_pixel_size_log2) + dst_offset;
        uint8_t* srcPtr = reinterpret_cast<uint8_t*>(src_arr + row);

        for (int x = 0; x < CHUNK_SIZE; x += stride) {
            *dstPtr++ = *srcPtr;
            srcPtr += stride;
        }
    }
}


extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_ColorIndicesTextureBufferUpdaterJNI_update(
        JNIEnv *env, jobject thiz, jobject destination,
        jint start_chunk_y, jint start_chunk_x, jint simulation_width_in_chunks, jint region_size,
        jint scaled_chunk_size_log2,
        jbyteArray source, jint stride
) {
    uint8_t* dst_buffer = (uint8_t*) env->GetDirectBufferAddress(destination);
    jbyte* src_arr = static_cast<jbyte*>(env->GetPrimitiveArrayCritical(source, nullptr));

    int scaled_region_pixel_size = region_size << scaled_chunk_size_log2;
    int scaled_region_pixel_size_log2 = (int) log2(scaled_region_pixel_size);

    for (int offset_y = 0; offset_y < region_size; offset_y++) {
        for (int offset_x = 0; offset_x < region_size; offset_x++) {
            int chunk_y = start_chunk_y + offset_y;
            int chunk_x = start_chunk_x + offset_x;

            int src_offset  = (chunk_y * simulation_width_in_chunks + chunk_x) << FLAT_CHUNK_SIZE_LOG2;
            int dst_offset = ((offset_y << scaled_chunk_size_log2) << scaled_region_pixel_size_log2) + (offset_x << scaled_chunk_size_log2);

            if (stride == 1) {
                cpy(src_arr, src_offset, dst_buffer, dst_offset, scaled_region_pixel_size);
            } else {
                stride_cpy(src_arr, src_offset, dst_buffer, dst_offset, stride, scaled_region_pixel_size_log2);
            }
        }
    }

    env->ReleasePrimitiveArrayCritical(source, src_arr, 0);
}
