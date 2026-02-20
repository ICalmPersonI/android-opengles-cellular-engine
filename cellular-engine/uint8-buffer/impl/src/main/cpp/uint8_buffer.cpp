#include <jni.h>
#include "utils.cpp"
#include <new>
#include <android/log.h>
#include <string_view>

static std::string_view TAG = "Uint8Buffer";

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_uint8_1buffer_impl_Uint8BufferImpl_create(
        JNIEnv *env, jobject thiz, jbyteArray byte_array
) {
    jsize size = env->GetArrayLength(byte_array);
    auto* buffer = new (std::nothrow) uint8_t[static_cast<int>(size)];
    if (!buffer) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Out of memory to create uint8 buffer");
        return -1;
    }

    jbyte* jbuffer = env->GetByteArrayElements(byte_array, nullptr);
    for (int i = 0; i < size; i++) {
        buffer[i] = static_cast<uint8_t>(jbuffer[i]);
    }

    env->ReleaseByteArrayElements(byte_array, jbuffer, JNI_ABORT);
    return reinterpret_cast<jlong>(buffer);
}

extern "C"
JNIEXPORT jbyteArray JNICALL
Java_com_calmperson_uint8_1buffer_impl_Uint8BufferImpl_toByteArray(
        JNIEnv *env, jobject thiz, jlong handle, jint size
) {
    auto buffer = utils::reinterpret_handle<uint8_t>(handle);
    jbyteArray javaArray = env->NewByteArray(static_cast<jsize>(size));
    if (javaArray == nullptr) {
        return nullptr;
    }

    env->SetByteArrayRegion(javaArray, 0, static_cast<jsize>(size), reinterpret_cast<const jbyte*>(buffer));
    return javaArray;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_uint8_1buffer_impl_Uint8BufferImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete[] utils::reinterpret_handle<uint8_t>(handle);
}