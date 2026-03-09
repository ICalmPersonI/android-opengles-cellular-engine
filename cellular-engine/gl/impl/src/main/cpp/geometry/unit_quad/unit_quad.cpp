#include <jni.h>
#include "unit_quad.h"
#include "../../utils/utils.cpp"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_UnitQuadImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::UnitQuad());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_UnitQuadImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    utils::reinterpret_handle<open_gl::UnitQuad>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_UnitQuadImpl_draw(JNIEnv *env, jobject thiz, jlong handle) {
    utils::reinterpret_handle<open_gl::UnitQuad>(handle)->draw();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_geometry_UnitQuadImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    delete utils::reinterpret_handle<open_gl::UnitQuad>(handle);
}