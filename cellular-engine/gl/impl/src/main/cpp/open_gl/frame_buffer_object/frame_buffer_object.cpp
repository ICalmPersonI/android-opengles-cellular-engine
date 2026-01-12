#include <jni.h>
#include "frame_buffer_object.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::FrameBufferObject());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_bind(
        JNIEnv *env, jobject thiz,jlong handle
) {
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_attachTexture(
        JNIEnv *env, jobject thiz,
        jlong handle, jlong texture_handle
) {
    auto texture = reinterpret_cast<open_gl::Texture*>(texture_handle);
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->attachTexture(texture);
}

extern "C"
JNIEXPORT jobject JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_read(
        JNIEnv *env, jobject thiz,jlong handle
) {
    // TODO: implement read()
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_fill(
        JNIEnv *env, jobject thiz, jlong handle, jbyte value
) {
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->fill(static_cast<uint8_t>(value));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_destroy(
        JNIEnv *env, jobject thiz,jlong handle
) {
    auto *obj = reinterpret_cast<open_gl::FrameBufferObject*>(handle);
    delete obj;
}