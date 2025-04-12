package com.calmperson.cellularfieldengine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

class GameOfLife(
    private val repository: CellRepository
) : RuleExecutor() {


    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)

    init {
        initializeRandom()
    }

    override fun step() {  
        val cellsToCheck = mutableSetOf<Pair<Int, Int>>()
        repository.forEach { x, y ->
            cellsToCheck.add(Pair(x, y))
            for (i in -1..1) {
                for (j in -1..1) {
                    if (i == 0 && j == 0) continue
                    cellsToCheck.add(Pair(x + i, y + j))
                }
            }
        }

        val newGeneration = CellRepository(repository.chunkSize)

        for ((x, y) in cellsToCheck) {
            val neighbors = countNeighbors(x, y)
            val isAlive = repository.contains(x, y)
            val currentState = repository.get(x, y) ?: CellState(0, 0)

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                newGeneration.put(x, y, CellState(1, 0))
            } else if (!isAlive && neighbors == 3) {
                newGeneration.put(x, y, CellState(1, 0))
            }
        }

        repository.clear()
        newGeneration.forEach { x, y ->
            val state = newGeneration.get(x, y)!!
            repository.put(x, y, state)
        }
    }

    private fun countNeighbors(x: Int, y: Int): Int {
        var count = 0
        for (i in -1..1) {
            for (j in -1..1) {
                if (i == 0 && j == 0) continue
                if (repository.contains(x + i, y + j)) {
                    count++
                }
            }
        }
        return count
    }

    private fun initializeRandom() {
        scope.launch {
            repository.clear()
            for (i in -100 until 100) {
                for (j in -100 until 100) {
                    if (abs(i + j) % Random.nextInt(1, 3) == 0) {
                        repository.put(i, j, CellState(0, 0))
                    }
                }
            }
        }
    }
}