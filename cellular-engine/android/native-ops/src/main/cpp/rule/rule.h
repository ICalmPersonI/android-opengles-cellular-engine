#ifndef CELLULARAUTOMATON_RULE_H
#define CELLULARAUTOMATON_RULE_H

#include <cstdint>
#include <utility>
#include <vector>
#include "../shared_constants.h"
#include "flat_hash_map.h"

enum class OpCode {
    WithSelf,
    CountNeighbors,

    Shl,
    Or,

    PlusSelf,
    Returns,

    IsIn,

    End
};

static constexpr OpCode OP_CODE_VALUES[] = {
        OpCode::WithSelf,
        OpCode::CountNeighbors,
        OpCode::Shl,
        OpCode::Or,
        OpCode::PlusSelf,
        OpCode::Returns,
        OpCode::IsIn,
        OpCode::End
};

struct Instruction {
    OpCode op;
    uint8_t arg = -1;
    std::vector<uint8_t> vec;
    uint8_t jumpTarget = -1;

    explicit Instruction(OpCode op) : op(op) { }

    explicit Instruction(
            OpCode op, uint8_t arg, uint8_t jumpTarget
    ) : op(op), arg(arg), jumpTarget(jumpTarget) { }

    explicit Instruction(
            OpCode op, uint8_t arg,
            std::vector<uint8_t> vec, uint8_t jumpTarget
            ) : op(op), arg(arg), vec(std::move(vec)), jumpTarget(jumpTarget) { }
};

class Rule {
    static const uint32_t CACHE_SIZE = 256;

    const std::vector<Instruction> code;

    ska::flat_hash_map<uint64_t, uint8_t> cache[CACHE_SIZE];

    uint8_t eval(
            uint8_t nw, uint8_t n,    uint8_t ne,
            uint8_t w,  uint8_t self, uint8_t e,
            uint8_t sw, uint8_t s,    uint8_t se
    );

    static inline uint64_t makeKey(
            uint8_t nw, uint8_t n, uint8_t ne,
            uint8_t w,              uint8_t e,
            uint8_t sw, uint8_t s, uint8_t se
    ) {
        return (uint64_t(nw) << 56) |
                (uint64_t(n) << 48) |
                (uint64_t(ne)<< 40) |
                (uint64_t(w) << 32) |
                (uint64_t(e) << 24) |
                (uint64_t(sw) << 16) |
                (uint64_t(s) << 8) |
                uint64_t(se);
    }

public:
    inline uint8_t nextState(
            uint8_t nw, uint8_t n,    uint8_t ne,
            uint8_t w,  uint8_t self, uint8_t e,
            uint8_t sw, uint8_t s,    uint8_t se
    ) {
        uint64_t key = makeKey(nw, n, ne, w, e, sw, s, se);
        auto& m = cache[self];
        auto it = m.find(key);
        if (it == m.end()) {
            it = m.emplace(key, eval(nw, n, ne, w, self, e, sw, s, se)).first;
        }
        return it->second;
    }

    explicit Rule(std::vector<Instruction> code) : code(std::move(code)) { }
};


#endif //CELLULARAUTOMATON_RULE_H
