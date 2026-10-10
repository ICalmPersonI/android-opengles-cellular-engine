#include <jni.h>
#include "texture_write_buffer.h"
#include "../../utils/utils.cpp"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_create(
        JNIEnv *env, jobject thiz,
        jint width, jint height, jint format
) {
    GLenum _format = utils::cast_texture_format(format);
    return reinterpret_cast<jlong>(new open_gl::TextureWriteBuffer(static_cast<GLsizei>(width), static_cast<GLsizei>(height), _format));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_bind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_unbind(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->unbind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_map(
        JNIEnv *env, jobject thiz, jlong handle,
        jint size
) {
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->map(static_cast<GLsizei>(size));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_append(
        JNIEnv *env, jobject thiz, jlong handle,
        jint offset, jint len, jbyteArray bytes
) {
    jbyte* jbuffer = env->GetByteArrayElements(bytes, nullptr);
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->append(
            static_cast<size_t>(offset),
            static_cast<size_t>(len),
            reinterpret_cast<uint8_t*>(jbuffer)
    );
    env->ReleaseByteArrayElements(bytes, jbuffer, JNI_ABORT);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_unmap(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->unmap();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_write(
        JNIEnv *env, jobject thiz, jlong handle,
        jint x_offset, jint y_offset, jint width, jint height,
        jint offset
) {
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->write(
            static_cast<GLsizei>(x_offset),
            static_cast<GLsizei>(y_offset),
            static_cast<GLsizei>(width),
            static_cast<GLsizei>(height),
            static_cast<intptr_t>(offset)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle);
}