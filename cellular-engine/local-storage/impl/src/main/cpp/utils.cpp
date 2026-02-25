#include <jni.h>
#include <cassert>
#include <string>
#include <zlib.h>
#include <sys/endian.h>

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

    inline uint32_t crc32_checksum(const uint8_t* data, uint32_t size) {
        uLong crc = crc32(0L, Z_NULL, 0);
        crc = crc32(crc,reinterpret_cast<const Bytef*>(&size),sizeof(size));
        crc = crc32(crc,reinterpret_cast<const Bytef*>(data),size);
        return static_cast<uint32_t>(crc);
    }

}
