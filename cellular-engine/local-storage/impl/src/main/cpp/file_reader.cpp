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

inline bool read_data_size(FILE* file, uint32_t& value) {
    size_t read_size = std::fread(&value, sizeof(value), 1, file);
    return read_size >= 0;
}

std::pair<uint8_t*, uint32_t>* read(std::string& file_name) {

    FILE* file = std::fopen(file_name.c_str(), "rb");
    if (!file) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Unable to open %s.", file_name.data());
        return nullptr;
    }

    uint32_t size;
    if (!read_data_size(file, size)) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Failed to read header of %s.", file_name.data());
        std::fclose(file);
        return nullptr;
    }

    if (size == 0 || size > MAX_ALLOWED_SIZE) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Header of %s is corrupted.", file_name.data());
        std::fclose(file);
        return nullptr;
    }

    auto* dst = new (std::nothrow) uint8_t[size];
    if (!dst) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Out of memory creating read buffer for %s", file_name.data());
        std::fclose(file);
        return nullptr;
    }

    size_t read = std::fread(dst, 1, size, file);
    std::fclose(file);

    if (read != size) {
        __android_log_print(ANDROID_LOG_ERROR, TAG.data(), "Data of %s is corrupted.", file_name.data());
        delete[] dst;
        return nullptr;
    }

    return new std::pair { dst, size };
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