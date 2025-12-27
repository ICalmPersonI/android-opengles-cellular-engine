#ifndef CELLULARAUTOMATON_SHADER_PROGRAM_H
#define CELLULARAUTOMATON_SHADER_PROGRAM_H
#include <GLES3/gl3.h>
#include <stdexcept>
#include <glm/mat4x4.hpp>

namespace open_gl {
    class ShaderProgram {
        constexpr static const char TAG = *"ShaderProgram";

        static GLuint compile_shader(GLenum type, const char* src) {
            GLuint shader = glCreateShader(type);
            glShaderSource(shader, 1, &src, nullptr);
            glCompileShader(shader);
            GLint status;
            glGetShaderiv(shader, GL_COMPILE_STATUS, &status);
            if (!status) {
                throw_exception(shader);
            }
            return shader;
        }

        static void throw_exception(GLuint shader) {
            char log[512];
            glGetShaderInfoLog(shader, 512, nullptr, log);
            throw std::runtime_error(log);
        }

        GLuint program;

    public:
        ShaderProgram(const char* vertex_shader_src, const char* fragment_shader_src) {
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

        void set_uniform_i(const char* key, int value) const {
            GLint loc = glGetUniformLocation(program, key);
            if (loc == -1) {
                throw_exception(program);
            }
            glUniform1i(loc, value);
        }

        void set_uniform_2i(const char* key, int v0, int v1) const {
            GLint loc = glGetUniformLocation(program, key);
            if (loc == -1) {
                throw_exception(program);
            }
            glUniform2i(loc, v0, v1);
        }

        void set_uniform_proj_mat(const char* key, glm::mat4* proj) const {
            GLint loc = glGetUniformLocation(program, key);
            if (loc == -1) {
                throw_exception(program);
            }
            glUniformMatrix4fv(loc, 1, GL_FALSE, &(*proj)[0][0]);
        }

        ~ShaderProgram() {
            glDeleteProgram(program);
        }
    };
}

#endif //CELLULARAUTOMATON_SHADER_PROGRAM_H
