#include <jni.h>
#include "frame_buffer_object.h"
#include "../utils/utils.cpp"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_gl_1object_frame_1buffer_1object_FrameBufferObjectImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::FrameBufferObject());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_frame_1buffer_1object_FrameBufferObjectImpl_bind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::FrameBufferObject>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_frame_1buffer_1object_FrameBufferObjectImpl_attachTexture(
        JNIEnv *env, jobject thiz, jlong handle,
        jlong texture_handle, jint index
) {
    auto texture = utils::reinterpret_handle<open_gl::Texture>(texture_handle);
    utils::reinterpret_handle<open_gl::FrameBufferObject>(handle)->attachTexture(texture, static_cast<GLint>(index));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_frame_1buffer_1object_FrameBufferObjectImpl_setActiveTextureAttachments(
        JNIEnv *env, jobject thiz, jlong handle,
        jint number
) {
    utils::reinterpret_handle<open_gl::FrameBufferObject>(handle)->set_active_texture_attachments(static_cast<GLint>(number));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_frame_1buffer_1object_FrameBufferObjectImpl_copy(
        JNIEnv *env, jobject thiz, jlong handle,
        jint src_x, jint src_y,
        jint dst_x, jint dst_y,
        jint width, jint height
) {
    utils::reinterpret_handle<open_gl::FrameBufferObject>(handle)->copy(
       static_cast<GLint>(src_x),static_cast<GLint>(src_y),
       static_cast<GLint>(dst_x),static_cast<GLint>(dst_y),
       static_cast<GLint>(width),static_cast<GLint>(height)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_frame_1buffer_1object_FrameBufferObjectImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete utils::reinterpret_handle<open_gl::FrameBufferObject>(handle);
}