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
        jlong src_buffer_handle
) {
    auto src_buffer = utils::reinterpret_handle<uint8_t>(handle);
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->map(src_buffer);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_mapByteArray(
        JNIEnv *env, jobject thiz, jlong handle,
        jbyteArray byte_array
) {
    jbyte* jbuffer = env->GetByteArrayElements(byte_array, nullptr);
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->map(
         reinterpret_cast<uint8_t*>(jbuffer)
    );
    env->ReleaseByteArrayElements(byte_array, jbuffer, JNI_ABORT);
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
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle)->write();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_texture_TextureWriteBufferImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    delete utils::reinterpret_handle<open_gl::TextureWriteBuffer>(handle);
}