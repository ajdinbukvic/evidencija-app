package ba.evidencija.app.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey



@Entity(
    tableName = "month_reports"
)
data class MonthReportEntity(


    @PrimaryKey(
        autoGenerate = true
    )
    val id: Long = 0,


    val year: Int,


    val month: Int,


    val createdAt: Long = System.currentTimeMillis()


)