#ifndef CELLULARAUTOMATON_SHADER_PROGRAM_H
#define CELLULARAUTOMATON_SHADER_PROGRAM_H

#include <GLES3/gl3.h>
#include "glm/mat4x4.hpp"
#include "glm/gtc/type_ptr.hpp"
#include <sstream>
#include <android/log.h>


namespace open_gl {

    class ShaderProgram {

        inline static constexpr std::string_view TAG = "ShaderProgram";

        static GLuint compile_shader(GLenum type, const char* code) {
            GLuint shader = glCreateShader(type);
            glShaderSource(shader, 1, &code, nullptr);
            glCompileShader(shader);
            GLint status;
            glGetShaderiv(shader, GL_COMPILE_STATUS, &status);
            if (!status) {
                char log[1024];
                glGetShaderInfoLog(shader, 1024, nullptr, log);
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nShader compile error: %s", __FILE__, __LINE__, log);
                abort();
            }
            return shader;
        }

        GLuint program;

        const std::string vertex_shader;
        const std::string fragment_shader;

        static inline void assert_location(GLint loc, const std::string& key) {
            if (loc == -1) {
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\n\"Field with name %s has not been found.", __FILE__, __LINE__, key.data());
                abort();
            }
        }

    public:
        ShaderProgram(
                std::string vertex_shader,
                std::string fragment_shader
        ) : vertex_shader(std::move(vertex_shader)), fragment_shader(std::move(fragment_shader)) {
            GLuint vertex_shader_handle = compile_shader(GL_VERTEX_SHADER, this->vertex_shader.c_str());
            GLuint fragment_shader_handle = compile_shader(GL_FRAGMENT_SHADER, this->fragment_shader.c_str());

            program = glCreateProgram();
            glAttachShader(program, vertex_shader_handle);
            glAttachShader(program, fragment_shader_handle);
            glLinkProgram(program);

            GLint linked = 0;
            glGetProgramiv(program, GL_LINK_STATUS, &linked);
            if (!linked) {
                char log[1024];
                glGetProgramInfoLog(program, 1024, nullptr, log);
                __android_log_print(ANDROID_LOG_ERROR, TAG.data(),"%s:%d\nShader link error: %s", __FILE__, __LINE__, log);
                abort();
            }

            glDeleteShader(vertex_shader_handle);
            glDeleteShader(fragment_shader_handle);
        }

        inline void bind() const {
            glUseProgram(program);
        }

        inline void set_uniform_i(const std::string& key, GLint v) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            assert_location(loc, key);
            glUniform1i(loc, v);
        }

        inline void set_uniform_i_optional(const std::string& key, GLint v) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            if (loc != -1) {
                glUniform1i(loc, v);
            }
        }

        inline void set_uniform_ui(const std::string& key, GLuint v) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            assert_location(loc, key);
            glUniform1ui(loc, v);
        }

        inline void set_uniform_ui_optional(const std::string& key, GLuint v) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            if (loc != -1) {
                glUniform1ui(loc, v);
            }
        }

        inline void set_uniform_f(const std::string& key, GLfloat v) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            assert_location(loc, key);
            glUniform1f(loc, v);
        }

        inline void set_uniform_2f(const std::string& key, GLfloat v0, GLfloat v1) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            assert_location(loc, key);
            glUniform2f(loc, v0, v1);
        }

        inline void set_uniform_2i(const std::string& key, GLint v0, GLint v1) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            assert_location(loc, key);
            glUniform2i(loc, v0, v1);
        }

        inline void set_uniform_2i_optional(const std::string& key, GLint v0, GLint v1) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            if (loc != -1) {
                glUniform2i(loc, v0, v1);
            }
        }

        inline void set_uniform_4f(const std::string& key, GLfloat v0, GLfloat v1, GLfloat v2, GLfloat v3) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            assert_location(loc, key);
            glUniform4f(loc, v0, v1, v2, v3);
        }

        inline void set_uniform_proj_mat(const std::string& key, const glm::mat4& proj) const {
            GLint loc = glGetUniformLocation(program, key.c_str());
            assert_location(loc, key);
            glUniformMatrix4fv(loc, 1, GL_FALSE, glm::value_ptr(proj));
        }

        ~ShaderProgram() {
            glDeleteProgram(program);
        }
    };
}

#endif //CELLULARAUTOMATON_SHADER_PROGRAM_H
