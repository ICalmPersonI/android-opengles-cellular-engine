#include <jni.h>
#include <cstdint>
#include <cstring>

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_NativeLib_copy(
        JNIEnv *env, jobject thiz, jobject buffer, jint buffer_offset, jint atlas_pixel_size,
        jbyteArray chunks_arr, jint chunk_offset, jint chunk_size) {
    uint8_t* destBuffer = (uint8_t*) env->GetDirectBufferAddress(buffer);
    jbyte* chunks = env->GetByteArrayElements(chunks_arr, nullptr);

    int src = chunk_offset;
    int dst = buffer_offset;

    for (int y = 0; y < chunk_size; y++) {
        memcpy(destBuffer + dst, chunks + src, chunk_size);
        src += chunk_size;
        dst += atlas_pixel_size;
    }

    env->ReleaseByteArrayElements(chunks_arr, chunks, JNI_ABORT);
}


uint8_t tempRowBuffer[256];

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_android_1native_1ops_NativeLib_strideCopy(
        JNIEnv *env, jobject thiz, jobject buffer, jint buffer_offset, jint atlas_pixel_size,
        jbyteArray chunks_arr, jint chunk_offset, jint step, jint chunk_size, jint chunk_size_log2) {

    uint8_t* destBuffer = (uint8_t*) env->GetDirectBufferAddress(buffer);
    jbyte* chunks = env->GetByteArrayElements(chunks_arr, nullptr);

    int dst = buffer_offset;
    for (int y = 0; y < chunk_size; y += step) {
        int row = (y << chunk_size_log2) + chunk_offset;
        int bufferIndex = 0;
        for (int x = 0; x < chunk_size; x += step) {
            int i = row + x;
            tempRowBuffer[bufferIndex++] = chunks[i];
        }
        memcpy(destBuffer + dst, tempRowBuffer, bufferIndex);
        dst += atlas_pixel_size;
    }

    env->ReleaseByteArrayElements(chunks_arr, chunks, JNI_ABORT);
}