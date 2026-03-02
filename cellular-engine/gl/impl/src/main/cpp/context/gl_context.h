#ifndef CELLULARAUTOMATON_GL_CONTEXT_H
#define CELLULARAUTOMATON_GL_CONTEXT_H

#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <android/log.h>
#include <string_view>
#include <sys/syscall.h>
#include <unistd.h>

namespace open_gl {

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

    class GlContext {
        inline static constexpr std::string_view TAG = "GlContext";
        inline static constexpr EGLint CONTEXT_ATTRS[] = {
                EGL_CONTEXT_CLIENT_VERSION, 3, EGL_NONE
        };

    protected:

        static std::string get_current_thread_name() {
            char threadName[16] { };
            pthread_getname_np(pthread_self(), threadName, sizeof(threadName));
            return threadName;
        }

        EGLConfig config = nullptr;
        EGLContext context = EGL_NO_CONTEXT;
        EGLSurface surface = EGL_NO_SURFACE;
        EGLDisplay display = EGL_NO_DISPLAY;

        void create_context(EGLContext share_context) {
            context = eglCreateContext(display, config, share_context, CONTEXT_ATTRS);
            if (context == EGL_NO_CONTEXT) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\neglCreateContext failed!", __FILE__, __LINE__);
                abort();
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "EGLContext created");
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

    public:

        void make_context_current() {
            if (!eglMakeCurrent(display, surface, surface, context)) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\neglMakeCurrent failed!", __FILE__, __LINE__);
                abort();
            } else {
                EGLContext current = eglGetCurrentContext();
                auto current_thread_name = get_current_thread_name();
                if (current != context) {
                    __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nContext is NOT current for thread: %s", __FILE__, __LINE__, get_current_thread_name().data());
                    abort();
                } else {
                    __android_log_print(ANDROID_LOG_INFO, TAG.data(),"%s", glGetString(GL_VERSION));
                    __android_log_print(
                            ANDROID_LOG_INFO, TAG.data(),
                            "EGLContext is current for thread: %s, Tid=%ld display=%p context=%p surface=%p config=%p",
                            get_current_thread_name().c_str(),
                            syscall(SYS_gettid),
                            eglGetCurrentDisplay(),
                            eglGetCurrentContext(),
                            eglGetCurrentSurface(EGL_DRAW),
                            config
                    );
                }
            }
        }

        virtual ~GlContext() = default;

    };
}

#endif //CELLULARAUTOMATON_GL_CONTEXT_H
