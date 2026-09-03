package ba.evidencija.app.data.local.dao


import androidx.room.*
import kotlinx.coroutines.flow.Flow
import ba.evidencija.app.data.local.entity.MonthlyWorkerEntity
import ba.evidencija.app.data.local.entity.MonthlyWorkerWithWorker
import androidx.room.Transaction


@Dao
interface MonthlyWorkerDao {



    @Query(
        """
        SELECT *
        FROM monthly_workers
        WHERE monthReportId = :reportId
        """
    )
    fun getWorkersForMonth(
        reportId: Long
    ): Flow<List<MonthlyWorkerEntity>>



    @Insert
    suspend fun insert(
        worker: MonthlyWorkerEntity
    ): Long



    @Insert
    suspend fun insertAll(
        workers: List<MonthlyWorkerEntity>
    ): List<Long>

    @Transaction
    @Query(
        """
        SELECT *
        FROM monthly_workers
        WHERE monthReportId = :reportId
        """
    )
    fun getWorkersForMonthWithNames(
        reportId: Long
    ): Flow<List<MonthlyWorkerWithWorker>>

    @Query("""
    SELECT *
    FROM monthly_workers
    WHERE monthReportId = :reportId
    """)
    fun getWorkersForReport(
        reportId:Long
    ):Flow<List<MonthlyWorkerEntity>>

    @Delete
    suspend fun delete(
        monthlyWorker: MonthlyWorkerEntity
    )

    @Transaction
    @Query(
        """
    SELECT *
    FROM monthly_workers
    WHERE monthReportId = :reportId
    """
    )
    suspend fun getWorkersForMonthWithNamesOnce(
        reportId: Long
    ): List<MonthlyWorkerWithWorker>

    @Query(
        """
    SELECT *
    FROM monthly_workers
    """
    )
    fun getAllMonthlyWorkers(): Flow<List<MonthlyWorkerEntity>>

    @Query(
        """
    SELECT *
    FROM monthly_workers
    """
    )
    suspend fun getAllMonthlyWorkersOnce(): List<MonthlyWorkerEntity>

}