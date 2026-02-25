#include <jni.h>
#include <cstdio>
#include <android/log.h>
#include "utils.cpp"
#include "const.cpp"

static std::string_view TAG = "FileWriter";

bool write(std::string& file_name, uint8_t* src, uint32_t size) {
    FILE* f = std::fopen(file_name.c_str(), "wb");
    if (!f) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Unable to open %s.", file_name.data());
        return false;
    }

    uint32_t checksum = utils::crc32_checksum(src, size);
    size_t checksum_written = std::fwrite(&checksum, sizeof(checksum), 1, f);
    if (checksum_written != 1) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Failed to write checksum for %s", file_name.data());
        std::fclose(f);
        return false;
    }

    size_t data_size_written = std::fwrite(&size, sizeof(size), 1, f);
    if (data_size_written != 1) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Failed to write data size for %s", file_name.data());
        std::fclose(f);
        return false;
    }

    size_t data_written = std::fwrite(src, 1, size, f);
    if (data_written != size) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Failed to write data for %s", file_name.data());
        std::fclose(f);
        return false;
    }

    std::fclose(f);

    return true;
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_calmperson_local_1storage_impl_FileWriterImpl_write(
        JNIEnv *env, jobject thiz,
        jstring jfile_name, jbyteArray jbyte_array, jint jsize
) {
    auto file_name = utils::jstring_to_string(env, jfile_name);
    auto size = static_cast<uint32_t>(jsize);

    if (size > MAX_ALLOWED_SIZE) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "%s size (%d bytes) is greater than the maximum allowed size (%d bytes)", file_name.data(), size, MAX_ALLOWED_SIZE);
        return false;
    }

    if (!jbyte_array) return false;

    int len = env->GetArrayLength(jbyte_array);
    jbyte* elements = env->GetByteArrayElements(jbyte_array, nullptr);
    if (!elements) return false;

    auto src = reinterpret_cast<uint8_t*>(elements);

    auto res = write(file_name, src, size);

    env->ReleaseByteArrayElements(jbyte_array, elements, JNI_ABORT);
    return res;
}

extern "C"
JNIEXPORT jboolean JNICALL
Java_com_calmperson_local_1storage_impl_FileWriterImpl_writeUint8Buffer(
        JNIEnv *env, jobject thiz,
        jstring jfile_name, jlong uint8_buffer_handle, jint jsize
) {
    auto file_name = utils::jstring_to_string(env, jfile_name);
    auto size = static_cast<uint32_t>(jsize);

    if (jsize > MAX_ALLOWED_SIZE) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "%s size (%d bytes) is greater than the maximum allowed size (%d bytes)", file_name.data(), size, MAX_ALLOWED_SIZE);
        return false;
    }

    auto src = utils::reinterpret_handle<uint8_t>(uint8_buffer_handle);

    return write(file_name, src, size);
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_calmperson_local_1storage_impl_FileWriterImpl_getMaxAllowedSize(
        JNIEnv *env, jobject thiz
) {
    return static_cast<jint>(MAX_ALLOWED_SIZE);
}