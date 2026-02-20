package com.calmperson.simulation.impl.simulation

import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.api.repository.LocalRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

internal class SimulationLocalRepository(
    private val fileReader: FileReader,
    private val fileWriter: FileWriter
) : LocalRepository<SimulationImpl> {

    private val map = HashMap<Long, SimulationImpl>()
    private val mutex = Mutex()

    override suspend fun put(obj: SimulationImpl): Unit = mutex.withLock {
        map[obj.id] = obj
    }

    override suspend  fun get(id: Long): SimulationImpl? = mutex.withLock {
        return map.get(id)
    }

    override suspend fun remove(id: Long): SimulationImpl? = mutex.withLock {
        return map.remove(id)
    }

    override suspend fun contains(id: Long): Boolean = mutex.withLock {
        return map.containsKey(id)
    }

    override suspend fun getAll(): List<SimulationImpl> = mutex.withLock {
        return map.values.toList()
    }

    override suspend fun save(dir: File) = mutex.withLock {
        for (simulation in map.values) {
            //TODO: implement SimulationLocalRepository.save(dir: File)
        }
    }

    override suspend fun load(dir: Array<File>) = mutex.withLock {
        for (file in dir) {
            //TODO: implement SimulationLocalRepository.save(dir: Array<File>)
        }
    }
}