#include <jni.h>
#include "frame_buffer_object.h"

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_create(JNIEnv *env, jobject thiz) {
    return reinterpret_cast<jlong>(new open_gl::FrameBufferObject());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_bind(
        JNIEnv *env, jobject thiz,jlong handle
) {
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->bind();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_attachTexture(
        JNIEnv *env, jobject thiz,
        jlong handle, jlong texture_handle
) {
    auto texture = reinterpret_cast<open_gl::Texture*>(texture_handle);
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->attachTexture(texture);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_read(
        JNIEnv *env, jobject thiz, jlong handle,
        jint x_offset, jint y_offset,
        jint width, jint height,
        jint format, jint type,
        jobject buffer
) {
    GLenum _type;
    switch (type) {
        case 0: {
            _type = GL_UNSIGNED_INT;
            break;
        }
        default: {
            throw std::runtime_error("Invalid type.");
        }
    }

    GLenum _format;
    switch (format) {
        case 0: {
            _format = GL_RED_INTEGER;
            break;
        }
        case 1: {
            _format = GL_RGBA_INTEGER;
            break;
        }
        default: {
            throw std::runtime_error("Invalid format.");
        }
    }

    auto* buffer_ptr = (uint32_t*) env->GetDirectBufferAddress(buffer);
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->read(
            static_cast<GLint>(x_offset), static_cast<GLint>(y_offset),
            static_cast<GLsizei>(width), static_cast<GLsizei>(height),
            _format, _type,
            buffer_ptr
    );
}


extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_copy(
        JNIEnv *env, jobject thiz, jlong handle,
        jint src_x, jint src_y,
        jint dst_x, jint dst_y,
        jint width, jint height
) {
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->copy(
       static_cast<GLint>(src_x),static_cast<GLint>(src_y),
       static_cast<GLint>(dst_x),static_cast<GLint>(dst_y),
       static_cast<GLint>(width),static_cast<GLint>(height)
    );
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_fill(
        JNIEnv *env, jobject thiz, jlong handle, jbyte value
) {
    reinterpret_cast<open_gl::FrameBufferObject*>(handle)->fill(static_cast<uint8_t>(value));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_frame_1buffer_1object_FrameBufferObjectImpl_destroy(
        JNIEnv *env, jobject thiz,jlong handle
) {
    auto *obj = reinterpret_cast<open_gl::FrameBufferObject*>(handle);
    delete obj;
}