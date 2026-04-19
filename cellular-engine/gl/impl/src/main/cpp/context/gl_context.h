#ifndef CELLULARAUTOMATON_GL_CONTEXT_H
#define CELLULARAUTOMATON_GL_CONTEXT_H

#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <android/log.h>
#include <string>
#include <sys/syscall.h>
#include <unistd.h>

namespace open_gl {

    class GlContext {
        inline static constexpr EGLint CONTEXT_ATTRS[] = {
                EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE
        };

    protected:

        static const char* egl_error_to_string(EGLint err) {
            switch (err) {
                case EGL_SUCCESS:             return "EGL_SUCCESS";
                case EGL_NOT_INITIALIZED:     return "EGL_NOT_INITIALIZED";
                case EGL_BAD_ACCESS:          return "EGL_BAD_ACCESS";
                case EGL_BAD_ALLOC:           return "EGL_BAD_ALLOC";
                case EGL_BAD_ATTRIBUTE:       return "EGL_BAD_ATTRIBUTE";
                case EGL_BAD_CONFIG:          return "EGL_BAD_CONFIG";
                case EGL_BAD_CONTEXT:         return "EGL_BAD_CONTEXT";
                case EGL_BAD_CURRENT_SURFACE: return "EGL_BAD_CURRENT_SURFACE";
                case EGL_BAD_DISPLAY:         return "EGL_BAD_DISPLAY";
                case EGL_BAD_MATCH:           return "EGL_BAD_MATCH";
                case EGL_BAD_NATIVE_PIXMAP:   return "EGL_BAD_NATIVE_PIXMAP";
                case EGL_BAD_NATIVE_WINDOW:   return "EGL_BAD_NATIVE_WINDOW";
                case EGL_BAD_PARAMETER:       return "EGL_BAD_PARAMETER";
                case EGL_BAD_SURFACE:         return "EGL_BAD_SURFACE";
                default:                      return "UNKNOWN_EGL_ERROR";
            }
        }

        static std::string get_current_thread_name() {
            char threadName[16] { };
            pthread_getname_np(pthread_self(), threadName, sizeof(threadName));
            return threadName;
        }

        EGLConfig config = nullptr;
        EGLContext context = EGL_NO_CONTEXT;
        EGLSurface surface = EGL_NO_SURFACE;
        EGLDisplay display = EGL_NO_DISPLAY;
        EGLSurface pbuffer_surface = EGL_NO_SURFACE;

        void create_context(EGLContext share_context, const std::string_view& tag) {
            context = eglCreateContext(display, config, share_context, CONTEXT_ATTRS);
            if (context == EGL_NO_CONTEXT) {
                EGLint error = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, tag.data(),"%s:%d eglCreateContext failed! EGL error: 0x%4s", __FILE__, __LINE__, egl_error_to_string(error));
                abort();
            }
            __android_log_print(ANDROID_LOG_INFO, tag.data(), "EGLContext created");
        }

        void create_pbuffer_surface(const std::string_view& tag) {
            EGLint attrs[] = { EGL_WIDTH, 1, EGL_HEIGHT, 1, EGL_NONE };
            pbuffer_surface = eglCreatePbufferSurface(display, config, attrs);
            if (pbuffer_surface == EGL_NO_SURFACE) {
                EGLint error = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, tag.data(),"%s:%d eglCreatePBufferSurface failed! EGL error: 0x%4s", __FILE__, __LINE__, egl_error_to_string(error));
                abort();
            }
            __android_log_print(ANDROID_LOG_INFO, tag.data(), "PBuffer surface created");
        }

        void destroy_pbuffer_surface() {
            if (pbuffer_surface != EGL_NO_SURFACE) {
                eglDestroySurface(display, pbuffer_surface);
                pbuffer_surface = EGL_NO_SURFACE;
            }
        }

        void destroy_context() {
            if (context != EGL_NO_CONTEXT) {
                eglDestroyContext(display, context);
                context = EGL_NO_CONTEXT;
            }
        }

        void destroy_surface() {
            if (surface != EGL_NO_SURFACE) {
                eglDestroySurface(display, surface);
                surface = EGL_NO_SURFACE;
            }
        }

        void make_context_current(EGLSurface& elg_surface, const std::string_view& tag) {
            if (!eglMakeCurrent(display, elg_surface, elg_surface, context)) {
                EGLint error = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, tag.data(),"%s:%d eglMakeCurrent failed! EGL error: 0x%4s", __FILE__, __LINE__, egl_error_to_string(error));
                abort();
            }

            EGLContext current = eglGetCurrentContext();
            auto current_thread_name = get_current_thread_name();
            if (current != context) {
                __android_log_print(ANDROID_LOG_ERROR, tag.data(),"%s:%d\nEGL context error: current thread '%s' does not have the expected EGL context bound", __FILE__, __LINE__, current_thread_name.data());
                abort();
            }

            __android_log_print(ANDROID_LOG_INFO, tag.data(),"%s", glGetString(GL_VERSION));
            __android_log_print(
                    ANDROID_LOG_INFO, tag.data(),
                    "EGL context bound to thread '%s' (tid=%ld): display=%p, context=%p, surface=%p, config=%p",
                    current_thread_name.c_str(),
                    syscall(SYS_gettid),
                    eglGetCurrentDisplay(),
                    eglGetCurrentContext(),
                    eglGetCurrentSurface(EGL_DRAW),
                    config
            );
        }

        virtual ~GlContext() = default;

    };
}

#endif //CELLULARAUTOMATON_GL_CONTEXT_H
