package com.calmperson.cellular_engine.rule.impl.assembler

internal class DoublyLinkedBinaryTree<T> {

    private class Node<E>(
        val id: Long,
        val value: E,
        var parent: Node<E>? = null,
        var left: Node<E>? = null,
        var right: Node<E>? = null
    )

    private var root: Node<T>? = null
    private val lookup = hashMapOf<Long, Node<T>>()

    fun get(targetId: Long): T? = lookup[targetId]?.value

    fun set(list: List<Pair<Long, T>?>) {

        fun helper(iterator: Iterator<Pair<Long, T>?>, prev: Node<T>?): Node<T>? {
            if (!iterator.hasNext()) return null
            val (id, value) = iterator.next() ?: return null

            val node = Node(id, value)
            lookup[id] = node

            node.parent = prev
            node.left = helper(iterator, node)
            node.right = helper(iterator, node)

            return node

        }

        root = helper(list.iterator(), null)
    }

    fun setRoot(valueId: Long, value: T, attachOldRootToLeft: Boolean) {
        val newNode = Node(valueId, value)
        lookup[valueId] = newNode

        val oldRoot = root

        if (attachOldRootToLeft) {
            newNode.left = oldRoot
        } else {
            newNode.right = oldRoot
        }

        root = newNode

        oldRoot?.parent = newNode
    }

    fun insertFront(targetId: Long, valueId: Long, value: T, attachExistingToLeft: Boolean): Boolean {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.insertFront(valueId, value, attachExistingToLeft)

        return true
    }

    fun insertLeft(targetId: Long, valueId: Long, value: T, shiftExistingToLeft: Boolean): Boolean {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.insertLeft(valueId, value, shiftExistingToLeft)

        return true
    }

    fun insertRight(targetId: Long, valueId: Long, value: T, shiftExistingToLeft: Boolean): Boolean {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.insertRight(valueId, value, shiftExistingToLeft)

        return true
    }

    fun replace(targetId: Long, valueId: Long, value: T): Boolean {
        val linkedNode = lookup.getValue(targetId)
        lookup.remove(targetId)

        linkedNode.replace(valueId, value)

        return true
    }

    fun remove(targetId: Long, keepLeftSubtree: Boolean): Boolean {
        val linkedNode = lookup.getValue(targetId)
        lookup.remove(targetId)
        linkedNode.remove(keepLeftSubtree)
        return true
    }

    fun removeLeftBranch(targetId: Long): Boolean {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.left.removeBranch()
        linkedNode.left?.parent = null
        linkedNode.left = null

        return true
    }

    fun removeRightBranch(targetId: Long): Boolean {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.right.removeBranch()
        linkedNode.right?.parent = null
        linkedNode.right = null

        return true
    }

    fun swapBranches(targetId: Long): Boolean {
        val linkedNode = lookup.getValue(targetId)

        val left = linkedNode.left
        val right = linkedNode.right

        linkedNode.left = right
        linkedNode.right = left

        return true
    }

    fun clear() {
        root = null
        lookup.clear()
    }

    fun toList(): List<T?> {
        val list = mutableListOf<T?>()

        fun helper(node: Node<T>?) {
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

    private fun Node<T>.insertFront(valueId: Long, value: T, attachExistingToLeft: Boolean) {
        val newNode = Node(valueId, value)
        lookup[valueId] = newNode

        val oldParent = this.parent

        if (oldParent == null) {
            setRoot(valueId, value, attachExistingToLeft)
            return
        }

        newNode.parent = oldParent

        if (oldParent.left === this) {
            oldParent.left = newNode
        } else if (oldParent.right === this) {
            oldParent.right = newNode
        }

        if (attachExistingToLeft) {
            newNode.left = this
        } else {
            newNode.right = this
        }

        this.parent = newNode
    }

    private fun Node<T>.insertLeft(valueId: Long, value: T, shiftExistingToLeft: Boolean) {
        val newNode = Node(valueId, value)
        lookup[valueId] = newNode

        val oldLeft = this.left

        newNode.parent = this
        if (shiftExistingToLeft) {
            newNode.left = oldLeft
        } else {
            newNode.right = oldLeft
        }
        this.left = newNode

        oldLeft?.parent = newNode
    }

    private fun Node<T>.insertRight(valueId: Long, value: T, shiftExistingToLeft: Boolean) {
        val newNode = Node(valueId, value)
        lookup[valueId] = newNode

        val oldRight = this.right

        newNode.parent = this
        if (shiftExistingToLeft) {
            newNode.left = oldRight
        } else {
            newNode.right = oldRight
        }
        this.right = newNode

        oldRight?.parent = newNode
    }

    private fun Node<T>.remove(keepLeftSubtree: Boolean) {
        val parent = this.parent

        if (parent == null) {
            if (keepLeftSubtree) {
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
            if (keepLeftSubtree) {
                parent.left = this.left
                parent.left?.parent = parent
            } else {
                parent.left = this.right
                parent.left?.parent = parent
            }
        } else if (parent.right === this) {
            if (keepLeftSubtree) {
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

    private fun Node<T>.replace(valueId: Long, value: T) {
        val newNode = Node(valueId, value)
        lookup[valueId] = newNode

        val parent = this.parent

        if (parent == null) {
            val oldRoot = root

            newNode.left = oldRoot?.left
            newNode.right = oldRoot?.right

            oldRoot?.left?.parent = newNode
            oldRoot?.right?.parent = newNode

            root = newNode
            return
        }

        newNode.left = this.left
        newNode.right = this.right

        this.left?.parent = newNode
        this.right?.parent = newNode

        if (parent.left == this) {
            parent.left = newNode
        } else if (parent.right == this) {
            parent.right = newNode
        }
        newNode.parent = parent
    }

    private fun Node<T>?.removeBranch() {
        if (this == null) return
        lookup.remove(this.id)
        this.left.removeBranch()
        this.right.removeBranch()
    }

}