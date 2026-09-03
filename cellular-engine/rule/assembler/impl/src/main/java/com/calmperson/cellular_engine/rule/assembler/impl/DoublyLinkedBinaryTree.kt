package com.calmperson.cellular_engine.rule.assembler.impl

internal class DoublyLinkedBinaryTree<I, V> {

    interface Node<I, V> {
        val id: I
        val value: V
    }

    data class NodeView<I, V>(
        override val id: I,
        override val value: V
    ): Node<I, V>

    private class NodeImpl<I, V>(
        override val id: I,
        override val value: V,
        var parent: NodeImpl<I, V>? = null,
        var left: NodeImpl<I, V>? = null,
        var right: NodeImpl<I, V>? = null
    ) : Node<I, V>

    private var root: NodeImpl<I, V>? = null
    private val lookup = hashMapOf<I, NodeImpl<I, V>>()

    fun get(targetId: I): Node<I, V>? = lookup[targetId]
    fun getParent(targetId: I): Node<I, V>? = lookup[targetId]?.parent
    fun getRight(targetId: I): Node<I, V>? = lookup[targetId]?.right
    fun getLeft(targetId: I): Node<I, V>? = lookup[targetId]?.left

    fun set(list: List<Pair<I, V>?>) {
        lookup.clear()

        fun helper(iterator: Iterator<Pair<I, V>?>, prev: NodeImpl<I, V>?): NodeImpl<I, V>? {
            if (!iterator.hasNext()) return null
            val (id, value) = iterator.next() ?: return null

            val node = NodeImpl(id, value)
            lookup[id] = node

            node.parent = prev
            node.left = helper(iterator, node)
            node.right = helper(iterator, node)

            return node

        }

        root = helper(list.iterator(), null)
    }

    fun setRoot(valueId: I, value: V, attachOldRootToLeft: Boolean) {
        val newNode = NodeImpl(valueId, value)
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

    fun insertFront(targetId: I, valueId: I, value: V, attachExistingToLeft: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        linkedNode.insertFront(valueId, value, attachExistingToLeft)
    }

    fun insertLeft(targetId: I, valueId: I, value: V, shiftExistingToLeft: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        linkedNode.insertLeft(valueId, value, shiftExistingToLeft)
    }

    fun insertRight(targetId: I, valueId: I, value: V, shiftExistingToLeft: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        linkedNode.insertRight(valueId, value, shiftExistingToLeft)
    }

    fun replace(targetId: I, valueId: I, value: V) {
        val linkedNode = lookup.getValue(targetId)
        lookup.remove(targetId)
        linkedNode.replace(valueId, value)
    }

    fun remove(targetId: I, keepLeftSubtree: Boolean) {
        val linkedNode = lookup.getValue(targetId)
        lookup.remove(targetId)
        linkedNode.remove(keepLeftSubtree)
    }

    fun removeLeftBranch(targetId: I) {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.left.removeBranch()
        linkedNode.left?.parent = null
        linkedNode.left = null
    }

    fun removeRightBranch(targetId: I) {
        val linkedNode = lookup.getValue(targetId)

        linkedNode.right.removeBranch()
        linkedNode.right?.parent = null
        linkedNode.right = null
    }

    fun swapBranches(targetId: I) {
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

    fun toList(fromId: I? = null): List<Node<I, V>?> {
        val list = mutableListOf<Node<I, V>?>()

        fun helper(node: NodeImpl<I, V>?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(NodeView(node.id, node.value))

            helper(node.left)
            helper(node.right)
        }

        val from = fromId?.let { id -> lookup.getValue(id) } ?: root
        helper(from)

        return list
    }

    private fun NodeImpl<I, V>.insertFront(valueId: I, value: V, attachExistingToLeft: Boolean) {
        val newNode = NodeImpl(valueId, value)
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

    private fun NodeImpl<I, V>.insertLeft(valueId: I, value: V, shiftExistingToLeft: Boolean) {
        val newNode = NodeImpl(valueId, value)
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

    private fun NodeImpl<I, V>.insertRight(valueId: I, value: V, shiftExistingToLeft: Boolean) {
        val newNode = NodeImpl(valueId, value)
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

    private fun NodeImpl<I, V>.remove(keepLeftSubtree: Boolean) {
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

    private fun NodeImpl<I, V>.replace(valueId: I, value: V) {
        val newNode = NodeImpl(valueId, value)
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

    private fun NodeImpl<I, V>?.removeBranch() {
        if (this == null) return
        lookup.remove(this.id)
        this.left.removeBranch()
        this.right.removeBranch()
    }

}