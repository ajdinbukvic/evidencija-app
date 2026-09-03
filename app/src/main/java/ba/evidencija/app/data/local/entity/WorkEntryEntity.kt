package ba.evidencija.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(
    tableName = "work_entries"
)
data class WorkEntryEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val monthlyWorkerId: Long,

    val date: String,

    val value: String,

    val type: String,

    val hours: Double,

    val note: String? = null,

    val createdAt: Long = System.currentTimeMillis()
)