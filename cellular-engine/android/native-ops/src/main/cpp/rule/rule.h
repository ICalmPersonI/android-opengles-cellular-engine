#ifndef CELLULARAUTOMATON_RULE_H
#define CELLULARAUTOMATON_RULE_H

#include <cstdint>
#include <utility>
#include <vector>
#include "../shared_constants.h"
#include <ankerl/unordered_dense.h>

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
    const std::vector<Instruction> code;
    ankerl::unordered_dense::map<uint64_t, uint8_t> cache[CELL_STATES_NUMBER];

    uint8_t eval(
            uint8_t nw, uint8_t n,    uint8_t ne,
            uint8_t w,  uint8_t self, uint8_t e,
            uint8_t sw, uint8_t s,    uint8_t se
    );

public:
    uint8_t nextState(
            uint8_t nw, uint8_t n,    uint8_t ne,
            uint8_t w,  uint8_t self, uint8_t e,
            uint8_t sw, uint8_t s,    uint8_t se
    );

    explicit Rule(std::vector<Instruction> code) : code(std::move(code)) { }
};


#endif //CELLULARAUTOMATON_RULE_H
