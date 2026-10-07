#include <jni.h>
#include "shader_program.h"
#include "../orthographic_camera/orthographic_camera.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_create(
        JNIEnv *env, jobject thiz,
        jstring vertex_shader_str, jstring fragment_shader_str
) {
    std::string vertex_shader_c_str = utils::jstring_to_string(env, vertex_shader_str);
    std::string fragment_shader_c_str = utils::jstring_to_string(env, fragment_shader_str);
    return reinterpret_cast<jlong>(new open_gl::ShaderProgram(vertex_shader_c_str, fragment_shader_c_str));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_bind(JNIEnv *env, jobject thiz, jlong handle) {
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform1i(
        JNIEnv *env, jobject thiz,
        jlong handle, jstring k, jint v
) {
    auto key = utils::jstring_to_string(env, k);
    auto value = static_cast<GLint>(v);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_i(key, value);
}
extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform1iOptional(
        JNIEnv *env, jobject thiz,
        jlong handle, jstring k, jint v
) {
    auto key = utils::jstring_to_string(env, k);
    auto value = static_cast<GLint>(v);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_i_optional(key, value);
}
extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform2i(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jstring k, jint v1, jint v2
) {
    auto key = utils::jstring_to_string(env, k);
    auto value1 = static_cast<GLint>(v1);
    auto value2 = static_cast<GLint>(v2);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_2i(key,value1,value2);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform2iOptional(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jstring k, jint v1, jint v2
) {
    auto key = utils::jstring_to_string(env, k);
    auto value1 = static_cast<GLint>(v1);
    auto value2 = static_cast<GLint>(v2);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_2i_optional(key, value1, value2);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform1ui(
        JNIEnv *env, jobject thiz, jlong handle,
        jstring k, jint v1
) {
    auto key = utils::jstring_to_string(env, k);
    auto value = static_cast<GLuint>(v1);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_ui(key, value);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform1uiOptional(
        JNIEnv *env, jobject thiz, jlong handle,
        jstring k, jint v1
) {
    auto key = utils::jstring_to_string(env, k);
    auto value = static_cast<GLuint>(v1);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_ui_optional(key, value);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform1f(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jstring k, jfloat v1
) {
    auto key = utils::jstring_to_string(env, k);
    auto value1 = static_cast<GLfloat>(v1);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_f(key, value1);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform2f(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jstring k, jfloat v1, jfloat v2
) {
    auto key = utils::jstring_to_string(env, k);
    auto value1 = static_cast<GLfloat>(v1);
    auto value2 = static_cast<GLfloat>(v2);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_2f(key,value1,value2);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniform4f(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jstring k, jfloat v1, jfloat v2, jfloat v3, jfloat v4
) {
    auto key = utils::jstring_to_string(env, k);
    auto value1 = static_cast<GLfloat>(v1);
    auto value2 = static_cast<GLfloat>(v2);
    auto value3 = static_cast<GLfloat>(v3);
    auto value4 = static_cast<GLfloat>(v4);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_4f(key, value1, value2, value3, value4);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_setUniformProjMat(
        JNIEnv *env,jobject thiz,
        jlong handle,
        jstring k, jlong camera_handle
) {
    auto key = utils::jstring_to_string(env, k);
    auto camera = reinterpret_cast<open_gl::OrthographicCamera*>(camera_handle);
    utils::reinterpret_handle<open_gl::ShaderProgram>(handle)->set_uniform_proj_mat(key, camera->get_combined());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_shader_1program_ShaderProgramImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    delete utils::reinterpret_handle<open_gl::ShaderProgram>(handle);
}