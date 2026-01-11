#include <vector>
#include <jni.h>
#include <exception>
#include <glm/vec4.hpp>

namespace utils {
    inline float coerce_in(float value, float min, float max) {
        if (min > max) throw std::runtime_error("Cannot coerce value to an empty range: maximum $maximumValue is less than minimum $minimumValue.");
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    inline glm::vec4 color_int_bits_to_rgba(int32_t color_bits) {
        uint8_t a = (color_bits >> 24u) & 0xFFu;
        uint8_t b = (color_bits >> 16u) & 0xFFu;
        uint8_t g = (color_bits >> 8u) & 0xFFu;
        uint8_t r = color_bits & 0xFFu;

        return { r, g, b, a };
    }
}
