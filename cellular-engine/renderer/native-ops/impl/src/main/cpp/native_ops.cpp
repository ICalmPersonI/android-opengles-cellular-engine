#include <jni.h>
#include <string>
#include <cassert>
#include "text_builder/text_builder.h"

inline jobject create_uint8_buffer(JNIEnv *env, uint8_t* buffer, uint32_t size) {
    jclass cls = env->FindClass("com/calmperson/uint8_buffer/impl/Uint8BufferImpl");
    jmethodID constructor = env->GetMethodID(cls, "<init>", "(JI)V");
    return env->NewObject(cls, constructor, reinterpret_cast<jlong>(buffer), static_cast<jint>(size));
}

extern "C"
JNIEXPORT jobject JNICALL
Java_com_calmperson_renderer_native_1ops_impl_TextBuilderImpl_buildText(
        JNIEnv *env, jobject thiz,
        jstring jstr
) {
    const char* chars = env->GetStringUTFChars(jstr, nullptr);
    assert(chars && "Unable to draw string.");
    std::string str(chars);
    env->ReleaseStringUTFChars(jstr, chars);

    auto pair = TextBuilder::build(str);
    auto arr = pair.first;
    auto size = pair.second;

    return create_uint8_buffer(env,arr, size);
}