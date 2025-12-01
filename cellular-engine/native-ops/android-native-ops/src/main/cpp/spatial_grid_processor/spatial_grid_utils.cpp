#include <jni.h>
#include <cstring>
#include <utility>
#include "../shared_constants.h"

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_SpatialGridUtilsJNI_clear(
        JNIEnv *env, jobject thiz,
        jobject chunks, jint chunks_size,
        jobject is_dirty, jint is_dirty_size,
        jbyte default_dead_cell_state
) {
    uint8_t* chunks_buffer = (uint8_t*) env->GetDirectBufferAddress(chunks);
    uint8_t* is_dirty_buffer = (uint8_t*) env->GetDirectBufferAddress(is_dirty);

    memset(chunks_buffer, default_dead_cell_state, chunks_size);
    memset(is_dirty_buffer, false, is_dirty_size);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_SpatialGridUtilsJNI_mergeBufferState(
        JNIEnv *env, jobject thiz,
        jobject is_dirty_src, jobject is_stable_src,
        jobject is_dirty_dst, jobject is_stable_dst,
        jint flatInChunksSize
) {
    uint8_t* is_dirty_buffer_src = (uint8_t*) env->GetDirectBufferAddress(is_dirty_src);
    uint8_t* is_stable_buffer_src = (uint8_t*) env->GetDirectBufferAddress(is_stable_src);

    uint8_t* is_dirty_buffer_dst = (uint8_t*) env->GetDirectBufferAddress(is_dirty_dst);
    uint8_t* is_stable_buffer_dst = (uint8_t*) env->GetDirectBufferAddress(is_stable_dst);

    for (int i = 0; i < flatInChunksSize; i++) {
        is_stable_buffer_src[i] = true;
        if (is_dirty_buffer_dst[i]) {
            is_stable_buffer_src[i] = false;
            is_dirty_buffer_src[i] = true;
        }
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_SpatialGridUtilsJNI_put(
        JNIEnv *env, jobject thiz,
        jint dst_offset, jobject src, jobject dst
) {
    uint8_t* src_buffer = (uint8_t*) env->GetDirectBufferAddress(src);
    uint8_t* dst_buffer = (uint8_t*) env->GetDirectBufferAddress(dst);

    uint8_t* dst_ptr = dst_buffer + dst_offset;
    for (uint32_t i = 0; i < FLAT_CHUNK_SIZE; i++) {
        if (src_buffer[i] != EMPTY_CELL_VALUE) {
            *(dst_ptr + i) = src_buffer[i];
        }
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_SpatialGridUtilsJNI_copy(
        JNIEnv *env, jobject thiz,
        jobject chunks_src, jobject chunks_dst, jint size,
        jobject is_dirty_src, jobject is_dirty_dst,
        jobject is_stable_src, jobject is_stable_dst,
        jint flatInChunksSize

) {
    uint8_t* chunks_buffer_src = (uint8_t*) env->GetDirectBufferAddress(chunks_src);
    uint8_t* is_dirty_buffer_src = (uint8_t*) env->GetDirectBufferAddress(is_dirty_src);
    uint8_t* is_stable_buffer_src = (uint8_t*) env->GetDirectBufferAddress(is_stable_src);

    uint8_t* chunks_buffer_dst = (uint8_t*) env->GetDirectBufferAddress(chunks_dst);
    uint8_t* is_dirty_buffer_dst = (uint8_t*) env->GetDirectBufferAddress(is_dirty_dst);
    uint8_t* is_stable_buffer_dst = (uint8_t*) env->GetDirectBufferAddress(is_stable_dst);

    memcpy(chunks_buffer_dst, chunks_buffer_src, size);
    memcpy(is_dirty_buffer_dst, is_dirty_buffer_src, flatInChunksSize);
    memcpy(is_stable_buffer_dst, is_stable_buffer_src, flatInChunksSize);
}
