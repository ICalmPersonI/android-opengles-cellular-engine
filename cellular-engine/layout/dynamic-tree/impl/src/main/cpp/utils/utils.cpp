#include <cassert>
#include <jni.h>

namespace utils {

    template <typename T>
    inline T* reinterpret_handle(jlong handle) {
        auto ptr = static_cast<uintptr_t>(handle);
        assert(ptr && "Native handle is null.");
        return reinterpret_cast<T*>(ptr);
    }

}
