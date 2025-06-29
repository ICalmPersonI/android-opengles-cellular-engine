package com.calmperson.cellularfield.spatialgrid

import com.calmperson.cellularfield.rule.GameOfLife
import com.calmperson.cellularfield.rule.Rule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue

class SpatialGridController(chunkSize: Int) {

    companion object {
        private const val DELAY = 10L
    }

    private var isRunning = true

    var rule: Rule = GameOfLife(this)

    val buffer: DoubleBuffer = DoubleBuffer(chunkSize)

    private val updateQueue = ConcurrentLinkedQueue<Array<Cell?>>()
    private val modificationQueue = ConcurrentLinkedQueue<Array<Cell>>()

    /*
    private val mainLoop: Job = CoroutineScope(Dispatchers.Default).launch {
        while (isRunning) {
            update()
            delay(DELAY)
        }
    }

     */

    fun update(cells: Array<Cell?>) {
        if (cells.isEmpty()) {
            applyModificationsOnly()
            return
        }

        if (rule.isRunning) {
            val merged = mergeModificationQueue()
            buffer.update { grid ->
                for (cell in cells) {
                    cell?.let { grid.put(cell.x, cell.y, cell) }
                }
                for (cell in merged) {
                    grid.put(cell.x, cell.y, cell)
                }
            }
        } else if (modificationQueue.isNotEmpty()) {
            applyModificationsOnly()
        } else {
            buffer.update { grid ->
                for (cell in cells) {
                    cell?.let { grid.put(cell.x, cell.y, cell) }
                }
            }
        }
    }

    fun start() {
        rule.start()
    }

    fun stop() {
        rule.stop()
    }

    fun scaleDelay(factor: Int) {
        rule.scaleDelay(factor)
    }

    /*
    fun update(cells: Array<Cell?>) {
        updateQueue.offer(cells)
    }

     */

    fun addCells(cells: Array<Cell>) {
        modificationQueue.offer(cells)
    }

    fun getCells(): List<Cell> = buffer.grid.getCells()
    fun contains(x: Int, y: Int): Boolean = buffer.grid.contains(x, y)
    fun get(x: Int, y: Int): Cell? = buffer.grid.get(x, y)
    fun getChunk(hash: Long) = buffer.grid.getChunk(hash)
    fun forEach(action: (x: Int, y: Int, cell: Cell) -> Unit) = buffer.grid.forEach(action)

    /*
    fun clear() {
        isRunning = false
        mainLoop.cancel()
    }

     */

    private fun applyModificationsOnly() {
        val merged = mergeModificationQueue()
        buffer.update { grid ->
            for (cell in buffer.grid.getCells()) {
                grid.put(cell.x, cell.y, cell)
            }
            for (cell in merged) {
                grid.put(cell.x, cell.y, cell)
            }
        }
    }

    private fun applyUpdatesOnly() {
        buffer.update { grid ->
            while (updateQueue.isNotEmpty()) {
                for (cell in updateQueue.poll()) {
                    cell?.let { grid.put(cell.x, cell.y, cell) }
                }
            }
        }
    }

    private fun appModificationsAndUpdates() {
        while (updateQueue.size > 1) {
            buffer.update { grid ->
                for (cell in updateQueue.poll()) {
                    cell?.let { grid.put(cell.x, cell.y, cell) }
                }
            }
        }

        val merged = mergeModificationQueue()
        buffer.update { grid ->
            for (cell in updateQueue.poll()) {
                cell?.let { grid.put(cell.x, cell.y, cell) }
            }
            for (cell in merged) {
                grid.put(cell.x, cell.y, cell)
            }
        }
    }

    private fun mergeModificationQueue(): List<Cell> {
        val result = mutableListOf<Cell>()
        while (modificationQueue.isNotEmpty()) {
            modificationQueue.poll().forEach { result.add(it) }
        }
        return result
    }

}