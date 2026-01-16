#include <jni.h>
#include "shader_program.h"


std::string jstring_to_string(JNIEnv *env, jstring str) {
    const char* chars = env->GetStringUTFChars(str, nullptr);
    if (!chars) throw std::runtime_error("Unable to cast shader string.");
    std::string result(chars);
    env->ReleaseStringUTFChars(str, chars);
    return result;
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_shader_1program_ShaderProgramImpl_create(
        JNIEnv *env, jobject thiz,
        jstring vertex_shader_str, jstring fragment_shader_str
) {
    std::string vertex_shader_c_str = jstring_to_string(env, vertex_shader_str);
    std::string fragment_shader_c_str = jstring_to_string(env, fragment_shader_str);

    return reinterpret_cast<jlong>(new open_gl::ShaderProgram(vertex_shader_c_str, fragment_shader_c_str));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_shader_1program_ShaderProgramImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::ShaderProgram*>(handle);
    delete obj;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_shader_1program_ShaderProgramImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    reinterpret_cast<open_gl::ShaderProgram*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_shader_1program_ShaderProgramImpl_setUniform1i(
        JNIEnv *env, jobject thiz,
        jlong handle, jstring k, jint v
) {
    auto key = jstring_to_string(env, k);
    auto value = static_cast<int32_t>(v);
    reinterpret_cast<open_gl::ShaderProgram*>(handle)->set_uniform_i(key, value);
}
extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_shader_1program_ShaderProgramImpl_setUniform2i(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jstring k, jint v1, jint v2
) {
    auto key = jstring_to_string(env, k);
    auto value1 = static_cast<int32_t>(v1);
    auto value2 = static_cast<int32_t>(v2);
    reinterpret_cast<open_gl::ShaderProgram*>(handle)->set_uniform_2i(key, value1, value2);
}