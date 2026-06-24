package com.calmperson.cellular_engine.rule.impl.assembler

internal class DoublyLinkedBinaryTree<T> {

    private class Node<E>(
        val value: E,
        var parent: Node<E>? = null,
        var left: Node<E>? = null,
        var right: Node<E>? = null
    )

    private var root: Node<T>? = null
    private val lookup = hashMapOf<Long, Node<T>>()

    fun set(list: List<Pair<Long, T>?>) {

        fun helper(iterator: Iterator<Pair<Long, T>?>, prev: Node<T>?): Node<T>? {
            if (!iterator.hasNext()) return null
            val (id, value) = iterator.next() ?: return null

            val node = Node(value)
            lookup[id] = node

            node.parent = prev
            node.left = helper(iterator, node)
            node.right = helper(iterator, node)

            return node

        }

        root = helper(list.iterator(), null)
    }

    fun setRoot(valueId: Long, value: T, attachOldRootToLeft: Boolean) {
        val newNode = Node(value)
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
        val linkedNode = lookup[targetId] ?: return false

        linkedNode.insertFront(valueId, value, attachExistingToLeft)

        return true
    }

    fun insertLeft(targetId: Long, valueId: Long, value: T, shiftExistingToLeft: Boolean): Boolean {
        val linkedNode = lookup[targetId] ?: return false

        linkedNode.insertLeft(valueId, value, shiftExistingToLeft)

        return true
    }

    fun insertRight(targetId: Long, valueId: Long, value: T, shiftExistingToLeft: Boolean): Boolean {
        val linkedNode = lookup[targetId] ?: return false

        linkedNode.insertRight(valueId, value, shiftExistingToLeft)

        return true
    }

    fun replace(targetId: Long, valueId: Long, value: T, keepLeftSubtree: Boolean): Boolean {
        val linkedNode = lookup[targetId] ?: return false
        lookup.remove(targetId)

        val parent = linkedNode.parent

        linkedNode.remove(keepLeftSubtree)

        if (parent == null) {
            setRoot(valueId, value, keepLeftSubtree)
        } else {
            parent.insertLeft(valueId, value, keepLeftSubtree)
        }

        return true
    }


    fun remove(targetId: Long, keepLeftSubtree: Boolean): Boolean {
        val linkedNode = lookup[targetId] ?: return false
        lookup.remove(targetId)
        linkedNode.remove(keepLeftSubtree)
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
        val newNode = Node(value)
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
        val newNode = Node(value)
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
        val newNode = Node(value)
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

}