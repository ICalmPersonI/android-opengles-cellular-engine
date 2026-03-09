#include <jni.h>
#include <GLES3/gl3.h>
#include <EGL/egl.h>
#include <android/log.h>
#include <sys/syscall.h>
#include <unistd.h>
#include <android/log.h>
#include <string>

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_Gl3Impl_glViewport(
        JNIEnv *env, jobject thiz,
        jfloat x, jfloat y, jfloat width, jfloat height
) {
    auto _x = static_cast<GLint>(x);
    auto _y = static_cast<GLint>(y);
    auto _width = static_cast<GLsizei>(width);
    auto _height = static_cast<GLsizei>(height);
    glViewport(_x, _y, _width, _height);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_Gl3Impl_glClear(JNIEnv *env, jobject thiz) {
    glEnable(GL_BLEND);
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

    glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_gl_1object_Gl3Impl_checkCurrentContext(JNIEnv *env, jobject thiz) {
    if (eglGetCurrentContext() == EGL_NO_CONTEXT) {
        __android_log_print(ANDROID_LOG_ERROR, "Gl3", "CONTEXT LOST tid=%ld", syscall(SYS_gettid));
    }
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_calmperson_impl_gl_gl_1object_Gl3Impl_getMaxTextureSize(JNIEnv *env, jobject thiz) {
    GLint maxTextureSize = 0;
    glGetIntegerv(GL_MAX_TEXTURE_SIZE, &maxTextureSize);
    return static_cast<jint>(maxTextureSize);
}