#ifndef CELLULARAUTOMATON_RULE_H
#define CELLULARAUTOMATON_RULE_H

#include <cstdint>
#include <utility>
#include <vector>
#include <android/log.h>
#include "../shared_constants.h"
#include "../.deps/flat_hash_map.h"
#include "../.deps/dynamic_fph_table.h"

enum class OpCode : uint8_t {
    WithSelf = 0,
    CountNeighbors = 1,

    Shl = 2,
    Or = 3,

    PlusSelf = 4,
    Returns = 5,

    IsIn = 6,

    End = 7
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

struct InstructionHot {
    const OpCode op;
    const uint8_t arg = -1;

    explicit InstructionHot(OpCode op) : op(op) { }
    explicit InstructionHot(OpCode op, uint8_t arg) : op(op), arg(arg) { }
};

struct InstructionCold {
    uint8_t is_in[UINT8_MAX] { };
    const uint8_t jumpTarget = -1;

    explicit InstructionCold(const std::vector<uint8_t>& vec, uint8_t jumpTarget) : jumpTarget(jumpTarget)  {
        for (unsigned char i : vec) {
            is_in[i] = true;
        }
    }
};

class Rule {
    const std::vector<InstructionHot> code_hot;
    const std::vector<InstructionCold> code_cold;
    const std::vector<uint8_t> cold_index;
public:

    explicit Rule(
            const std::vector<InstructionHot>& code_hot,
            const std::vector<InstructionCold>& code_cold,
            const std::vector<uint8_t>& cold_index
    ) : code_hot(code_hot), code_cold(code_cold), cold_index(cold_index) { }


    inline uint8_t eval(
            uint8_t nw, uint8_t n,    uint8_t ne,
            uint8_t w,  uint8_t self, uint8_t e,
            uint8_t sw, uint8_t s,    uint8_t se
    ) {
        const static void* dispatch_table[] = {
                &&op_withself,        // 0
                &&op_countneighbors,  // 1
                &&op_shl,             // 2
                &&op_or,              // 3
                &&op_plusself,        // 4
                &&op_returns,         // 5
                &&op_isin,            // 6
                &&op_end              // 7
        };

        const uint8_t dnw = nw & 1, dn = n & 1, dne = ne & 1;
        const uint8_t dw = w & 1,  dself = self & 1, de = e & 1;
        const uint8_t dsw = sw & 1, ds = s & 1,    dse = se & 1;

        uint8_t curr = 0;
        uint32_t pc = 0;

        goto *dispatch_table[static_cast<uint8_t>(code_hot[pc].op)];

        op_end: return curr;
        op_returns: return code_hot[pc].arg;

        op_withself: {
            curr = self;
            pc++;
            goto *dispatch_table[static_cast<uint8_t>(code_hot[pc].op)];
        }

        op_countneighbors: {
            curr = dnw + dn + dne + dw + de + dsw + ds + dse;
            pc++;
            goto *dispatch_table[static_cast<uint8_t>(code_hot[pc].op)];
        }

        op_plusself: {
            curr += dself;
            pc++;
            goto *dispatch_table[static_cast<uint8_t>(code_hot[pc].op)];
        }

        op_shl: {
            curr <<= code_hot[pc].arg;
            pc++;
            goto *dispatch_table[static_cast<uint8_t>(code_hot[pc].op)];
        }

        op_or: {
            curr |= code_hot[pc].arg;
            pc++;
            goto *dispatch_table[static_cast<uint8_t>(code_hot[pc].op)];
        }

        op_isin: {
            pc = code_cold[cold_index[pc]].is_in[curr] ? pc + 1 : code_cold[cold_index[pc]].jumpTarget;
            goto *dispatch_table[static_cast<uint8_t>(code_hot[pc].op)];
        }

        return curr;
    }

};


#endif //CELLULARAUTOMATON_RULE_H
