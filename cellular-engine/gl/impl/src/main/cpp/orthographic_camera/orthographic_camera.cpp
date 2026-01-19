#include <jni.h>
#include "orthographic_camera.h"


extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_screenToWorld(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat screen_x, jfloat screen_y
) {
    glm::vec2 res = reinterpret_cast<open_gl::OrthographicCamera*>(handle)->unproject(screen_x, screen_y);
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
    reinterpret_cast<open_gl::OrthographicCamera*>(handle)->set_to_ortho(viewport_width, viewport_height);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_setPosition(
        JNIEnv *env,jobject thiz, jlong handle, jfloat x, jfloat y
) {
    reinterpret_cast<open_gl::OrthographicCamera*>(handle)->set_position(x, y);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_zoom(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat scale_factor
) {
    auto *obj = reinterpret_cast<open_gl::OrthographicCamera*>(handle);
    obj->zoom(scale_factor);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_move(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat delta_x, jfloat delta_y
) {
    auto *obj = reinterpret_cast<open_gl::OrthographicCamera*>(handle);
    obj->move(delta_x, delta_y);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_setViewport(
        JNIEnv *env, jobject thiz,
        jlong handle, jfloat width, jfloat height
) {
    auto *obj = reinterpret_cast<open_gl::OrthographicCamera*>(handle);
    obj->set_viewport(width, height);
}

extern "C"
JNIEXPORT jintArray JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getVisibleTiles(
        JNIEnv *env, jobject thiz, jlong handle, jint tile_size
) {
    auto* obj = reinterpret_cast<open_gl::OrthographicCamera*>(handle);
    auto bounds = obj->get_visible_tiles(static_cast<int32_t>(tile_size));
    jint data[] = {bounds[0], bounds[1], bounds[2], bounds[3]};

    jintArray arr = env->NewIntArray(4);
    env->SetIntArrayRegion(arr, 0, 4, data);
    return arr;
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getViewportWidth(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(reinterpret_cast<open_gl::OrthographicCamera*>(handle)->get_viewport_width());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getViewportHeight(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(reinterpret_cast<open_gl::OrthographicCamera*>(handle)->get_viewport_height());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getPositionX(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(reinterpret_cast<open_gl::OrthographicCamera*>(handle)->get_camera_x());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getPositionY(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(reinterpret_cast<open_gl::OrthographicCamera*>(handle)->get_camera_y());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getZoom(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return static_cast<jfloat>(reinterpret_cast<open_gl::OrthographicCamera*>(handle)->get_zoom());
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getMinZoom(
        JNIEnv *env, jobject thiz
) {
    return static_cast<jfloat>(open_gl::OrthographicCamera::MIN_ZOOM);
}

extern "C"
JNIEXPORT jfloat JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_getMaxZoom(
        JNIEnv *env, jobject thiz
) {
    return static_cast<jfloat>(open_gl::OrthographicCamera::MAX_ZOOM);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_update(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<open_gl::OrthographicCamera*>(handle)->update();
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::OrthographicCamera());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_camera_OrthographicCameraImpl_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    auto *obj = reinterpret_cast<open_gl::OrthographicCamera*>(handle);
    delete obj;
}