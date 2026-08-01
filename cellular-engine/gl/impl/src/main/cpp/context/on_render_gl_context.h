#ifndef CELLULARAUTOMATON_ON_RENDER_GL_CONTEXT_H
#define CELLULARAUTOMATON_ON_RENDER_GL_CONTEXT_H

#include <EGL/egl.h>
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
                EGLint error = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d eglGetDisplay failed! EGL error: 0x%4s", __FILE__, __LINE__, egl_error_to_string(error));
                abort();
            }
            __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGLDisplay acquired");

            EGLint major, minor;
            if (!eglInitialize(display, &major, &minor)) {
                EGLint error = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d eglInitialize failed! EGL error: 0x%4s", __FILE__, __LINE__, egl_error_to_string(error));
                abort();
            }
            __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGL initialized %d.%d", major, minor);
        }

        void choose_config() {
            EGLint num_configs;
            if (!eglChooseConfig(display, CONFIG_ATTRS, &config, 1, &num_configs) || num_configs == 0) {
                EGLint error = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d eglChooseConfig failed! EGL error: 0x%4s", __FILE__, __LINE__, egl_error_to_string(error));
                abort();
            }
            __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGLConfig chosen");
        }

        void release_window() {
            if (window) {
                ANativeWindow_release(window);
                window = nullptr;
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Window has been released");
            }
        }

    public:

        void initialize() {
            create_display();
            choose_config();
            create_context(EGL_NO_CONTEXT, TAG);
            create_pbuffer_surface(TAG);
            make_context_current(pbuffer_surface, TAG);
        }

        void attach_surface(ANativeWindow* a_native_window) {
            if (this->window == a_native_window) return;
            if (this->window) detach_surface();
            this->window = a_native_window;

            if (this->surface) destroy_surface();

            surface = eglCreateWindowSurface(display, config, this->window, nullptr);
            if (surface == EGL_NO_SURFACE) {
                EGLint error = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d eglCreateWindowSurface failed! EGL error: 0x%4s", __FILE__, __LINE__, egl_error_to_string(error));
                abort();
            }

            make_context_current(surface, TAG);

            __android_log_print(ANDROID_LOG_INFO, TAG.data(), "ANativeWindow(%p) as surface attached", window);
        }

        void detach_surface() {
            glFinish();
            eglWaitGL();

            make_context_current(pbuffer_surface, TAG);
            __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Surface has been switched into PBuffer");

            destroy_surface();

            release_window();
        }

        bool egl_swap_buffers() {
            if (eglSwapBuffers(display, surface)) {
                return true;
            }

            EGLint err = eglGetError();
            __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"eglSwapBuffers failed! Error: 0x%04x", err);
            return false;
        }

        [[nodiscard]] EGLDisplay get_display() {
            if (display == EGL_NO_DISPLAY) {
                EGLint err = eglGetError();
                __android_log_print(
                        ANDROID_LOG_ERROR, TAG.data(),
                        "%s:%d: Invalid EGLDisplay (EGL_NO_DISPLAY). Last error: 0x%04x (%s)",
                        __FILE__, __LINE__, err, egl_error_to_string(err)
                );
                abort();
            }
            return display;
        }

        [[nodiscard]] EGLContext get_context() {
            if (context == EGL_NO_CONTEXT) {
                EGLint err = eglGetError();
                __android_log_print(
                        ANDROID_LOG_ERROR, TAG.data(),
                        "%s:%d: Invalid EGLContext (EGL_NO_CONTEXT). Last error: 0x%04x (%s)",
                        __FILE__, __LINE__, err, egl_error_to_string(err)
                );
                abort();
            }
            return context;
        }

        [[nodiscard]] EGLConfig get_config() {
            if (config == nullptr) {
                EGLint err = eglGetError();
                __android_log_print(
                        ANDROID_LOG_ERROR, TAG.data(),
                        "%s:%d: Invalid EGLConfig (nullptr). Last error: 0x%04x (%s)",
                        __FILE__, __LINE__, err, egl_error_to_string(err)
                );
                abort();
            }
            return config;
        }

        ~OnRenderGlContext() override {
            const long tid = syscall(SYS_gettid);

            __android_log_print(ANDROID_LOG_DEBUG, TAG.data(),"Destructor running on thread ID: %ld", tid);

            glFinish();
            eglWaitGL();

            if (display == EGL_NO_DISPLAY) {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(),"Destroy called on uninitialized EGL context");

                eglReleaseThread();
                return;
            }

            // --- teardown ---
            EGLBoolean mc = eglMakeCurrent(display, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
            if (mc != EGL_TRUE) {
                EGLint err = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"eglMakeCurrent failed during teardown. EGL error: 0x%4s", egl_error_to_string(err));
            }
            destroy_surface();
            destroy_pbuffer_surface();
            destroy_context();
            release_window();

            // --- invariant check (debug safety net) ---
            bool unbound_ok =
                    eglGetCurrentContext() == EGL_NO_CONTEXT &&
                    eglGetCurrentSurface(EGL_READ) == EGL_NO_SURFACE &&
                    eglGetCurrentSurface(EGL_DRAW) == EGL_NO_SURFACE;

            bool destroyed_ok =
                    context == EGL_NO_CONTEXT &&
                    surface == EGL_NO_SURFACE &&
                    pbuffer_surface == EGL_NO_SURFACE &&
                    window == nullptr;

            bool invariant_ok = unbound_ok && destroyed_ok;

            if (!invariant_ok) {
                EGLint err = eglGetError();
                __android_log_print(
                        ANDROID_LOG_DEBUG,
                        TAG.data(),
                        "Lifecycle invariant violation detected after teardown\n"
                        "EGL state dump:\n"
                        "  Last EGL Error            = 0x%4s\n"
                        "  eglGetCurrentContext()    = %p (expected: EGL_NO_CONTEXT)\n"
                        "  eglGetCurrentSurface(R)   = %p (expected: EGL_NO_SURFACE)\n"
                        "  eglGetCurrentSurface(D)   = %p (expected: EGL_NO_SURFACE)\n"
                        "  context                   = %p (expected: EGL_NO_CONTEXT)\n"
                        "  surface                   = %p (expected: EGL_NO_SURFACE)\n"
                        "  pbuffer_surface           = %p (expected: EGL_NO_SURFACE)\n"
                        "  window                    = %p (expected: nullptr)\n",
                        egl_error_to_string(err),
                        eglGetCurrentContext(),
                        eglGetCurrentSurface(EGL_READ),
                        eglGetCurrentSurface(EGL_DRAW),
                        context,
                        surface,
                        pbuffer_surface,
                        window
                );
            } else {
                __android_log_print(ANDROID_LOG_DEBUG,TAG.data(),"Lifecycle check passed");
            }

            EGLBoolean rt = eglReleaseThread();
            if (rt != EGL_TRUE) {
                EGLint err = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"eglReleaseThread failed during teardown. EGL error: 0x%4s", egl_error_to_string(err));
            }

            EGLBoolean t = eglTerminate(display);
            if (t != EGL_TRUE) {
                EGLint err = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"eglTerminate failed during teardown. EGL error: 0x%4s", egl_error_to_string(err));
            }

            // --- reset state (after validation) ---
            display = EGL_NO_DISPLAY;
            surface = EGL_NO_SURFACE;
            pbuffer_surface = EGL_NO_SURFACE;
            context = EGL_NO_CONTEXT;
            window = nullptr;
            config = nullptr;

            __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Successfully destroyed");
        }
    };

}

#endif //CELLULARAUTOMATON_ON_RENDER_GL_CONTEXT_H
