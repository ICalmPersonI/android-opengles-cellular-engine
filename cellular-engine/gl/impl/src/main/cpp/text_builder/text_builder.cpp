#include "text_builder.h"
#include <jni.h>

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_text_1builder_TextBuilderImpl_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new open_gl::TextBuilder());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_text_1builder_TextBuilderImpl_build(
        JNIEnv *env, jobject thiz, jlong handle, jstring jstr, jlong texture_handle
) {
    const char* chars = env->GetStringUTFChars(jstr, nullptr);
    if (!chars) throw std::runtime_error("Unable to draw string.");
    std::string str(chars);
    env->ReleaseStringUTFChars(jstr, chars);

    auto texture = reinterpret_cast<open_gl::Texture*>(texture_handle);
    reinterpret_cast<open_gl::TextBuilder*>(handle)->build(str, texture);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_text_1builder_TextBuilderImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto *obj = reinterpret_cast<open_gl::TextBuilder*>(handle);
    delete obj;
}