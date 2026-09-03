package ba.evidencija.app.data.repository


import ba.evidencija.app.data.local.dao.MonthlyWorkerDao
import ba.evidencija.app.data.local.entity.MonthlyWorkerEntity
import ba.evidencija.app.data.local.entity.MonthlyWorkerWithWorker
import kotlinx.coroutines.flow.Flow


class MonthlyWorkerRepository(
    private val dao: MonthlyWorkerDao
) {


    fun getWorkersForMonth(
        reportId:Long
    ):Flow<List<MonthlyWorkerEntity>> {

        return dao.getWorkersForMonth(reportId)

    }



    suspend fun insert(
        worker:MonthlyWorkerEntity
    ):Long {

        return dao.insert(worker)

    }



    suspend fun insertAll(
        workers:List<MonthlyWorkerEntity>
    ):List<Long>{

        return dao.insertAll(workers)

    }

    fun getWorkersForMonthWithNames(
        reportId:Long
    ):Flow<List<MonthlyWorkerWithWorker>>{


        return dao.getWorkersForMonthWithNames(
            reportId
        )

    }

    fun getWorkersForReport(
        reportId:Long
    )=
        dao.getWorkersForReport(
            reportId
        )


    suspend fun deleteMonthlyWorker(
        monthlyWorker: MonthlyWorkerEntity
    ) {
        dao.delete(monthlyWorker)
    }

    suspend fun getWorkersForMonthWithNamesOnce(
        reportId: Long
    ): List<MonthlyWorkerWithWorker> {

        return dao.getWorkersForMonthWithNamesOnce(
            reportId
        )

    }

    fun getAllMonthlyWorkers(): Flow<List<MonthlyWorkerEntity>> {
        return dao.getAllMonthlyWorkers()
    }


}