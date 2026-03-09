#include <jni.h>
#include "rect_frame.h"
#include "../../utils/utils.cpp"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_RectFrameImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::RectFrame());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_RectFrameImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    utils::reinterpret_handle<open_gl::RectFrame>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_RectFrameImpl_draw(JNIEnv *env, jobject thiz, jlong handle) {
    utils::reinterpret_handle<open_gl::RectFrame>(handle)->draw();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_RectFrameImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    delete utils::reinterpret_handle<open_gl::RectFrame>(handle);
}