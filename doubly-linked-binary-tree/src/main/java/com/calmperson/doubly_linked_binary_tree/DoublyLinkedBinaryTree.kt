package com.calmperson.doubly_linked_binary_tree

import java.util.UUID

class DoublyLinkedBinaryTree<T> {

    private class LinkedNode<E>(
        val value: E,
        var parent: LinkedNode<E>? = null,
        var left: LinkedNode<E>? = null,
        var right: LinkedNode<E>? = null
    )

    private var root: LinkedNode<T>? = null
    private val lookup = hashMapOf<UUID, LinkedNode<T>>()

    fun insertFrontOf(targetId: UUID, valueId: UUID, value: T, mergeToLeft: Boolean): Boolean {
        if (lookup.isEmpty()) {
            val newNode = LinkedNode(value)
            root = newNode
            lookup[valueId] = newNode
            return true
        }
        val linkedNode = lookup[targetId] ?: return false

        linkedNode.insertFront(valueId, value, mergeToLeft)

        return true
    }

    fun insertLeftOf(targetId: UUID, valueId: UUID, value: T, mergeToLeft: Boolean): Boolean {
        if (lookup.isEmpty()) {
            val newNode = LinkedNode(value)
            root = newNode
            lookup[valueId] = newNode
            return true
        }
        val linkedNode = lookup[targetId] ?: return false

        linkedNode.insertLeft(valueId, value, mergeToLeft)

        return true
    }

    fun insertRightOf(targetId: UUID, valueId: UUID, value: T, mergeToLeft: Boolean): Boolean {
        if (lookup.isEmpty()) {
            val newNode = LinkedNode(value)
            root = newNode
            lookup[valueId] = newNode
            return true
        }
        val linkedNode = lookup[targetId] ?: return false

        linkedNode.insertRight(valueId, value, mergeToLeft)

        return true
    }


    fun remove(targetId: UUID, saveLeftBranch: Boolean): Boolean {
        val linkedNode = lookup[targetId] ?: return false
        lookup.remove(targetId)
        linkedNode.remove(saveLeftBranch)
        return true
    }

    fun clear() {
        root = null
        lookup.clear()
    }

    fun toList(): List<T?> {
        val list = mutableListOf<T?>()

        fun helper(node: LinkedNode<T>?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(node.value)

            helper(node.left)
            helper(node.right)
        }

        helper(root)

        return list
    }

    private fun LinkedNode<T>.insertFront(valueId: UUID, value: T, mergeToLeft: Boolean) {
        val newNode = LinkedNode(value)
        lookup[valueId] = newNode

        val parent = this.parent

        if (parent == null) {
            newNode.parent = null

            if (mergeToLeft) {
                newNode.left = this
            } else {
                newNode.right = this
            }

            this.parent = newNode
            root = newNode
            return
        }

        newNode.parent = parent

        if (parent.left === this) {
            parent.left = newNode
        } else if (parent.right === this) {
            parent.right = newNode
        }

        if (mergeToLeft) {
            newNode.left = this
        } else {
            newNode.right = this
        }

        this.parent = newNode
    }

    private fun LinkedNode<T>.insertLeft(valueId: UUID, value: T, mergeToLeft: Boolean) {
        val newNode = LinkedNode(value)
        lookup[valueId] = newNode

        val oldLeft = this.left

        newNode.parent = this

        if (mergeToLeft) {
            newNode.left = oldLeft
            oldLeft?.parent = newNode
        } else {
            newNode.right = oldLeft
            oldLeft?.parent = newNode
        }

        this.left = newNode
    }

    private fun LinkedNode<T>.insertRight(valueId: UUID, value: T, mergeToLeft: Boolean) {
        val newNode = LinkedNode(value)
        lookup[valueId] = newNode

        val oldRight = this.right

        newNode.parent = this

        if (mergeToLeft) {
            newNode.left = oldRight
            oldRight?.parent = newNode
        } else {
            newNode.right = oldRight
            oldRight?.parent = newNode
        }

        this.right = newNode
    }

    private fun LinkedNode<T>.remove(saveLeftBranch: Boolean) {
        val parent = this.parent

        if (parent == null) {
            if (saveLeftBranch) {
                this.left?.parent = null
                root = this.left
            } else {
                this.right?.parent = null
                root = this.right
            }

            this.left = null
            this.right = null
            return
        }

        if (parent.left === this) {
            if (saveLeftBranch) {
                parent.left = this.left
                parent.left?.parent = parent
            } else {
                parent.left = this.right
                parent.left?.parent = parent
            }
        } else if (parent.right === this) {
            if (saveLeftBranch) {
                parent.right = this.left
                parent.right?.parent = parent
            } else {
                parent.right = this.right
                parent.right?.parent = parent
            }
        }

        this.parent = null
        this.left = null
        this.right = null
    }

}