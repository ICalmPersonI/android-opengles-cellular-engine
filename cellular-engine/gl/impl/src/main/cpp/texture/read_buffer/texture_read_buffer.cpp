#include "texture_read_buffer.h"
#include <GLES3/gl3.h>
#include <jni.h>
#include "../../utils/utils.cpp"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_create(
        JNIEnv *env, jobject thiz,
        jint width, jint height, jint format
) {
    GLenum _format = utils::cast_texture_format(format);
    return reinterpret_cast<jlong>(new open_gl::TextureReadBuffer(static_cast<GLsizei>(width), static_cast<GLsizei>(height), _format));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_bind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_unbind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->unbind();
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_map(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return reinterpret_cast<jlong>(utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->map());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_unmap(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->unmap();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_read(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->read();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_write(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->write();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle);
}