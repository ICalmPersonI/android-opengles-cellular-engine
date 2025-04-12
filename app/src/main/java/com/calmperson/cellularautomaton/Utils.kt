package com.calmperson.cellularautomaton

object Utils {

    /*
    private fun groupCells(cells: HashSet<Vector2>): List<List<Vector2>> {
        val visited = hashSetOf<Vector2>()

        fun helper(cell: Vector2, group: MutableList<Vector2>) {
            if (visited.contains(cell)) return
            visited.add(cell)
            group.add(cell)
            val top = Vector2(cell.x, cell.y - 1)
            val left = Vector2(cell.x - 1, cell.y)
            val right = Vector2(cell.x + 1, cell.y)
            val bottom = Vector2(cell.x, cell.y + 1)
            if (cells.contains(top)) helper(top, group)
            if (cells.contains(left)) helper(left, group)
            if (cells.contains(right)) helper(right, group)
            if (cells.contains(bottom)) helper(bottom, group)
        }

        val groups = mutableListOf<List<Vector2>>()
        for (cell in cells) {
            if (visited.contains(cell)) continue
            val group = mutableListOf<Vector2>()
            helper(cell, group)
            groups.add(group)
        }

        return groups
    }

     */
}