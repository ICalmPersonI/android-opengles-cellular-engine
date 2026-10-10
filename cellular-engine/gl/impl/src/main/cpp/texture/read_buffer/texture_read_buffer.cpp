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
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_create(
        JNIEnv *env, jobject thiz,
        jint width, jint height, jint format
) {
    GLenum _format = utils::cast_texture_format(format);
    return reinterpret_cast<jlong>(new open_gl::TextureReadBuffer(static_cast<GLsizei>(width), static_cast<GLsizei>(height), _format));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_bind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_unbind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->unbind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_map(
        JNIEnv *env, jobject thiz, jlong handle,
        jint size
) {
    auto reader = utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle);
    reader->map(static_cast<GLsizei>(size));
}

extern "C"
JNIEXPORT jbyteArray JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_read(
        JNIEnv *env, jobject thiz, jlong handle,
        jint offset, jint len
) {
    auto reader = utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle);
    auto* ptr = reinterpret_cast<uint8_t*>(reader->get_ptr());

    jbyteArray result = env->NewByteArray(static_cast<jsize>(len));

    if (result == nullptr) {
        return nullptr;
    }

    env->SetByteArrayRegion(
            result,
            0,
            static_cast<jsize>(len),
            reinterpret_cast<const jbyte*>(ptr + offset)
    );

    return result;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_unmap(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->unmap();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_append(
        JNIEnv *env, jobject thiz, jlong handle,
        jint x_offset, jint y_offset, jint width, jint height,
        jint offset
) {
    utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle)->append(
            static_cast<GLint>(x_offset),
            static_cast<GLint>(y_offset),
            static_cast<GLsizei>(width),
            static_cast<GLsizei>(height),
            static_cast<intptr_t>(offset)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureReadBufferImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete utils::reinterpret_handle<open_gl::TextureReadBuffer>(handle);
}