package ba.evidencija.app.data.local.dao

import androidx.room.*
import ba.evidencija.app.data.local.entity.WorkEntryEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface WorkEntryDao {



    @Query(
        """
        SELECT * FROM work_entries
        ORDER BY date ASC
        """
    )
    fun getAllEntries(): Flow<List<WorkEntryEntity>>




    @Query(
        """
        SELECT * FROM work_entries
        WHERE date LIKE :month || '%'
        ORDER BY date ASC
        """
    )
    fun getEntriesByMonth(
        month: String
    ): Flow<List<WorkEntryEntity>>




    @Query(
        """
        SELECT * FROM work_entries
        WHERE date = :date
        LIMIT 1
        """
    )
    suspend fun getEntryByDate(
        date: String
    ): WorkEntryEntity?




    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insert(
        entry: WorkEntryEntity
    )




    @Update
    suspend fun update(
        entry: WorkEntryEntity
    )




    @Delete
    suspend fun delete(
        entry: WorkEntryEntity
    )



    @Query(
        "DELETE FROM work_entries"
    )
    suspend fun deleteAll()

    @Query(
        """
    SELECT COUNT(DISTINCT date)
    FROM work_entries
    WHERE date LIKE :month || '%'
    """
    )
    fun getCompletedDays(
        month:String
    ): Flow<Int>

    @Insert(
        onConflict = OnConflictStrategy.REPLACE
    )
    suspend fun insertAll(
        entries: List<WorkEntryEntity>
    )

    @Query(
        """
    SELECT *
    FROM work_entries
    WHERE monthlyWorkerId = :monthlyWorkerId
    ORDER BY date ASC
    """
    )
    fun getEntriesForWorker(
        monthlyWorkerId: Long
    ): Flow<List<WorkEntryEntity>>

    @Query(
        """
    SELECT *
    FROM work_entries
    WHERE monthlyWorkerId = :workerId
    AND date = :date
    LIMIT 1
    """
    )
    suspend fun getEntryForDay(
        workerId:Long,
        date:String
    ):WorkEntryEntity?

    @Query(
        """
    SELECT SUM(hours)
    FROM work_entries
    WHERE monthlyWorkerId = :id
    """
    )
    fun getTotalHours(
        id:Long
    ):Flow<Double?>

    @Query(
        """
        SELECT *
        FROM work_entries
        WHERE monthlyWorkerId = :monthlyWorkerId
        AND date = :date
        LIMIT 1
        """
    )
    suspend fun getEntry(
        monthlyWorkerId: Long,
        date: String
    ): WorkEntryEntity?

    @Query("""
    SELECT * FROM work_entries
    WHERE monthlyWorkerId IN (:ids)
    """)
    fun getEntriesForWorkers(
        ids:List<Long>
    ):Flow<List<WorkEntryEntity>>

    @Query("""
    SELECT *
    FROM work_entries
    WHERE date = :date
    """)
    suspend fun getEntriesForDate(date: String): List<WorkEntryEntity>

    @Query(
        """
    SELECT *
    FROM work_entries
    WHERE monthlyWorkerId = :monthlyWorkerId
    ORDER BY date ASC
    """
    )
    suspend fun getEntriesForWorkerOnce(
        monthlyWorkerId: Long
    ): List<WorkEntryEntity>

    @Query(
        """
    SELECT *
    FROM work_entries
    """
    )
    suspend fun getAllEntriesOnce(): List<WorkEntryEntity>


}