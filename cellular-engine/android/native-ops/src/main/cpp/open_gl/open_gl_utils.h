#include <stdexcept>
#include <GLES3/gl3.h>
#include <EGL/egl.h>
#include <android/log.h>
#include "../shared_constants.h"

#ifndef CELLULARAUTOMATON_OPEN_GL_UTILS_H
#define CELLULARAUTOMATON_OPEN_GL_UTILS_H

static void check_gl_error(const char* location) {
    GLenum err;
    while ((err = glGetError()) != GL_NO_ERROR) {
        switch (err) {
            case GL_INVALID_ENUM:
                printf("GL Error at %s: GL_INVALID_ENUM\n", location);
                break;
            case GL_INVALID_VALUE:
                printf("GL Error at %s: GL_INVALID_VALUE\n", location);
                break;
            case GL_INVALID_OPERATION:
                printf("GL Error at %s: GL_INVALID_OPERATION\n", location);
                break;
            case GL_OUT_OF_MEMORY:
                printf("GL Error at %s: GL_OUT_OF_MEMORY\n", location);
                break;
            default:
                printf("GL Error at %s: 0x%X\n", location, err);
                break;
        }
    }
}

class Texture {
    constexpr static const char TAG = *"Texture";

    GLuint handle;
    GLenum format;

    GLsizei size;
public:

    explicit Texture(GLsizei size, GLint internal_format, GLenum format) : size(size), format(format) {
        glGenTextures(1, &handle);
        glBindTexture(GL_TEXTURE_2D, handle);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexImage2D(GL_TEXTURE_2D, 0, internal_format, size, size, 0, format, GL_UNSIGNED_BYTE, nullptr);
    }

    void bind() const {
        glBindTexture(GL_TEXTURE_2D, handle);
    }

    void fill(const uint8_t* src) const {
        glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, size, size, format, GL_UNSIGNED_BYTE, src);
    }

    [[nodiscard]] GLuint get_handle() const {
        return handle;
    }

    [[nodiscard]] GLsizei get_size() const {
        return size;
    }

    ~Texture() {
        glDeleteTextures(1, &handle);
    }
};

class FrameBufferObject {
    constexpr static const char TAG = *"FrameBufferObject";

    GLuint handle;
    Texture texture;

public:
    explicit FrameBufferObject(GLsizei size, GLint internal_format, GLenum format) : texture(Texture(size, internal_format, format)) {
        glGenFramebuffers(1, &handle);
        glBindFramebuffer(GL_FRAMEBUFFER, handle);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D,
                               texture.get_handle(), 0);

        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            throw std::runtime_error("Fbo has not been created!");
        }
    }

    void read(uint8_t* dst) const {
        GLsizei size = texture.get_size();
        glReadPixels(0, 0, size, size, GL_RED_INTEGER, GL_UNSIGNED_BYTE, dst);
    }

    void bind() const {
        glBindFramebuffer(GL_FRAMEBUFFER, handle);
    }

    ~FrameBufferObject() {
        glDeleteFramebuffers(1, &handle);
    }
};

class ShaderProgram {
    constexpr static const char TAG = *"ShaderProgram";

    GLuint program;

    static GLuint compile_shader(GLenum type, const char* src) {
        GLuint shader = glCreateShader(type);
        glShaderSource(shader, 1, &src, nullptr);
        glCompileShader(shader);
        GLint status;
        glGetShaderiv(shader, GL_COMPILE_STATUS, &status);
        if (!status) {
            char log[512];
            glGetShaderInfoLog(shader, 512, nullptr, log);
            throw std::runtime_error(log);
        }
        return shader;
    }

public:
    explicit ShaderProgram(const char* vertex_shader_src, const char* fragment_shader_src) {
        GLuint vertex_shader = compile_shader(GL_VERTEX_SHADER, vertex_shader_src);
        GLuint fragment_shader = compile_shader(GL_FRAGMENT_SHADER, fragment_shader_src);

        program = glCreateProgram();
        glAttachShader(program, vertex_shader);
        glAttachShader(program, fragment_shader);
        glLinkProgram(program);
    }

    void bind() const {
        glUseProgram(program);
    }

    void set_uniform_i(const char* key, int value) {
        glUniform1i(glGetUniformLocation(program, key), value);
    }

    ~ShaderProgram() {
        glDeleteProgram(program);
    }
};

class NDC {
    constexpr static float VERTICES[] = {
            -1, -1, // v0: BL
            1, -1, // v1: BR
            1,  1, // v2: TR
            -1,  1  // v3: TL
    };
    constexpr static short INDICES[] = { 0,1,3,2 };

    GLuint vao, vbo, ebo;

public:
    explicit NDC() {
        glGenVertexArrays(1, &vao);
        glGenBuffers(1, &vbo);
        glGenBuffers(1, &ebo);

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, sizeof(VERTICES), VERTICES, GL_STATIC_DRAW);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, sizeof(INDICES), INDICES, GL_STATIC_DRAW);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, GL_FALSE, 2 * sizeof(float), nullptr);
    }

    void bind() const {
        glBindVertexArray(vao);
    }

    static void compute() {
        glDrawElements(GL_TRIANGLE_STRIP, 4, GL_UNSIGNED_SHORT, nullptr);
    }

    ~NDC() {
        glDeleteVertexArrays(1, &vao);
        glDeleteBuffers(1, &vbo);
        glDeleteBuffers(1, &ebo);
    }

};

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
    }

    ~OpenGlContext() {
        eglMakeCurrent(display, EGL_NO_SURFACE, EGL_NO_SURFACE, EGL_NO_CONTEXT);
        eglDestroySurface(display, p_buffer);
        eglDestroyContext(display, context);
    }
};

#endif //CELLULARAUTOMATON_OPEN_GL_UTILS_H
