#include <vector>
#include <jni.h>
#include <exception>
#include <cassert>
#include <GLES3/gl3.h>
#include <android/log.h>

namespace utils {


    inline float coerce_in(float value, float min, float max) {
        if (min > max) {
            __android_log_print(
                    ANDROID_LOG_ERROR,
                    nullptr,
                    "%s:%d\nCannot coerce value %f to an empty range: maximum %f is less than minimum %f.",
                    __FILE__, __LINE__,
                    value, max, min);
            abort();
        }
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
            default: {
                __android_log_print(ANDROID_LOG_ERROR,nullptr,"%s:%d\nInvalid texture internal format.", __FILE__, __LINE__);
                abort();
            }
        }
    }

    inline GLenum cast_texture_format(jint format) {
        switch (format) {
            case 0: return GL_RED_INTEGER;
            case 1: return GL_RGBA_INTEGER;
            default: {
                __android_log_print(ANDROID_LOG_ERROR,nullptr,"%s:%d\nInvalid texture format.", __FILE__, __LINE__);
                abort();
            }
        }
    }

    inline GLenum cast_data_type(jint type) {
        switch (type) {
            case 0: return GL_UNSIGNED_INT;
            default: {
                __android_log_print(ANDROID_LOG_ERROR,nullptr,"%s:%d\nInvalid type.", __FILE__, __LINE__);
                abort();
            }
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
