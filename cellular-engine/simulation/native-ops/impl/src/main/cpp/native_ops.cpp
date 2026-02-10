#include <jni.h>
#include <string>
#include <cassert>

extern "C"
JNIEXPORT jintArray JNICALL
Java_com_calmperson_simulation_native_1ops_impl_CellStateCounterImpl_count(
        JNIEnv *env, jobject thiz,
        jlong texture_data_ptr, jint text_width, jint text_height, jint cell_state_number
) {
    if (cell_state_number > std::pow(2, CHAR_BIT)) {
        assert(std::string("cell_state_number cannot be greater than 8 bit per value.").data());
    }

    jintArray javaArray = env->NewIntArray(cell_state_number);
    if (javaArray == nullptr) {
        return nullptr;
    }

    auto texture_data = reinterpret_cast<uint8_t*>(texture_data_ptr);
    auto* count = new jint[cell_state_number]();
    for (int i = 0; i < text_width * text_height; i++) {
        int index = texture_data[i];
        if (index > cell_state_number) {
            assert(std::string("Cell value is greater than cell_state_number.").data());
        }
        count[index]++;
    }

    env->SetIntArrayRegion(javaArray, 0, cell_state_number, count);

    delete[] count;

    return javaArray;
}