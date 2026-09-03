package ba.evidencija.app.data.repository


import ba.evidencija.app.data.local.dao.WorkEntryDao
import ba.evidencija.app.data.local.entity.WorkEntryEntity
import kotlinx.coroutines.flow.Flow


class WorkEntryRepository(
    private val dao: WorkEntryDao
) {


    fun getAllEntries(): Flow<List<WorkEntryEntity>> {

        return dao.getAllEntries()

    }



    fun getEntriesByMonth(
        month:String
    ): Flow<List<WorkEntryEntity>> {

        return dao.getEntriesByMonth(month)

    }



    suspend fun getEntryByDate(
        date:String
    ): WorkEntryEntity? {

        return dao.getEntryByDate(date)

    }



    suspend fun insert(
        entry: WorkEntryEntity
    ) {

        dao.insert(entry)

    }



    suspend fun update(
        entry: WorkEntryEntity
    ) {

        dao.update(entry)

    }



    suspend fun delete(
        entry: WorkEntryEntity
    ) {

        dao.delete(entry)

    }



    suspend fun deleteAll(){

        dao.deleteAll()

    }

    fun getCompletedDays(
        month:String
    ): Flow<Int>{

        return dao.getCompletedDays(month)

    }


    suspend fun insertAll(
        entries: List<WorkEntryEntity>
    ){

        dao.insertAll(entries)

    }

    fun getEntriesForWorker(
        monthlyWorkerId: Long
    ): Flow<List<WorkEntryEntity>> {

        return dao.getEntriesForWorker(
            monthlyWorkerId
        )

    }

    suspend fun getEntry(
        monthlyWorkerId: Long,
        date:String
    ): WorkEntryEntity? {

        return dao.getEntry(
            monthlyWorkerId,
            date
        )

    }

    fun getEntriesForWorkers(
        ids: List<Long>
    ): Flow<List<WorkEntryEntity>> {


        return dao.getEntriesForWorkers(
            ids
        )

    }

    suspend fun getEntriesForDate(
        date: String
    ): List<WorkEntryEntity>{
        return dao.getEntriesForDate(date)
    }

    suspend fun getEntriesForWorkerOnce(
        monthlyWorkerId: Long
    ): List<WorkEntryEntity> {

        return dao.getEntriesForWorkerOnce(
            monthlyWorkerId
        )

    }


}