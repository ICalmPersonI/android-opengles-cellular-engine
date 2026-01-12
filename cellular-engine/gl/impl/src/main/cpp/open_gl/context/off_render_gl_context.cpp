#include <jni.h>
#include "off_render_gl_context.h"
#include "on_render_gl_context.h"

extern "C"
JNIEXPORT jlong JNICALL
        Java_com_calmperson_impl_gl_context_OffRenderGlContextImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::OffRenderGlContext());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OffRenderGlContextImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::OffRenderGlContext*>(handle);
    delete obj;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OffRenderGlContextImpl_initialize(
        JNIEnv *env, jobject thiz,
        jlong handle, jlong on_render_gl_context_handle
) {
    auto *off = reinterpret_cast<open_gl::OffRenderGlContext*>(handle);
    auto *on = reinterpret_cast<open_gl::OnRenderGlContext*>(on_render_gl_context_handle);
    off->initialize(on->get_display(), on->get_context(), on->get_config());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_context_OffRenderGlContextImpl_makeContextCurrent(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::OffRenderGlContext*>(handle)->make_context_current();
}