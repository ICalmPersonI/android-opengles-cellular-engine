#ifndef CELLULARAUTOMATON_OPEN_GL_CONTEXT_H
#define CELLULARAUTOMATON_OPEN_GL_CONTEXT_H

#include <stdexcept>
#include <GLES3/gl3.h>
#include <EGL/egl.h>
#include <android/log.h>

namespace open_gl {
    class OpenGlContext {
        constexpr static char TAG = *"OpenGlContext";
        constexpr static EGLint CONFIG_ATTRS[] = {
                EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
                EGL_SURFACE_TYPE, EGL_PBUFFER_BIT | EGL_WINDOW_BIT,
                EGL_RED_SIZE, 8,
                EGL_GREEN_SIZE, 8,
                EGL_BLUE_SIZE, 8,
                EGL_ALPHA_SIZE, 8,
                EGL_NONE
        };
        constexpr static EGLint CONTEXT_ATTRS[] = {
                EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE
        };
        constexpr static EGLint P_BUFFER_ATTRS[] = {
                EGL_WIDTH, 1, EGL_HEIGHT, 1, EGL_NONE
        };

        EGLDisplay display;
        EGLContext context;
        EGLSurface p_buffer;

        GLint max_texture_size;

    public:
        explicit OpenGlContext() {

            display = eglGetDisplay(EGL_DEFAULT_DISPLAY);
            if (display == EGL_NO_DISPLAY) {
                throw std::runtime_error("eglGetDisplay failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, &TAG, "EGLDisplay acquired");
            }

            EGLint major, minor;
            if (!eglInitialize(display, &major, &minor)) {
                throw std::runtime_error("eglInitialize failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, &TAG, "EGL initialized %d.%d", major, minor);
            }

            EGLint num_configs;
            EGLConfig config;
            if (!eglChooseConfig(display, CONFIG_ATTRS, &config, 1, &num_configs) || num_configs == 0) {
                throw std::runtime_error("eglChooseConfig failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, &TAG, "EGLConfig chosen");
            }

            context = eglCreateContext(display, config, EGL_NO_CONTEXT, CONTEXT_ATTRS);
            if (context == EGL_NO_CONTEXT) {
                throw std::runtime_error("eglCreateContext failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, &TAG, "EGLContext created");
            }

            p_buffer = eglCreatePbufferSurface(display, config, P_BUFFER_ATTRS);
            if (p_buffer == EGL_NO_SURFACE) {
                throw std::runtime_error("eglCreatePbufferSurface failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, &TAG, "PBuffer surface created");
            }

            if (!eglMakeCurrent(display, p_buffer, p_buffer, context)) {
                throw std::runtime_error("eglMakeCurrent failed");
            } else {
                EGLContext current = eglGetCurrentContext();
                if (current != context) {
                    throw std::runtime_error("Context is NOT current");
                } else {
                    __android_log_print(ANDROID_LOG_INFO, &TAG,"Context is current for this thread");
                }
            }

            EGLint err = eglGetError();
            if (err != EGL_SUCCESS) {
                throw std::runtime_error("EGL error after init: 0x%x");
            }

            glGetIntegerv(GL_MAX_TEXTURE_SIZE, &max_texture_size);
        }

        void setViewport(GLint x, GLint y, GLsizei width, GLsizei height) {
            glViewport(x, y, width, height);
        }

        [[nodiscard]] uint32_t get_max_texture_size() const {
            return max_texture_size;
        }

        ~OpenGlContext() {
            eglMakeCurrent(display, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
            eglDestroySurface(display, p_buffer);
            eglDestroyContext(display, context);
        }
    };
}

#endif //CELLULARAUTOMATON_OPEN_GL_CONTEXT_H
