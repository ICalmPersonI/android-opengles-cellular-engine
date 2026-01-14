#include <jni.h>
#include "fence.h"

namespace open_gl {

}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_fence_FenceImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::Fence());
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_calmperson_impl_gl_fence_FenceImpl_isComplete(JNIEnv *env, jobject thiz, jlong handle, jlong timeout) {
    auto res = reinterpret_cast<open_gl::Fence*>(handle)->is_complete(static_cast<GLint64>(timeout));
    return static_cast<jboolean>(res);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_fence_FenceImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::Fence*>(handle);
    delete obj;
}