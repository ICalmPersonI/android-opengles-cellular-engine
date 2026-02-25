#include <jni.h>
#include <cstdio>
#include <android/log.h>
#include "utils.cpp"
#include "const.cpp"


static std::string_view TAG = "FileReader";

inline jobject create_uint8_buffer(JNIEnv *env, uint8_t* buffer, uint32_t size) {
    jclass cls = env->FindClass("com/calmperson/uint8_buffer/impl/Uint8BufferImpl");
    jmethodID constructor = env->GetMethodID(cls, "<init>", "(JI)V");
    return env->NewObject(cls, constructor, reinterpret_cast<jlong>(buffer), static_cast<jint>(size));
}

inline bool read_header_value(std::string& file_name, FILE* file, uint32_t& value) {
    size_t read = std::fread(&value, sizeof(value), 1, file);
    if (read != 1) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Failed to read header value of %s.", file_name.data());
        std::fclose(file);
        return false;
    }
    return true;
}

inline uint8_t* read_data(std::string& file_name, FILE* file, uint32_t size) {
    auto* read_buffer = new (std::nothrow) uint8_t[size];
    if (!read_buffer) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Failed to allocate read buffer for file %s.", file_name.data());
        std::fclose(file);
        return nullptr;
    }

    size_t read = std::fread(read_buffer, 1, size, file);
    std::fclose(file);

    if (read != size) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Data of %s is corrupted.", file_name.data());
        delete[] read_buffer;
        return nullptr;
    }

    return read_buffer;
}

std::pair<uint8_t*, uint32_t>* read(std::string& file_name) {

    FILE* file = std::fopen(file_name.c_str(), "rb");
    if (!file) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Unable to open %s.", file_name.data());
        return nullptr;
    }

    uint32_t expected_checksum;
    if (!read_header_value(file_name, file, expected_checksum)) {
        return nullptr;
    }

    uint32_t size;
    if (!read_header_value(file_name, file, size)) {
        return nullptr;
    }

    if (size == 0 || size > MAX_ALLOWED_SIZE) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Data size(%d bytes) value for file %s is invalid or exceeds allowed limits(%d bytes).", size, file_name.data(), MAX_ALLOWED_SIZE);
        std::fclose(file);
        return nullptr;
    }

    auto* read_buffer = read_data(file_name, file, size);

    auto actual_checksum = utils::crc32_checksum(read_buffer, size);
    if (actual_checksum != expected_checksum) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Checksum mismatch for file %s.", file_name.data());
        delete[] read_buffer;
        return nullptr;
    }

    return new std::pair { read_buffer, size };
}

extern "C"
JNIEXPORT jobject JNICALL
Java_com_calmperson_local_1storage_impl_FileReaderImpl_readAsUint8Buffer(
        JNIEnv *env, jobject thiz,
        jstring jfile_name
) {
    auto file_name = utils::jstring_to_string(env, jfile_name);

    auto data = read(file_name);
    if (data == nullptr) return nullptr;

    auto data_prt = data->first;
    auto data_size = data->second;
    delete data;

    return create_uint8_buffer(env, data_prt, data_size);
}

extern "C"
JNIEXPORT jbyteArray JNICALL
Java_com_calmperson_local_1storage_impl_FileReaderImpl_read(
        JNIEnv *env, jobject thiz,
        jstring jfile_name
) {
    auto file_name = utils::jstring_to_string(env, jfile_name);

    auto data = read(file_name);
    if (data == nullptr) return nullptr;

    auto data_prt = data->first;
    auto data_size = data->second;
    delete data;

    jbyteArray javaArray = env->NewByteArray(static_cast<jsize>(data_size));
    if (javaArray == nullptr) {
        return nullptr;
    }

    env->SetByteArrayRegion(javaArray, 0, static_cast<jsize>(data_size), reinterpret_cast<const jbyte*>(data_prt));
    delete[] data_prt;

    return javaArray;
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_calmperson_local_1storage_impl_FileReaderImpl_getMaxAllowedSize(
        JNIEnv *env, jobject thiz
) {
    return static_cast<jint>(MAX_ALLOWED_SIZE);
}