package ba.evidencija.app.data.repository


import ba.evidencija.app.data.local.dao.MonthReportDao
import ba.evidencija.app.data.local.entity.MonthReportEntity
import kotlinx.coroutines.flow.Flow


class MonthReportRepository(
    private val dao: MonthReportDao
) {


    fun getAllReports(): Flow<List<MonthReportEntity>> {

        return dao.getAllReports()

    }



    suspend fun getReport(
        year:Int,
        month:Int
    ): MonthReportEntity? {

        return dao.getReport(
            year,
            month
        )

    }



    suspend fun insertReport(
        report:MonthReportEntity
    ):Long {

        return dao.insertReport(report)

    }

    suspend fun getReportByMonth(
        year:Int,
        month:Int
    ):MonthReportEntity?{

        return dao.getReportByMonth(
            year,
            month
        )

    }

    suspend fun getAllReportsOnce(): List<MonthReportEntity> {

        return dao.getAllReportsOnce()

    }


}