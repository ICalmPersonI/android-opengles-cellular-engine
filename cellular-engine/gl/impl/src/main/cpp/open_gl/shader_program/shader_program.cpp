#include <jni.h>
#include "shader_program.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_shader_1program_ShaderProgramImpl_create(
        JNIEnv *env, jobject thiz,
        jstring vertex_shader_str, jstring fragment_shader_str
) {
    auto get_string = [&](jstring str) -> std::string {
        const char* chars = env->GetStringUTFChars(str, nullptr);
        if (!chars) throw std::runtime_error("Unable to cast shader string.");
        std::string result(chars);
        env->ReleaseStringUTFChars(str, chars);
        return result;
    };

    std::string vertex_shader_c_str = get_string(vertex_shader_str);
    std::string fragment_shader_c_str = get_string(fragment_shader_str);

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