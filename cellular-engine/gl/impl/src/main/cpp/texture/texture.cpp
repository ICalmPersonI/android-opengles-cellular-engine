#include "texture.h"
#include <jni.h>

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_create(
        JNIEnv *env, jobject thiz,
        jint width, jint height, jint internal_format, jint format
) {
    GLint _internal_format;
    switch (internal_format) {
        case 0: {
            _internal_format = GL_R8UI;
            break;
        }
        case 1: {
            _internal_format = GL_RGBA8UI;
            break;
        }
        default: {
            throw std::runtime_error("Invalid texture internal format.");
        }
    }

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
            throw std::runtime_error("Invalid texture format.");
        }
    }

    return reinterpret_cast<jlong>(new open_gl::Texture(width, height, _internal_format, _format));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    reinterpret_cast<open_gl::Texture*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_bindIndex(JNIEnv *env, jobject thiz, jlong handle, jint index) {
    reinterpret_cast<open_gl::Texture*>(handle)->bind(static_cast<int32_t>(index));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_write(
        JNIEnv *env, jobject thiz, jlong handle,
        jint start_x, jint start_y, jint width,
        jint height, jlong buffer_ptr
) {
    reinterpret_cast<open_gl::Texture*>(handle)->write(
            start_x, start_y, width, height,
            reinterpret_cast<uint8_t*>(buffer_ptr)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_writeByteBuffer(
        JNIEnv *env, jobject thiz,
        jlong handle, jint start_x, jint start_y, jint width, jint height, jobject buffer
) {
    auto* buffer_ptr = (uint8_t*) env->GetDirectBufferAddress(buffer);
    reinterpret_cast<open_gl::Texture*>(handle)->write(start_x, start_y, width, height, buffer_ptr);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_writeJavaArray(
        JNIEnv *env, jobject thiz,
        jlong handle, jint start_x, jint start_y, jint width, jint height, jbyteArray arr
) {
    jbyte* arr_ptr = env->GetByteArrayElements(arr, nullptr);
    auto uint8_prt = reinterpret_cast<uint8_t*>(arr_ptr);
    reinterpret_cast<open_gl::Texture*>(handle)->write(start_x, start_y, width, height, uint8_prt);
    env->ReleaseByteArrayElements(arr, arr_ptr, JNI_ABORT);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_writeValue(
        JNIEnv *env, jobject thiz,
        jlong handle, jint x, jint y, jbyte value
) {
    reinterpret_cast<open_gl::Texture*>(handle)->write(
            static_cast<GLint>(x),
            static_cast<GLint>(y),
            static_cast<uint8_t>(value)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::Texture*>(handle);
    delete obj;
}