package com.calmperson.rule.assembler

import com.calmperson.rule.ConditionNode
import com.calmperson.rule.Node
import com.calmperson.rule.Rule
import com.calmperson.rule.Utils
import java.util.UUID

class RuleAssembler {
    private var root: Node? = null
    private var curr: Node? = root

    fun add(node: Node?) {
        if (root == null) {
            root = node
            curr = root
            curr?.next = null
        } else {

            if (curr is ConditionNode) {
                (curr as ConditionNode).thenBranch = node
                curr = node
            } else {
                curr?.next = node
                curr = curr?.next
                curr?.next = null
            }
        }
    }

    fun addBefore(targetId: UUID, node: Node): Boolean {
        val target = findBefore(root, targetId) ?: return false

        node.next = target.next
        target.next = node

        return true
    }

    fun addAfter(targetId: UUID, node: Node): Boolean {
        val target = findAfter(root, targetId) ?: return false

        node.next = target.next
        target.next = node

        return true
    }

    fun addToThenBranch(targetId: UUID, node: Node): Boolean {
        val target = findConditionNode(root, targetId) ?: return false

        val next = target.thenBranch?.next
        target.thenBranch = node
        node.next = next

        return true
    }

    fun addToElseBranch(targetId: UUID, node: Node): Boolean {
        val target = findConditionNode(root, targetId) ?: return false

        val next = target.elseBranch?.next
        target.elseBranch = node
        node.next = next

        return true
    }

    fun remove(targetId: UUID): Boolean {
        fun helper(node: Node?, targetId: UUID): Node? {
            if (node == null) return null
            if (node.next?.id == targetId) return node

            if (node is ConditionNode) {
                val thenBranch = findBefore(node.thenBranch, targetId)
                if (thenBranch != null) return thenBranch
                val elseBranch = findBefore(node.elseBranch, targetId)
                if (elseBranch != null) return elseBranch
            }

            return helper(node.next, targetId)
        }

        val prev = helper(root, targetId) ?: return false

        val next = prev.next?.next
        prev.next?.next = null
        prev.next = next



        return true
    }

    fun removeConditionNode(targetId: UUID, mergeThenBranch: Boolean = true): Boolean {
        fun helper(node: Node?, targetId: UUID): Node? {
            if (node == null) return null
            if (node.next?.id == targetId) return node

            if (node is ConditionNode) {
                val thenBranch = findBefore(node.thenBranch, targetId)
                if (thenBranch != null) return thenBranch
                val elseBranch = findBefore(node.elseBranch, targetId)
                if (elseBranch != null) return elseBranch
            }

            return helper(node.next, targetId)
        }

        val prev = helper(root, targetId) ?: return false

        if (mergeThenBranch) {
            val next = (prev.next as ConditionNode).thenBranch
            (prev.next as ConditionNode).thenBranch = null
            prev.next = next
        } else {
            val next = (prev.next as ConditionNode).elseBranch
            (prev.next as ConditionNode).elseBranch = null
            prev.next = next
        }

        return true
    }

    fun reset() {
        root = null
        curr = null
    }


    fun assemble(name: String): Rule? = root?.let { r ->
        object : Rule {

            override val id: Long = System.currentTimeMillis()
            override val name: String = name
            override val root: Node = r
            override val fragmentShader: String = Utils.fragmentShaderBody.replace(
                "//rule_block", Utils.assembleTree(root)
            )

        }
    }

    private fun findBefore(node: Node?, targetId: UUID): Node? {
        if (node == null) return null
        if (node.next?.id == targetId) return node

        if (node is ConditionNode) {
            val thenBranch = findBefore(node.thenBranch, targetId)
            if (thenBranch != null) return thenBranch
            val elseBranch = findBefore(node.elseBranch, targetId)
            if (elseBranch != null) return elseBranch
        }


        return findBefore(node.next, targetId)
    }

    private fun findAfter(node: Node?, targetId: UUID): Node? {
        if (node == null) return null
        if (node.id == targetId) return node

        if (node is ConditionNode) {
            val thenBranch = findAfter(node.thenBranch, targetId)
            if (thenBranch != null) return thenBranch
            val elseBranch = findAfter(node.elseBranch, targetId)
            if (elseBranch != null) return elseBranch
        }

        return findAfter(node.next, targetId)
    }

    private fun findConditionNode(node: Node?, targetId: UUID): ConditionNode? {
        if (node == null) return null
        if (node is ConditionNode && node.id == targetId) return node

        if (node is ConditionNode) {
            val thenBranch = findConditionNode(node.thenBranch, targetId)
            if (thenBranch != null) return thenBranch
            val elseBranch = findConditionNode(node.elseBranch, targetId)
            if (elseBranch != null) return elseBranch
        }

        return findConditionNode(node.next, targetId)
    }

}
