package ba.evidencija.app.data.local.dao


import androidx.room.*
import kotlinx.coroutines.flow.Flow
import ba.evidencija.app.data.local.entity.WorkerEntity



@Dao
interface WorkerDao {


    @Query(
        """
        SELECT * 
        FROM workers
        WHERE isDeleted = 0
        ORDER BY id ASC
        """
    )
    fun getAllWorkers(): Flow<List<WorkerEntity>>



    @Query(
        """
        SELECT *
        FROM workers
        WHERE isActive = 1
        AND isDeleted = 0
        ORDER BY firstName, lastName
        """
    )
    fun getActiveWorkers(): Flow<List<WorkerEntity>>

    @Query(
        """
        SELECT *
        FROM workers
        ORDER BY firstName, lastName
        """
    )
    fun getAllWorkersIncludingDeleted(): Flow<List<WorkerEntity>>



    @Insert
    suspend fun insertWorker(
        worker: WorkerEntity
    ): Long



    @Update
    suspend fun updateWorker(
        worker: WorkerEntity
    )



    @Query(
        """
        UPDATE workers
        SET isActive = :active
        WHERE id = :workerId
        """
    )
    suspend fun updateActivity(
        workerId: Long,
        active: Boolean
    )



    @Query(
        """
        UPDATE workers
        SET isDeleted = 1
        WHERE id = :workerId
        """
    )
    suspend fun deleteWorker(
        workerId: Long
    )

    @Query(
        """
    SELECT *
    FROM workers
    ORDER BY firstName, lastName
    """
    )
    suspend fun getAllWorkersIncludingDeletedOnce(): List<WorkerEntity>


}