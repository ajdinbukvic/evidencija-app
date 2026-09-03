package ba.evidencija.app.data.repository


import ba.evidencija.app.data.local.dao.WorkerDao
import ba.evidencija.app.data.local.entity.WorkerEntity
import kotlinx.coroutines.flow.Flow


class WorkerRepository(
    private val dao: WorkerDao
) {


    fun getAllWorkers(): Flow<List<WorkerEntity>> {

        return dao.getAllWorkers()

    }



    fun getActiveWorkers(): Flow<List<WorkerEntity>> {

        return dao.getActiveWorkers()

    }

    fun getAllWorkersIncludingDeleted(): Flow<List<WorkerEntity>> {

        return dao.getAllWorkersIncludingDeleted()
    }



    suspend fun insertWorker(
        worker: WorkerEntity
    ): Long {

        return dao.insertWorker(worker)

    }



    suspend fun updateWorker(
        worker: WorkerEntity
    ) {

        dao.updateWorker(worker)

    }



    suspend fun updateActivity(
        workerId: Long,
        active: Boolean
    ) {

        dao.updateActivity(
            workerId,
            active
        )

    }



    suspend fun deleteWorker(
        workerId: Long
    ) {

        dao.deleteWorker(workerId)

    }

}