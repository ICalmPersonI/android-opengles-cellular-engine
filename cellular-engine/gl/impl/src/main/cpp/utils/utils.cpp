#include <vector>
#include <jni.h>
#include <exception>
#include <cassert>
#include <GLES3/gl3.h>

namespace utils {

    inline float coerce_in(float value, float min, float max) {
        if (min > max) assert("Cannot coerce value to an empty range: maximum $maximumValue is less than minimum $minimumValue.");
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    template <typename T>
    inline T* reinterpret_handle(jlong handle) {
        auto ptr = static_cast<uintptr_t>(handle);
        assert(ptr && "Native handle is null.");
        return reinterpret_cast<T*>(ptr);
    }

    inline GLint cast_texture_internal_format(jint format) {
        switch (format) {
            case 0: return GL_R8UI;
            case 1: return GL_RGBA8UI;
            default: assert("Invalid texture internal format.");
        }
    }

    inline GLenum cast_texture_format(jint format) {
        switch (format) {
            case 0: return GL_RED_INTEGER;
            case 1: return GL_RGBA_INTEGER;
            default: assert("Invalid texture format.");
        }
    }

    inline GLenum cast_data_type(jint type) {
        switch (type) {
            case 0: return GL_UNSIGNED_INT;
            default: assert("Invalid type.");
        }
    }

    inline std::string jstring_to_string(JNIEnv *env, jstring str) {
        const char* chars = env->GetStringUTFChars(str, nullptr);
        assert(chars && "Unable to cast string.");
        std::string result(chars);
        env->ReleaseStringUTFChars(str, chars);
        return result;
    }

}
