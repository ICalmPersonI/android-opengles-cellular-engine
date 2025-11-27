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
        jobject is_dirty_a, jobject is_stable_a,
        jobject is_dirty_b, jobject is_stable_b,
        jint flatInChunksSize
) {
    uint8_t* is_dirty_buffer_a = (uint8_t*) env->GetDirectBufferAddress(is_dirty_a);
    uint8_t* is_stable_buffer_a = (uint8_t*) env->GetDirectBufferAddress(is_stable_a);

    uint8_t* is_dirty_buffer_b = (uint8_t*) env->GetDirectBufferAddress(is_dirty_b);
    uint8_t* is_stable_buffer_b = (uint8_t*) env->GetDirectBufferAddress(is_stable_b);

    for (int i = 0; i < flatInChunksSize; i++) {
        is_stable_buffer_a[i] = true;
        if (is_dirty_buffer_b[i]) {
            is_stable_buffer_a[i] = false;
            is_dirty_buffer_a[i] = true;
        }
    }


}
