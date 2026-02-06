#include "texture_read_buffer.h"
#include <GLES3/gl3.h>
#include <jni.h>
#include <stdexcept>

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_create(
        JNIEnv *env, jobject thiz,
        jint width, jint height, jint format
) {
    GLenum _format;
    switch (format) {
        case 0: {
            _format = GL_RED_INTEGER;
            break;
        }
        case 1: {
            _format = GL_RGBA_INTEGER;
            break;
        }
        default: {
            throw std::runtime_error("Invalid pbo format.");
        }
    }
    return reinterpret_cast<jlong>(new open_gl::TextureReadBuffer(width, height, _format));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_bind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::TextureReadBuffer*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_unbind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::TextureReadBuffer*>(handle)->unbind();
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_map(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto obj = reinterpret_cast<open_gl::TextureReadBuffer*>(handle);
    return reinterpret_cast<jlong>(obj->map());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_unmap(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::TextureReadBuffer*>(handle)->unmap();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_read(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::TextureReadBuffer*>(handle)->read();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_write(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::TextureReadBuffer*>(handle)->write();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto *obj = reinterpret_cast<open_gl::TextureReadBuffer*>(handle);
    delete obj;
}