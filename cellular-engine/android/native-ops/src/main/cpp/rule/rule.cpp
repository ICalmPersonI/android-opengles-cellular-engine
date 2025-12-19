#include <cstdint>
#include <vector>
#include <jni.h>
#include "rule.h"
#include <android/log.h>

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_native_1ops_RuleInstance_create(
        JNIEnv *env, jobject thiz,
        jobjectArray java_instruction_array
) {
    auto instr_array = static_cast<jobjectArray>(java_instruction_array);

    std::vector<InstructionHot> code_hot;
    std::vector<InstructionCold> code_cold;
    std::vector<uint8_t> cold_index;
    for (jsize i = 0; i < env->GetArrayLength(instr_array); i++) {
        jobject instructionObj = env->GetObjectArrayElement(instr_array, i);
        jclass instructionClass = env->GetObjectClass(instructionObj);

        jmethodID getOpId = env->GetMethodID(instructionClass, "getOpId", "()I");
        uint8_t opValue = env->CallIntMethod(instructionObj, getOpId);

        jmethodID getArgId = env->GetMethodID(instructionClass, "getArg", "()I");
        uint8_t arg = env->CallIntMethod(instructionObj, getArgId);

        jmethodID getDataID = env->GetMethodID(instructionClass, "getArr", "()[B");
        auto arr = (jbyteArray)env->CallObjectMethod(instructionObj, getDataID);

        jmethodID getJumpTargetId = env->GetMethodID(instructionClass, "getJumpTarget", "()I");
        uint8_t jumpTarget = env->CallIntMethod(instructionObj, getJumpTargetId);

        code_hot.emplace_back(OP_CODE_VALUES[opValue], arg);

        jsize length = env->GetArrayLength(arr);
        if (length > 0) {
            std::vector<uint8_t> vec(length);
            env->GetByteArrayRegion(arr, 0, length, reinterpret_cast<jbyte*>(vec.data()));
            code_cold.emplace_back(vec, jumpTarget);
            cold_index.push_back(code_cold.size() - 1);
        } else {
            cold_index.push_back(0);
        }

        env->DeleteLocalRef(instructionObj);
    }

    return reinterpret_cast<jlong>(new Rule(code_hot, code_cold, cold_index));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_native_1ops_RuleInstance_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    Rule* obj = reinterpret_cast<Rule*>(handle);
    delete obj;
}

