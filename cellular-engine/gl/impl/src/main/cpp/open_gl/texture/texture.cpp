#include "texture.h"
#include <jni.h>

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_create(
        JNIEnv *env, jobject thiz,
        jint width, jint height
) {
    return reinterpret_cast<jlong>(new open_gl::Texture(0, width, height, GL_R8UI, GL_RED_INTEGER));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    reinterpret_cast<open_gl::Texture*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_texture_TextureImpl_write(
        JNIEnv *env, jobject thiz,
        jlong handle, jint start_x, jint start_y, jint width, jint height, jobject buffer
) {
    auto* buffer_ptr = (uint8_t*) env->GetDirectBufferAddress(buffer);
    reinterpret_cast<open_gl::Texture*>(handle)->write(start_x, start_y, width, height, buffer_ptr);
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