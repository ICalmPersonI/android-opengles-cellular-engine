#include <jni.h>
#include <cassert>
#include <string>

namespace utils {

    inline std::string jstring_to_string(JNIEnv *env, jstring str) {
        const char* chars = env->GetStringUTFChars(str, nullptr);
        assert(chars && "Unable to cast string.");
        std::string result(chars);
        env->ReleaseStringUTFChars(str, chars);
        return result;
    }

    template <typename T>
    inline T* reinterpret_handle(jlong handle) {
        auto ptr = static_cast<uintptr_t>(handle);
        assert(ptr && "Native handle is null.");
        return reinterpret_cast<T*>(ptr);
    }

}
