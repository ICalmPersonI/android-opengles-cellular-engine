#include <jni.h>
#include "on_render_gl_context.h"

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OnRenderGlContextImpl_initialize(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::OnRenderGlContext*>(handle);
    obj->initialize();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OnRenderGlContextImpl_setSurface(
        JNIEnv *env, jobject thiz,
        jlong handle, jobject surface
) {
    ANativeWindow* window = ANativeWindow_fromSurface(env, surface);
    reinterpret_cast<open_gl::OnRenderGlContext*>(handle)->set_surface(window);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OnRenderGlContextImpl_eglSwapBuffers(
        JNIEnv *env, jobject thiz,
        jlong handle
) {
    reinterpret_cast<open_gl::OnRenderGlContext*>(handle)->egl_swap_buffers();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OnRenderGlContextImpl_makeContextCurrent(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::OnRenderGlContext*>(handle)->make_context_current();
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_context_OnRenderGlContextImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::OnRenderGlContext());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OnRenderGlContextImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::OnRenderGlContext*>(handle);
    delete obj;
}
