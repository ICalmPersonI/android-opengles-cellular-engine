#include <jni.h>
#include <GLES3/gl3.h>
#include <EGL/egl.h>
#include <android/log.h>
#include <sys/syscall.h>
#include <unistd.h>
#include <android/log.h>
#include <string>


constexpr static std::string_view TAG = "Gl3";

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_api_gl_Gl3_glViewport(
        JNIEnv *env, jclass clazz,
        jint x, jint y, jfloat width, jfloat height
) {
    auto _x = static_cast<GLint>(x);
    auto _y = static_cast<GLint>(y);
    auto w = static_cast<GLsizei>(width);
    auto h = static_cast<GLsizei>(height);
    glViewport(_x, _y, w, h);
    //__android_log_print(ANDROID_LOG_INFO, TAG.data(), "Set viewport (w=%d, h=%d)", w, h);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_api_gl_Gl3_glClear(JNIEnv *env, jclass clazz) {
    glEnable(GL_BLEND);
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

    glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_api_gl_Gl3_checkCurrentContext(JNIEnv *env, jclass clazz) {
    if (eglGetCurrentContext() == EGL_NO_CONTEXT) {
        __android_log_print(ANDROID_LOG_ERROR, "EGL", "CONTEXT LOST tid=%ld", syscall(SYS_gettid));
    }
}
extern "C"
JNIEXPORT jint JNICALL
Java_com_calmperson_api_gl_Gl3_getMaxTextureSize(JNIEnv *env, jclass clazz) {
    GLint maxTextureSize = 0;
    glGetIntegerv(GL_MAX_TEXTURE_SIZE, &maxTextureSize);
    return static_cast<jint>(maxTextureSize);
}