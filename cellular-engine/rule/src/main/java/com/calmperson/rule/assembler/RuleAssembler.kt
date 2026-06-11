package com.calmperson.rule.assembler

import com.calmperson.rule.Node
import com.calmperson.rule.Rule
import com.calmperson.rule.Utils
import com.calmperson.rule.Utils.assembleTree
import com.calmperson.rule.copy

class RuleAssembler {

    private val linkedTree = DoublyLinkedBinaryTree<Node>()

    constructor(rule: Rule) {
        set(rule)
    }

    fun set(rule: Rule?) {
        linkedTree.clear()

        if (rule == null) return

        val list = mutableListOf<Pair<Long, Node>?>()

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

    fun insertFront(targetId: Long, node: Node): Boolean {
        linkedTree.insertFront(targetId, node.id, node, true)
        return true
    }

    fun insertLeft(targetId: Long, node: Node): Boolean {
        linkedTree.insertLeft(targetId, node.id, node)
        return true
    }

    fun insertRight(targetId: Long, node: Node): Boolean {
        linkedTree.insertRight(targetId, node.id, node)
        return true
    }


    fun remove(targetId: Long): Boolean {
        linkedTree.remove(targetId, true)
        return true
    }

    fun assemble(name: String): Rule {
        val list = linkedTree.toList()
        return object : Rule {

            override val id: Long = System.currentTimeMillis()
            override val name: String = name
            override val root: Node? = compile(list.iterator())
            override val fragmentShader: String = Utils.fragmentShaderBody.replace(
                "//rule_block", root.assembleTree()
            )
            override val nodeCount: Int = countNodes(list.iterator())

        }
    }

    private fun compile(iterator: Iterator<Node?>): Node? {
        if (!iterator.hasNext()) return null
        val node = iterator.next().copy() ?: return null

        node.left = compile(iterator)
        node.right = compile(iterator)

        return node
    }

    private fun countNodes(iterator: Iterator<Node?>): Int {
        if (!iterator.hasNext()) return 0
        iterator.next() ?: return 0
        return 1 + countNodes(iterator) + countNodes(iterator)
    }

}
