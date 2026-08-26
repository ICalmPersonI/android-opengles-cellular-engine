package com.calmperson.cellular_engine.rule.impl.assembler

internal class DoublyLinkedBinaryTree<K, V> {

    private class Node<K, V>(
        val id: K,
        val value: V,
        var parent: Node<K, V>? = null,
        var left: Node<K, V>? = null,
        var right: Node<K, V>? = null
    )

    private var root: Node<K, V>? = null
    private val lookup = hashMapOf<K, Node<K, V>>()

    fun getRootId(): K? = root?.id
    fun get(targetId: K): V? = lookup[targetId]?.value
    fun getParent(targetId: K): V? = lookup[targetId]?.parent?.value
    fun getRight(targetId: K): V? = lookup[targetId]?.right?.value
    fun getLeft(targetId: K): V? = lookup[targetId]?.left?.value

    fun set(list: List<Pair<K, V>?>) {
        lookup.clear()

        fun helper(iterator: Iterator<Pair<K, V>?>, prev: Node<K, V>?): Node<K, V>? {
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

    fun setRoot(valueId: K, value: V, attachOldRootToLeft: Boolean) {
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

    fun insertFront(targetId: K, valueId: K, value: V, attachExistingToLeft: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        linkedNode.insertFront(valueId, value, attachExistingToLeft)
    }

    fun insertLeft(targetId: K, valueId: K, value: V, shiftExistingToLeft: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        linkedNode.insertLeft(valueId, value, shiftExistingToLeft)
    }

    fun insertRight(targetId: K, valueId: K, value: V, shiftExistingToLeft: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        linkedNode.insertRight(valueId, value, shiftExistingToLeft)
    }

    fun replace(targetId: K, valueId: K, value: V) {
        val linkedNode = lookup.getValue(targetId)
        lookup.remove(targetId)
        linkedNode.replace(valueId, value)
    }

    fun remove(targetId: K, keepLeftSubtree: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        lookup.remove(targetId)
        linkedNode.remove(keepLeftSubtree)
    }

    fun removeLeftBranch(targetId: K) {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.left.removeBranch()
        linkedNode.left?.parent = null
        linkedNode.left = null
    }

    fun removeRightBranch(targetId: K) {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.right.removeBranch()
        linkedNode.right?.parent = null
        linkedNode.right = null
    }

    fun swapBranches(targetId: K) {
        val linkedNode = lookup.getValue(targetId)

        val left = linkedNode.left
        val right = linkedNode.right

        linkedNode.left = right
        linkedNode.right = left
    }

    fun clear() {
        root = null
        lookup.clear()
    }

    fun toList(fromId: K? = null): List<V?> {
        val list = mutableListOf<V?>()

        fun helper(node: Node<K, V>?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(node.value)

            helper(node.left)
            helper(node.right)
        }

        val from = fromId?.let { id -> lookup.getValue(id) } ?: root
        helper(from)

        return list
    }

    private fun Node<K, V>.insertFront(valueId: K, value: V, attachExistingToLeft: Boolean) {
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

    private fun Node<K, V>.insertLeft(valueId: K, value: V, shiftExistingToLeft: Boolean) {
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

    private fun Node<K, V>.insertRight(valueId: K, value: V, shiftExistingToLeft: Boolean) {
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

    private fun Node<K, V>.remove(keepLeftSubtree: Boolean) {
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

    private fun Node<K, V>.replace(valueId: K, value: V) {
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

    private fun Node<K, V>?.removeBranch() {
        if (this == null) return
        lookup.remove(this.id)
        this.left.removeBranch()
        this.right.removeBranch()
    }

}