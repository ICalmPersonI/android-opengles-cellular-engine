#include <jni.h>
#include "placement_resolver.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_PlacementResolverImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new layout::PlacementResolver());
}

extern "C"
JNIEXPORT jintArray JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_PlacementResolverImpl_resolve(
        JNIEnv *env, jobject thiz, jlong handle, jlong tree_handle,
        jint min_x, jint min_y, jint max_x, jint max_y
) {
    auto resolved = utils::reinterpret_handle<layout::PlacementResolver>(handle)->resolve(
            *utils::reinterpret_handle<layout::DynamicTree>(tree_handle),
            static_cast<int>(min_x), static_cast<int>(min_y),
            static_cast<int>(max_x), static_cast<int>(max_y)
    );

    auto size = static_cast<jsize>(resolved.size());
    jintArray javaArray = env->NewIntArray(size);
    if (javaArray == nullptr) {
        return nullptr;
    }

    env->SetIntArrayRegion(javaArray, 0, size, resolved.data());

    return javaArray;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_PlacementResolverImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete utils::reinterpret_handle<layout::PlacementResolver>(handle);
}