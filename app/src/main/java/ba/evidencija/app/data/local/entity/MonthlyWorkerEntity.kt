package ba.evidencija.app.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey



@Entity(
    tableName = "monthly_workers"
)
data class MonthlyWorkerEntity(


    @PrimaryKey(
        autoGenerate = true
    )
    val id: Long = 0,


    val monthReportId: Long,


    val workerId: Long,


    val included: Boolean = true,


    val hourRateSnapshot: Double = 0.0


)