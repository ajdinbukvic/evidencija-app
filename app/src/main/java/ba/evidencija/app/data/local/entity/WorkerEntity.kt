package ba.evidencija.app.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey



@Entity(
    tableName = "workers"
)
data class WorkerEntity(


    @PrimaryKey(
        autoGenerate = true
    )
    val id: Long = 0,


    val firstName: String,


    val lastName: String,


    val hourRate: Double? = null,


    val isActive: Boolean = true,


    val isDeleted: Boolean = false,


    val createdAt: Long = System.currentTimeMillis()


)