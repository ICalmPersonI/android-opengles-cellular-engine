package com.calmperson.rule

import com.calmperson.rule.api.RuleBuilder

public enum class OpCode {
    WithSelf,
    CountNeighbors,

    Shl,
    Or,

    PlusSelf,
    Returns,

    IsIn,

    End;
}


public sealed class Node(
    public val instruction: Instruction
)
internal class End : Node(Instruction(op = OpCode.End))
internal open class ConditionNode(
    instruction: Instruction,
    val thenBranch: RuleBuilderImpl,
    val elseBranch: RuleBuilderImpl
) : Node(instruction)

internal class Returns(arg: Byte) : Node(Instruction(op = OpCode.Returns, arg = arg))
internal class WithSelf() : Node(Instruction(op = OpCode.WithSelf))
internal class CountNeighbors() : Node(Instruction(op = OpCode.CountNeighbors))

internal class IsIn(
    arr: ByteArray,
    thenBranch: RuleBuilderImpl,
    elseBranch: RuleBuilderImpl
) : ConditionNode(Instruction(op = OpCode.IsIn, arr = arr), thenBranch, elseBranch)

internal class PlusSelf() : Node(Instruction(op = OpCode.PlusSelf))
internal class Shl(arg: Byte) : Node(Instruction(op = OpCode.Shl, arg = arg))
internal class Or(arg: Byte) : Node(Instruction(op = OpCode.Or, arg = arg))


public data class Instruction(
    private val op: OpCode,
    private val arg: Byte? = null,
    private val arr: ByteArray? = null,
    private val jumpTarget: Int? = null
) {
    public fun getOpId(): Int = op.ordinal
    public fun getArg(): Int = arg?.toInt() ?: -1
    public fun getArr(): ByteArray = arr ?: byteArrayOf()
    public fun getJumpTarget(): Int = jumpTarget ?: -1
}

public class RuleBuilderImpl : RuleBuilder<RuleBuilderImpl> {

    private val nodes: MutableList<Node>
    private var isTerminal = true

    private constructor(nodes: MutableList<Node>) {
        this.nodes = nodes
    }

    public companion object {
        public fun withSelf(): RuleBuilderImpl {
            return RuleBuilderImpl(mutableListOf(WithSelf()))
        }
        public fun countNeighbors(): RuleBuilderImpl {
            return RuleBuilderImpl(mutableListOf(CountNeighbors()))
        }
        public fun returns(value: Byte): RuleBuilderImpl {
            return RuleBuilderImpl(mutableListOf(Returns(value)))
        }
    }

    override fun plusSelf(): RuleBuilderImpl {
        val node = PlusSelf()
        nodes.add(node)
        return this
    }

    override fun isIn(
        array: ByteArray,
        thenBranch: RuleBuilderImpl,
        elseBranch: RuleBuilderImpl,
    ): RuleBuilderImpl {
        val node = IsIn(
            arr = array,
            thenBranch = thenBranch,
            elseBranch = elseBranch
        )
        nodes.add(node)
        isTerminal = false
        return this
    }

    override fun shl(value: Byte): RuleBuilderImpl {
        val node = Shl(value)
        nodes.add(node)
        return this
    }

    override fun or(value: Byte): RuleBuilderImpl {
        val node = Or(value)
        nodes.add(node)
        return this
    }

    override fun build(): List<Instruction> {
        return buildBranch(0)
    }


    private fun buildBranch(depth: Int): List<Instruction> {
        val result = mutableListOf<Instruction>()
        for (node in nodes) {
            if (node is ConditionNode) {
                val thenBranch = node.thenBranch.buildBranch(depth + result.size + 1)
                result.add(node.instruction.copy(jumpTarget = depth + result.size + thenBranch.size + 1))
                result += thenBranch
                val elseBranch = node.elseBranch.buildBranch(depth + result.size)
                result += elseBranch
            } else {
                result.add(node.instruction)
            }
        }
        if (isTerminal) {
            result.add(End().instruction)
        }
        return result
    }

}