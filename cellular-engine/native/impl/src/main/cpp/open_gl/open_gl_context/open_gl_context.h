#ifndef CELLULARAUTOMATON_OPEN_GL_CONTEXT_H
#define CELLULARAUTOMATON_OPEN_GL_CONTEXT_H

#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <stdexcept>
#include <android/log.h>
#include <string_view>
#include <android/native_window_jni.h>

namespace open_gl {

    class OpenGlContext {
        inline static constexpr std::string_view TAG = "OpenGlContext";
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

        EGLConfig config;

        EGLDisplay display;
        EGLContext context;
        EGLSurface surface;

        ANativeWindow* window = nullptr;

    public:

        static std::string_view glErrorToString(GLenum err) {
            switch (err) {
                case GL_NO_ERROR: return "GL_NO_ERROR";
                case GL_INVALID_ENUM: return "GL_INVALID_ENUM";
                case GL_INVALID_VALUE: return "GL_INVALID_VALUE";
                case GL_INVALID_OPERATION: return "GL_INVALID_OPERATION";
                case GL_INVALID_FRAMEBUFFER_OPERATION: return "GL_INVALID_FRAMEBUFFER_OPERATION";
                case GL_OUT_OF_MEMORY: return "GL_OUT_OF_MEMORY";
                default: return "UNKNOWN_ERROR";
            }
        }

        void initialize() {
            display = eglGetDisplay(EGL_DEFAULT_DISPLAY);
            if (display == EGL_NO_DISPLAY) {
                throw std::runtime_error("eglGetDisplay failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGLDisplay acquired");
            }

            EGLint major, minor;
            if (!eglInitialize(display, &major, &minor)) {
                throw std::runtime_error("eglInitialize failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGL initialized %d.%d", major, minor);
            }

            EGLint num_configs;
            if (!eglChooseConfig(display, CONFIG_ATTRS, &config, 1, &num_configs) || num_configs == 0) {
                throw std::runtime_error("eglChooseConfig failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGLConfig chosen");
            }

            context = eglCreateContext(display, config, EGL_NO_CONTEXT, CONTEXT_ATTRS);
            if (context == EGL_NO_CONTEXT) {
                throw std::runtime_error("eglCreateContext failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGLContext created");
            }

            EGLint err = eglGetError();
            if (err != EGL_SUCCESS) {
                throw std::runtime_error("EGL error after init: 0x%x");
            }

        }

        void set_pixel_buffer_surface() {
            EGLint attrs[] = { EGL_WIDTH, 1, EGL_HEIGHT, 1, EGL_NONE };
            surface = eglCreatePbufferSurface(display, config, attrs);
            if (surface == EGL_NO_SURFACE) {
                throw std::runtime_error("eglCreatePBufferSurface failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "PixelBuffer surface created");
            }

            if (!eglMakeCurrent(display, surface, surface, context)) {
                throw std::runtime_error("eglMakeCurrent failed");
            } else {
                EGLContext current = eglGetCurrentContext();
                if (current != context) {
                    throw std::runtime_error("Context is NOT current");
                } else {
                    __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Context is current for this thread");
                }
            }

            __android_log_print(ANDROID_LOG_INFO, TAG.data(),"%s", glGetString(GL_VERSION));
        }

        void set_surface(ANativeWindow* window) {
            this->window = window;
            surface = eglCreateWindowSurface(display, config, window, nullptr);
            if (surface == EGL_NO_SURFACE) {
                throw std::runtime_error("eglCreateWindowSurface failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "PBuffer surface created");
            }

            if (!eglMakeCurrent(display, surface, surface, context)) {
                throw std::runtime_error("eglMakeCurrent failed");
            } else {
                EGLContext current = eglGetCurrentContext();
                if (current != context) {
                    throw std::runtime_error("Context is NOT current");
                } else {
                    __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Context is current for this thread");
                }
            }

            __android_log_print(ANDROID_LOG_INFO, TAG.data(),"%s", glGetString(GL_VERSION));
        }

        void egl_swap_buffers() {
            eglSwapBuffers(display, surface);
        }

        ~OpenGlContext() {
            if (display != EGL_NO_DISPLAY) {
                eglMakeCurrent(display,EGL_NO_SURFACE,EGL_NO_SURFACE,EGL_NO_CONTEXT);

                if (surface != EGL_NO_SURFACE) {
                    eglDestroySurface(display, surface);
                }

                if (context != EGL_NO_CONTEXT) {
                    eglDestroyContext(display, context);
                }

                eglTerminate(display);
            }

            if (window) {
                ANativeWindow_release(window);
                window = nullptr;
            }

        }
    };
}

#endif //CELLULARAUTOMATON_OPEN_GL_CONTEXT_H
