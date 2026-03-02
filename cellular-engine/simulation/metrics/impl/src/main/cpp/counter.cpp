#include <jni.h>
#include <string>
#include <cassert>
#include "utils.cpp"

extern "C"
JNIEXPORT jintArray JNICALL
Java_com_calmperson_metrics_impl_CellStateCounterImpl_count(
        JNIEnv *env, jobject thiz,
        jlong buffer_handle, jint buffer_size
) {
    jintArray javaArray = env->NewIntArray(UINT8_MAX + 1);
    if (javaArray == nullptr) {
        return nullptr;
    }


    auto buffer = utils::reinterpret_handle<uint8_t>(buffer_handle);

    auto* count = new jint[UINT8_MAX + 1]();
    for (int i = 0; i < buffer_size; i++) {
        int index = buffer[i];
        count[index]++;
    }

    env->SetIntArrayRegion(javaArray, 0, UINT8_MAX + 1, count);

    delete[] count;

    return javaArray;
}