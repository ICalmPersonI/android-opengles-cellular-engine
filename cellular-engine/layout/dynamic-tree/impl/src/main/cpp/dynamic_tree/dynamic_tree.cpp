#include <jni.h>
#include <cassert>
#include "dynamic_tree.h"
#include "../utils/utils.cpp"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_DynamicTreeImpl_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new layout::DynamicTree());
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_DynamicTreeImpl_insert(
        JNIEnv *env, jobject thiz, jlong handle,
        jlong user_data, jint min_x, jint min_y,jint max_x, jint max_y
) {
    int proxy_id = utils::reinterpret_handle<layout::DynamicTree>(handle)->insert(
            static_cast<long>(user_data),
            static_cast<int>(min_x), static_cast<int>(min_y),
            static_cast<int>(max_x), static_cast<int>(max_y)
    );
    return static_cast<jint>(proxy_id);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_DynamicTreeImpl_remove(
        JNIEnv *env, jobject thiz, jlong handle,
        jint proxy_id
) {
    utils::reinterpret_handle<layout::DynamicTree>(handle)->remove(static_cast<int>(proxy_id));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_DynamicTreeImpl_move(
        JNIEnv *env, jobject thiz, jlong handle,
        jint proxy_id, jint min_x, jint min_y, jint max_x, jint max_y
) {
    utils::reinterpret_handle<layout::DynamicTree>(handle)->move(
            static_cast<int>(proxy_id),
            static_cast<int>(min_x), static_cast<int>(min_y),
            static_cast<int>(max_x), static_cast<int>(max_y)
    );
}

extern "C"
JNIEXPORT jlongArray JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_DynamicTreeImpl_get(
        JNIEnv *env, jobject thiz, jlong handle,
        jint min_x, jint min_y, jint max_x, jint max_y
) {
    auto user_data_list = utils::reinterpret_handle<layout::DynamicTree>(handle)->get(
            static_cast<int>(min_x), static_cast<int>(min_y),
            static_cast<int>(max_x), static_cast<int>(max_y)
    );

    auto size = static_cast<jsize>(user_data_list.size());
    jlongArray javaArray = env->NewLongArray(size);
    if (javaArray == nullptr) {
        return nullptr;
    }

    env->SetLongArrayRegion(javaArray, 0, size, user_data_list.data());

    return javaArray;
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_DynamicTreeImpl_hasCollisionInRegion(
        JNIEnv *env, jobject thiz, jlong handle,
        jint proxy_id, jint min_x, jint min_y, jint max_x, jint max_y
) {
    return utils::reinterpret_handle<layout::DynamicTree>(handle)->hasCollisionInRegion(
            static_cast<int>(proxy_id),
            static_cast<int>(min_x), static_cast<int>(min_y),
            static_cast<int>(max_x), static_cast<int>(max_y)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_layout_dynamic_1tree_impl_DynamicTreeImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete utils::reinterpret_handle<layout::DynamicTree>(handle);
}