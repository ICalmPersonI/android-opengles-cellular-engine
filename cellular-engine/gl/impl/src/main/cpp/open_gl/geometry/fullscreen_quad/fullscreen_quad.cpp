#include <jni.h>
#include "fullscreen_quad.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_geometry_FullscreenQuadImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::FullScreenQuad());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_geometry_FullscreenQuadImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    reinterpret_cast<open_gl::FullScreenQuad*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_geometry_FullscreenQuadImpl_draw(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::FullScreenQuad*>(handle)->draw();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_geometry_FullscreenQuadImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::FullScreenQuad*>(handle);
    delete obj;
}