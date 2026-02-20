#include "texture_read_buffer.h"
#include <GLES3/gl3.h>
#include <jni.h>
#include "../../utils/utils.cpp"

inline jobject create_uint8_buffer(JNIEnv *env, uint8_t* buffer, uint32_t size) {
    jclass cls = env->FindClass("com/calmperson/uint8_buffer/impl/Uint8BufferImpl");
    jmethodID constructor = env->GetMethodID(cls, "<init>", "(JI)V");
    return env->NewObject(cls, constructor, reinterpret_cast<jlong>(buffer), static_cast<jint>(size));
}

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
JNIEXPORT jobject JNICALL
Java_com_calmperson_impl_gl_texture_TextureReadBufferImpl_map(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto reader = utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle);
    return create_uint8_buffer(
            env,
            reinterpret_cast<uint8_t*>(reader->map()),
            static_cast<uint32_t>(reader->get_size())
    );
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