#ifndef CELLULARAUTOMATON_ON_RENDER_GL_CONTEXT_H
#define CELLULARAUTOMATON_ON_RENDER_GL_CONTEXT_H

#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <stdexcept>
#include <string>
#include <android/log.h>
#include <string_view>
#include <android/native_window_jni.h>
#include <sys/syscall.h>
#include <unistd.h>
#include "gl_context.h"

namespace open_gl {

    class OnRenderGlContext : public GlContext {
        inline static constexpr std::string_view TAG = "OnRenderGlContext";
        inline static constexpr EGLint CONFIG_ATTRS[] = {
                EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
                EGL_SURFACE_TYPE, EGL_PBUFFER_BIT | EGL_WINDOW_BIT,
                EGL_RED_SIZE, 8,
                EGL_GREEN_SIZE, 8,
                EGL_BLUE_SIZE, 8,
                EGL_ALPHA_SIZE, 8,
                EGL_NONE
        };

        ANativeWindow* window = nullptr;

        void create_display() {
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
        }

        void choose_config() {
            EGLint num_configs;
            if (!eglChooseConfig(display, CONFIG_ATTRS, &config, 1, &num_configs) || num_configs == 0) {
                throw std::runtime_error("eglChooseConfig failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGLConfig chosen");
            }
        }

    public:

        void initialize() {
            create_display();
            choose_config();
            create_context(EGL_NO_CONTEXT);
        }

        void set_surface(ANativeWindow* window) {
            this->window = window;
            surface = eglCreateWindowSurface(display, config, window, nullptr);
            if (surface == EGL_NO_SURFACE) {
                throw std::runtime_error("eglCreateWindowSurface failed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "ANativeWindow as surface attached");
            }
        }

        void egl_swap_buffers() {
            if (!eglSwapBuffers(display, surface)) { eglGetError(); }
        }

        [[nodiscard]] EGLDisplay get_display() {
            if (display == EGL_NO_DISPLAY) {
                throw std::runtime_error("EGLDisplay is not read.");
            }
            return display;
        }

        [[nodiscard]] EGLContext get_context() {
            if (context == EGL_NO_CONTEXT) {
                throw std::runtime_error("EGLContext is not read.");
            }
            return context;
        }

        [[nodiscard]] EGLConfig get_config() {
            return config;
        }

        ~OnRenderGlContext() override {
            if (display != EGL_NO_DISPLAY) {
                eglMakeCurrent(display, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
                destroy_surface();
                destroy_context();
            }
            if (window) {
                ANativeWindow_release(window);
                window = nullptr;
            }
        }
    };

}

#endif //CELLULARAUTOMATON_ON_RENDER_GL_CONTEXT_H
