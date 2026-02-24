#include <jni.h>
#include <string>
#include <cassert>

extern "C"
JNIEXPORT jintArray JNICALL
Java_com_calmperson_simulation_statistics_1broadcast_impl_CellIdCounterImpl_count(
        JNIEnv *env, jobject thiz,
        jlong buffer_handle, jint buffer_size
) {
    jintArray javaArray = env->NewIntArray(UINT8_MAX + 1);
    if (javaArray == nullptr) {
        return nullptr;
    }

    auto ptr = static_cast<uintptr_t>(buffer_handle);
    assert(ptr && "Native handle is null.");
    auto buffer = reinterpret_cast<uint8_t*>(ptr);

    auto* count = new jint[UINT8_MAX + 1]();
    for (int i = 0; i < buffer_size; i++) {
        int index = buffer[i];
        count[index]++;
    }

    env->SetIntArrayRegion(javaArray, 0, UINT8_MAX + 1, count);

    delete[] count;

    return javaArray;
}