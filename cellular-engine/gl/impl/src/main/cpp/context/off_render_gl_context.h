
#ifndef CELLULARAUTOMATON_OFF_RENDER_GL_CONTEXT_H
#define CELLULARAUTOMATON_OFF_RENDER_GL_CONTEXT_H

#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <string_view>
#include "gl_context.h"

namespace open_gl {

    class OffRenderGlContext : public GlContext {

        inline static constexpr std::string_view TAG = "OffRenderGlContext";

    public:

        void initialize(EGLDisplay display, EGLContext context, EGLConfig config) {
            this->display = display;
            this->config = config;

            create_context(context, TAG);
            create_pbuffer_surface(TAG);
            make_context_current(pbuffer_surface, TAG);
        }

        ~OffRenderGlContext() override {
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

            // --- invariant check (debug safety net) ---
            bool unbound_ok =
                    eglGetCurrentContext() == EGL_NO_CONTEXT &&
                    eglGetCurrentSurface(EGL_READ) == EGL_NO_SURFACE &&
                    eglGetCurrentSurface(EGL_DRAW) == EGL_NO_SURFACE;

            bool destroyed_ok =
                    context == EGL_NO_CONTEXT &&
                    surface == EGL_NO_SURFACE &&
                    pbuffer_surface == EGL_NO_SURFACE;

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
                        "  pbuffer_surface           = %p (expected: EGL_NO_SURFACE)\n",
                        egl_error_to_string(err),
                        eglGetCurrentContext(),
                        eglGetCurrentSurface(EGL_READ),
                        eglGetCurrentSurface(EGL_DRAW),
                        context,
                        surface,
                        pbuffer_surface
                );
            } else {
                __android_log_print(ANDROID_LOG_DEBUG,TAG.data(),"Lifecycle check passed");
            }

            EGLBoolean rt = eglReleaseThread();
            if (rt != EGL_TRUE) {
                EGLint err = eglGetError();
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"eglReleaseThread failed during teardown. EGL error: 0x%4s", egl_error_to_string(err));
            }

            // --- reset state (after validation) ---
            display = EGL_NO_DISPLAY;
            surface = EGL_NO_SURFACE;
            pbuffer_surface = EGL_NO_SURFACE;
            context = EGL_NO_CONTEXT;
            config = nullptr;

            __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Successfully destroyed");
        }

    };
}

#endif //CELLULARAUTOMATON_OFF_RENDER_GL_CONTEXT_H
