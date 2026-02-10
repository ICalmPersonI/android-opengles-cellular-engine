#include <jni.h>
#include <string>
#include <cassert>
#include "text_builder/text_builder.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_render_native_1ops_impl_TextBuilderImpl_buildText(
        JNIEnv *env, jobject thiz,
        jstring jstr
) {
    const char* chars = env->GetStringUTFChars(jstr, nullptr);
    assert(chars && "Unable to draw string.");
    std::string str(chars);
    env->ReleaseStringUTFChars(jstr, chars);

    return reinterpret_cast<jlong>(TextBuilder::build(str));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_render_native_1ops_impl_TextBuilderImpl_delete(
        JNIEnv *env, jobject thiz, jlong text_buffer_ptr
) {
    auto ptr = static_cast<uintptr_t>(text_buffer_ptr);
    assert(ptr && "Native handle is null.");
    delete[] reinterpret_cast<uint8_t*>(ptr);
}