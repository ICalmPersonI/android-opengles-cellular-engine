#include <jni.h>
#include "rect_frame.h"

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_geometry_RectFrameImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    reinterpret_cast<open_gl::RectFrame*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_geometry_RectFrameImpl_draw(JNIEnv *env, jobject thiz, jlong handle) {
    reinterpret_cast<open_gl::RectFrame*>(handle)->draw();
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_geometry_RectFrameImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::RectFrame());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_geometry_RectFrameImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::RectFrame*>(handle);
    delete obj;
}