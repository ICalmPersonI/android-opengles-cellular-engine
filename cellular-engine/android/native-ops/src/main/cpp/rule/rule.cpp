#include <cstdint>
#include <vector>
#include <jni.h>
#include "rule.h"

uint8_t Rule::nextState(
        uint8_t nw, uint8_t n,    uint8_t ne,
        uint8_t w,  uint8_t self, uint8_t e,
        uint8_t sw, uint8_t s,    uint8_t se
) {
    const uint64_t key = ((uint64_t) nw << 56) |
                   ((uint64_t) n  << 48) |
                   ((uint64_t) ne << 40) |
                   ((uint64_t) w  << 32) |
                   ((uint64_t) e  << 24) |
                   ((uint64_t) sw << 16) |
                   ((uint64_t) s  << 8)  |
                   (uint64_t) se;

    auto& m = cache[self];
    auto it = m.find(key);
    if (it == m.end()) {
        it = m.try_emplace(key, eval(nw, n, ne, w, self, e, sw, s, se)).first;
    }

    return it->second;
}

uint8_t Rule::eval(
        uint8_t nw, uint8_t n,    uint8_t ne,
        uint8_t w,  uint8_t self, uint8_t e,
        uint8_t sw, uint8_t s,    uint8_t se
) {
    uint8_t curr = 0;
    uint32_t pc = 0;
    uint32_t size = code.size();
    while (pc < size) {
        const auto& ins = code[pc];
        switch (ins.op) {
            case OpCode::End:
                return curr;

            case OpCode::WithSelf:
                curr = (self & 1);
                pc++;
                break;

            case OpCode::CountNeighbors:
                curr = (nw & 1) + (n & 1) + (ne & 1) + (w & 1) + (e & 1) + (sw & 1) + (s & 1) + (se & 1);
                pc++;
                break;

            case OpCode::Returns:
                return ins.arg;

            case OpCode::PlusSelf:
                curr += (self & 1);
                pc++;
                break;

            case OpCode::Shl:
                curr <<= ins.arg;
                pc++;
                break;

            case OpCode::Or:
                curr |= ins.arg;
                pc++;
                break;

            case OpCode::IsIn:
                pc = std::find(ins.vec.begin(), ins.vec.end(), curr) != ins.vec.end() ? pc + 1 : ins.jumpTarget;
                break;
        }
    }

    return curr;
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_native_1ops_RuleInstance_create(
        JNIEnv *env, jobject thiz,
        jobjectArray java_instruction_array
) {
    auto instr_array = static_cast<jobjectArray>(java_instruction_array);

    std::vector<Instruction> code;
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

        jsize length = env->GetArrayLength(arr);
        std::vector<uint8_t> vec(length);
        env->GetByteArrayRegion(arr, 0, length, reinterpret_cast<jbyte*>(vec.data()));

        code.emplace_back(OP_CODE_VALUES[opValue], arg, vec, jumpTarget);

        env->DeleteLocalRef(instructionObj);
    }

    return reinterpret_cast<jlong>(new Rule(code));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_native_1ops_RuleInstance_destroy(JNIEnv *env, jobject thiz, jlong handle) {
    Rule* obj = reinterpret_cast<Rule*>(handle);
    delete obj;
}

