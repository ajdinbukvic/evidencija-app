package ba.evidencija.app.data.local.dao


import androidx.room.*
import kotlinx.coroutines.flow.Flow
import ba.evidencija.app.data.local.entity.MonthReportEntity



@Dao
interface MonthReportDao {



    @Query(
        """
        SELECT *
        FROM month_reports
        ORDER BY year DESC, month DESC
        """
    )
    fun getAllReports(): Flow<List<MonthReportEntity>>



    @Query(
        """
        SELECT *
        FROM month_reports
        WHERE year = :year
        AND month = :month
        LIMIT 1
        """
    )
    suspend fun getReport(
        year: Int,
        month: Int
    ): MonthReportEntity?



    @Insert
    suspend fun insertReport(
        report: MonthReportEntity
    ): Long

    @Query(
        """
    SELECT *
    FROM month_reports
    WHERE year = :year
    AND month = :month
    LIMIT 1
    """
    )
    suspend fun getReportByMonth(
        year:Int,
        month:Int
    ): MonthReportEntity?

    @Query(
        """
    SELECT *
    FROM month_reports
    ORDER BY year DESC, month DESC
    """
    )
    suspend fun getAllReportsOnce(): List<MonthReportEntity>



}