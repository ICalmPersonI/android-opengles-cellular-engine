#include <jni.h>
#include "../utils/utils.cpp"
#include "on_render_gl_context.h"

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_context_OnRenderGlContextImpl_initializeContext(JNIEnv *env, jobject thiz, jlong handle) {
    utils::reinterpret_handle<open_gl::OnRenderGlContext>(handle)->initialize();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_context_OnRenderGlContextImpl_attachSurface(
        JNIEnv *env, jobject thiz, jlong handle, jobject surface
) {
    ANativeWindow* window = ANativeWindow_fromSurface(env, surface);
    utils::reinterpret_handle<open_gl::OnRenderGlContext>(handle)->attach_surface(window);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_context_OnRenderGlContextImpl_detachSurface(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::OnRenderGlContext>(handle)->detach_surface();
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_calmperson_impl_gl_gl_1object_context_OnRenderGlContextImpl_eglSwapBuffers(
        JNIEnv *env, jobject thiz,
        jlong handle
) {
    return utils::reinterpret_handle<open_gl::OnRenderGlContext>(handle)->egl_swap_buffers() ? JNI_TRUE : JNI_FALSE;
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_gl_1object_context_OnRenderGlContextImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::OnRenderGlContext());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_context_OnRenderGlContextImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    delete utils::reinterpret_handle<open_gl::OnRenderGlContext>(handle);
}