#include <jni.h>
#include "orthographic_camera.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::OrthographicCamera());
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_screenToWorld(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat screen_x, jfloat screen_y
) {
    glm::vec2 res = utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->unproject(static_cast<float>(screen_x), static_cast<float>(screen_y));

    uint32_t xBits;
    uint32_t yBits;
    memcpy(&xBits, &res.x, sizeof(float));
    memcpy(&yBits, &res.y, sizeof(float));

    return (static_cast<jlong>(xBits) << 32) | yBits;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_setToOrtho(
        JNIEnv *env, jobject thiz, jlong handle, jfloat viewport_width, jfloat viewport_height
) {
    utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->set_to_ortho(static_cast<float>(viewport_width), static_cast<float>(viewport_height));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_setBounds(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jfloat min_x, jfloat min_y, jfloat max_x, jfloat max_y
) {
    utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->set_bounds(min_x, min_y, max_x, max_y);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_setPosition(
        JNIEnv *env,jobject thiz, jlong handle, jfloat x, jfloat y
) {
    utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->set_position(static_cast<float>(x), static_cast<float>(y));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_setMaxZoom(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat value
) {
    utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->set_max_zoom(static_cast<float>(value));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_setZoom(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat value
) {
    utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->set_zoom(static_cast<float>(value));
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_zoom(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat scale_factor
) {
    float result = utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->zoom(static_cast<float>(scale_factor));
    return static_cast<jfloat>(result);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_move(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat delta_x, jfloat delta_y
) {
    utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->move(static_cast<float>(delta_x), static_cast<float>(delta_y));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getVisibleTiles(
        JNIEnv *env, jobject thiz, jlong handle, jint tile_size, jintArray jbuffer
) {
    auto* obj = utils::reinterpret_handle<open_gl::OrthographicCamera>(handle);
    auto bounds = obj->get_visible_tiles(static_cast<int32_t>(tile_size));

    jsize jbuffer_len = env->GetArrayLength(jbuffer);
    if (jbuffer_len != 4) {
        __android_log_print(
                ANDROID_LOG_ERROR,nullptr,
                "%s:%d Buffer size mismatch. Expected %zu elements, got %d.",
                __FILE__, __LINE__, 4, jbuffer_len
        );
        abort();
    }

    jint *buffer = env->GetIntArrayElements(jbuffer, nullptr);

    if (buffer == nullptr) {
        return;
    }

    for (jsize i = 0; i < jbuffer_len; i++) {
        buffer[i] = static_cast<jint>(bounds[i]);
    }

    env->ReleaseIntArrayElements(jbuffer, buffer, 0);
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getViewportWidth(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->get_viewport_width());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getViewportHeight(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->get_viewport_height());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getPositionX(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->get_camera_x());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getPositionY(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->get_camera_y());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getZoom(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->get_zoom());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getMinZoom(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(open_gl::OrthographicCamera::ZOOM_MIN_VALUE);
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getMaxZoom(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->get_max_zoom());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_update(
        JNIEnv *env, jobject thiz, jlong handle
) {
    utils::reinterpret_handle<open_gl::OrthographicCamera>(handle)->update();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    delete utils::reinterpret_handle<open_gl::OrthographicCamera>(handle);
}