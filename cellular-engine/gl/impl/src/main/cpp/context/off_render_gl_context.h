
#ifndef CELLULARAUTOMATON_OFF_RENDER_GL_CONTEXT_H
#define CELLULARAUTOMATON_OFF_RENDER_GL_CONTEXT_H

#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <string_view>
#include "gl_context.h"

namespace open_gl {

    class OffRenderGlContext : public GlContext {
        inline static constexpr std::string_view TAG = "OffRenderGlContext";

        void create_pixel_buffer(EGLDisplay display) {
            EGLint attrs[] = { EGL_WIDTH, 1, EGL_HEIGHT, 1, EGL_NONE };
            surface = eglCreatePbufferSurface(display, config, attrs);
            if (surface == EGL_NO_SURFACE) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\neglCreatePBufferSurface failed!", __FILE__, __LINE__);
                abort();
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "PixelBuffer surface created");
            }
        }

    public:

        void initialize(EGLDisplay display, EGLContext context, EGLConfig config) {
            this->display = display;
            this->config = config;

            create_context(context);
            create_pixel_buffer(display);
        }

        ~OffRenderGlContext() override {
            if (display != EGL_NO_DISPLAY) {
                eglMakeCurrent(display, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
                destroy_surface();
                destroy_context();
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "OffRenderGlContext has been destroyed");
            } else {
                __android_log_print(ANDROID_LOG_INFO, TAG.data(), "Destroy called on uninitialized context");
            }
        }

    };
}

#endif //CELLULARAUTOMATON_OFF_RENDER_GL_CONTEXT_H
