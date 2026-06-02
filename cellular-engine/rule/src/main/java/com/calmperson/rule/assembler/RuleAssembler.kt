package com.calmperson.rule.assembler

import com.calmperson.rule.Node
import com.calmperson.rule.Rule
import com.calmperson.rule.Utils
import com.calmperson.rule.copy
import java.util.UUID

class RuleAssembler {

    private val linkedTree = DoublyLinkedBinaryTree<Node>()

    constructor(rule: Rule) {
        set(rule)
    }

    fun set(rule: Rule?) {
        linkedTree.clear()

        if (rule == null) return

        val list = mutableListOf<Pair<UUID, Node>?>()

        fun helper(node: Node?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(Pair(node.id, node))

            helper(node.left)
            helper(node.right)
        }

        helper(rule.root)

        linkedTree.set(list)
    }

    fun setRoot(node: Node): Boolean {
        linkedTree.setRoot(node.id, node, true)
        return true
    }

    fun insertFront(targetId: UUID, node: Node): Boolean {
        linkedTree.insertFront(targetId, node.id, node, true)
        return true
    }

    fun insertLeft(targetId: UUID, node: Node): Boolean {
        linkedTree.insertLeft(targetId, node.id, node)
        return true
    }

    fun insertRight(targetId: UUID, node: Node): Boolean {
        linkedTree.insertRight(targetId, node.id, node)
        return true
    }


    fun remove(targetId: UUID): Boolean {
        linkedTree.remove(targetId, true)
        return true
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
        val node = iterator.next().copy() ?: return null

        node.left = compile(iterator)
        node.right = compile(iterator)

        return node
    }

}
