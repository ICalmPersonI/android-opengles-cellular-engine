package com.calmperson.rule.assembler

import com.calmperson.doubly_linked_binary_tree.DoublyLinkedBinaryTree
import com.calmperson.rule.Node
import com.calmperson.rule.Rule
import com.calmperson.rule.Utils
import java.util.UUID

class RuleAssembler {

    private val linkedTree = DoublyLinkedBinaryTree<Node>()

    fun insertFrontOf(targetId: UUID, node: Node): Boolean {
        linkedTree.insertFrontOf(targetId, node.id, node, true)
        return true
    }

    fun insertLeftOf(targetId: UUID, node: Node): Boolean {
        linkedTree.insertLeftOf(targetId, node.id, node, true)
        return true
    }

    fun insertRightOf(targetId: UUID, node: Node): Boolean {
        linkedTree.insertRightOf(targetId, node.id, node, true)
        return true
    }


    fun remove(targetId: UUID): Boolean {
        linkedTree.remove(targetId, true)
        return true
    }

    fun reset() {
        linkedTree.clear()
    }

    fun assemble(name: String): Rule? = compile(linkedTree.toList().iterator())?.let { rule ->
        object : Rule {

            override val id: Long = System.currentTimeMillis()
            override val name: String = name
            override val root: Node = rule
            override val fragmentShader: String = Utils.fragmentShaderBody.replace(
                "//rule_block", Utils.assembleTree(root)
            )

        }
    }

    private fun compile(iterator: Iterator<Node?>): Node? {
        if (!iterator.hasNext()) return null
        val node = iterator.next() ?: return null

        when (node) {
            is Node.Condition -> {
                node.thenBranch = compile(iterator)
                node.elseBranch = compile(iterator)
            }

            is Node.Action -> {
                node.next = compile(iterator)
            }

        }

        return node
    }

}
