#include <vector>
#include <jni.h>
#include <exception>

namespace utils {
    inline float coerce_in(float value, float min, float max) {
        if (min > max) throw std::runtime_error("Cannot coerce value to an empty range: maximum $maximumValue is less than minimum $minimumValue.");
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
