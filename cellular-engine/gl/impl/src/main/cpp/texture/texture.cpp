#include "texture.h"
#include <jni.h>
#include "../utils/utils.cpp"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_create(
        JNIEnv *env, jobject thiz,
        jint width, jint height, jint internal_format, jint format
) {
    GLint _internal_format = utils::cast_texture_internal_format(internal_format);
    GLenum _format = utils::cast_texture_format(format);
    return reinterpret_cast<jlong>(new open_gl::Texture(static_cast<GLsizei>(width), static_cast<GLsizei>(height), _internal_format, _format));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    utils::reinterpret_handle<open_gl::Texture>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_bindIndex(JNIEnv *env, jobject thiz, jlong handle, jint index) {
    utils::reinterpret_handle<open_gl::Texture>(handle)->bind(static_cast<int32_t>(index));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_write(
        JNIEnv *env, jobject thiz, jlong handle,
        jint start_x, jint start_y, jint width,
        jint height, jlong buffer_ptr
) {
    utils::reinterpret_handle<open_gl::Texture>(handle)->write(
            static_cast<GLint>(start_x),
            static_cast<GLint>(start_y),
            static_cast<GLsizei>(width),
            static_cast<GLsizei>(height),
            utils::reinterpret_handle<uint8_t>(buffer_ptr)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_writeByteBuffer(
        JNIEnv *env, jobject thiz,
        jlong handle, jint start_x, jint start_y, jint width, jint height, jobject buffer
) {
    auto* buffer_ptr = (uint8_t*) env->GetDirectBufferAddress(buffer);
    utils::reinterpret_handle<open_gl::Texture>(handle)->write(
            static_cast<GLint>(start_x),
            static_cast<GLint>(start_y),
            static_cast<GLsizei>(width),
            static_cast<GLsizei>(height),
            buffer_ptr
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_writeJavaArray(
        JNIEnv *env, jobject thiz,
        jlong handle, jint start_x, jint start_y, jint width, jint height, jbyteArray arr
) {
    jbyte* arr_ptr = env->GetByteArrayElements(arr, nullptr);
    auto uint8_prt = reinterpret_cast<uint8_t*>(arr_ptr);
    utils::reinterpret_handle<open_gl::Texture>(handle)->write(
            static_cast<GLint>(start_x),
            static_cast<GLint>(start_y),
            static_cast<GLsizei>(width),
            static_cast<GLsizei>(height),
            reinterpret_cast<uint8_t*>(arr_ptr)
    );
    env->ReleaseByteArrayElements(arr, arr_ptr, JNI_ABORT);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_writeValue(
        JNIEnv *env, jobject thiz,
        jlong handle, jint x, jint y, jbyte value
) {
    utils::reinterpret_handle<open_gl::Texture>(handle)->write(
            static_cast<GLint>(x),
            static_cast<GLint>(y),
            static_cast<uint8_t>(value)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    delete utils::reinterpret_handle<open_gl::Texture>(handle);
}