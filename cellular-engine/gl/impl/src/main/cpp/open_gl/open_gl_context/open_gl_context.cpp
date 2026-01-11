#include <jni.h>
#include "open_gl_context.h"

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OpenGlContextImpl_initialize(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::OpenGlContext*>(handle);
    obj->initialize();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OpenGlContextImpl_initializeAsOffRender(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::OpenGlContext*>(handle);
    obj->initialize_as_off_render();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OpenGlContextImpl_setSurface(
        JNIEnv *env, jobject thiz,
        jlong handle, jobject surface
) {
    ANativeWindow* window = ANativeWindow_fromSurface(env, surface);
    reinterpret_cast<open_gl::OpenGlContext*>(handle)->set_surface(window);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OpenGlContextImpl_eglSwapBuffers(
        JNIEnv *env, jobject thiz,
        jlong handle
) {
    reinterpret_cast<open_gl::OpenGlContext*>(handle)->egl_swap_buffers();
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_context_OpenGlContextImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::OpenGlContext());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OpenGlContextImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::OpenGlContext*>(handle);
    delete obj;
}